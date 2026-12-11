package mutuku.invoicingportal.Salesorder.service;
import mutuku.invoicingportal.BcProxy.dto.BcPostResult;
import mutuku.invoicingportal.BcProxy.dto.BcSubmitPostResult;
import mutuku.invoicingportal.exception.BcException;
import tools.jackson.core.JacksonException;
import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.BcProxy.dto.BcOrderResult;
import mutuku.invoicingportal.BcProxy.component.BcSoapClient;
import mutuku.invoicingportal.Salesorder.entity.OrderStatus;
import mutuku.invoicingportal.Salesorder.entity.SalesOrder;
import mutuku.invoicingportal.Salesorder.entity.SalesOrderLine;
import mutuku.invoicingportal.Salesorder.repository.SalesOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesOrderSubmitService {

    private final SalesOrderRepository orderRepository;
    private final BcSoapClient bcSoapClient;
    private final tools.jackson.databind.ObjectMapper objectMapper;
    public SalesOrder submit(Long id) {

        int claimed = orderRepository.claimOrder(
                id,
                List.of(OrderStatus.DRAFT, OrderStatus.FAILED),
                OrderStatus.SUBMITTING
        );

        if (claimed == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is already being processed or is not eligible for submission"
            );
        }

        SalesOrder so = orderRepository.findWithLinesById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"
                ));

        try {
            String payload = buildPayload(so);
            //System.out.println("CreateOrder SOAP payload: " + payload);
            String raw = bcSoapClient.call(
                    "CreateOrder",
                    "payload",
                    payload
            );

            BcOrderResult result =
                    objectMapper.readValue(raw, BcOrderResult.class);

            applyResult(so, result);

            so.setStatus(OrderStatus.SUBMITTED);
            so.setSubmittedAt(LocalDateTime.now());
            so.setLastError(null);

            return orderRepository.save(so);

        } catch (mutuku.invoicingportal.exception.BcException |
                 JacksonException e) {

            so.setStatus(OrderStatus.FAILED);
            so.setLastError(truncate(e.getMessage()));

            orderRepository.save(so);

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    e.getMessage()
            );
        }
    }

    private String buildPayload(SalesOrder so)  {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("portalOrderNo", so.getPortalOrderNo());
        p.put("customerNo", so.getCustomerNo());
        p.put("orderDate", so.getOrderDate().toString());
        p.put("locationCode", so.getLocationCode());
        p.put("salesPersonCode", so.getSalesPersonCode());
        p.put("creditTerm", so.getCreditTerm());
        p.put("usePortalPrice", false);

        List<Map<String, Object>> lines = new ArrayList<>();
        for (SalesOrderLine l : so.getLines()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("lineNo", l.getLineNo());
            m.put("itemNo", l.getItemNo());
            m.put("quantity", l.getQuantity());
            m.put("unitPrice", l.getUnitPrice());
            m.put("discountPct", l.getLineDiscountPct());
            lines.add(m);
        }
        p.put("lines", lines);
        return objectMapper.writeValueAsString(p);
    }


    private void applyResult(SalesOrder so, BcOrderResult r) {
        so.setBcOrderNo(r.orderNo());
        so.setAmountExclVat(r.amountExclVat());
        so.setVatAmount(r.vatAmount());
        so.setTotalAmount(r.totalAmount());

        if (r.lines() == null) return;
        Map<Integer, BcOrderResult.Line> byLineNo = r.lines().stream()
                .collect(Collectors.toMap(BcOrderResult.Line::lineNo, l -> l, (a, b) -> a));

        for (SalesOrderLine line : so.getLines()) {
            BcOrderResult.Line b = byLineNo.get(line.getLineNo());
            if (b == null) continue;
            line.setUnitPrice(b.unitPrice());
            line.setLineDiscountPct(b.discountPct());
            line.setLineDiscountAmount(b.discountAmount());
            line.setAmountExclVat(b.amountExclVat());
            line.setAmount(b.amountInclVat());
            if (b.amountInclVat() != null && b.amountExclVat() != null) {
                line.setVatAmount(b.amountInclVat().subtract(b.amountExclVat()));
            }
        }
    }


    public SalesOrder submitAndPost(Long id) {
        SalesOrder so = orderRepository.findWithLinesById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (so.getStatus() == OrderStatus.POSTED) {
            return so;
        }

        try {
            String raw = bcSoapClient.call("SubmitAndPost", "payload", buildPayload(so));
            BcSubmitPostResult result = objectMapper.readValue(raw, BcSubmitPostResult.class);

            if (result.invoice() == null) {
                throw new BcException("Business Central returned no invoice");
            }

            // BC's final numbers replace our estimates (order is null on a retry of a posted order)
            if (result.order() != null) {
                applyResult(so, result.order());
            }
            if (so.getSubmittedAt() == null) {
                so.setSubmittedAt(LocalDateTime.now());
            }

            BcPostResult inv = result.invoice();
            if (so.getBcOrderNo() == null) {
                so.setBcOrderNo(inv.orderNo());
            }
            so.setBcInvoiceNo(inv.invoiceNo());
            if (inv.amountExclVat() != null && inv.totalAmount() != null) {
                so.setAmountExclVat(inv.amountExclVat());
                so.setTotalAmount(inv.totalAmount());
                so.setVatAmount(inv.totalAmount().subtract(inv.amountExclVat()));
            }

            so.setPostedAt(LocalDateTime.now());
            so.setStatus(OrderStatus.POSTED);
            so.setLastError(null);
            return orderRepository.save(so);

        } catch (BcException | JacksonException e) {
            // Not posted.
            so.setLastError(truncate(e.getMessage()));
            if (so.getBcOrderNo() == null) {
                so.setStatus(OrderStatus.FAILED);
            }
            orderRepository.save(so);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, e.getMessage());
        }
    }

    public SalesOrder post(Long id) {

        int claimed = orderRepository.claimOrder(
                id,
                List.of(OrderStatus.SUBMITTED),
                OrderStatus.POSTING
        );

        if (claimed == 0) {

            SalesOrder existing = orderRepository.findWithLinesById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Order not found"
                    ));

            if (existing.getStatus() == OrderStatus.POSTED) {
                return existing;
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is already being posted or is not eligible for posting"
            );
        }

        SalesOrder so = orderRepository.findWithLinesById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"
                ));

        try {

            String raw = bcSoapClient.call(
                    "PostOrder",
                    "portalOrderNo",
                    so.getPortalOrderNo()
            );

            BcPostResult result =
                    objectMapper.readValue(raw, BcPostResult.class);

            so.setBcInvoiceNo(result.invoiceNo());
            so.setPostedAt(LocalDateTime.now());
            so.setStatus(OrderStatus.POSTED);
            so.setLastError(null);

            return orderRepository.save(so);

        } catch (mutuku.invoicingportal.exception.BcException |
                 JacksonException e) {

            so.setStatus(OrderStatus.SUBMITTED);
            so.setLastError(truncate(e.getMessage()));

            orderRepository.save(so);

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    e.getMessage()
            );
        }
    }

    private String truncate(String s) {
        if (s == null) return null;
        return s.length() > 2000 ? s.substring(0, 2000) : s;
    }
}