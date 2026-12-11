package mutuku.invoicingportal.Salesorder.service;

import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Item.entity.Item;
import mutuku.invoicingportal.Item.repository.ItemRepository;
import mutuku.invoicingportal.Salesorder.entity.OrderStatus;
import mutuku.invoicingportal.Salesorder.entity.SalesOrder;
import mutuku.invoicingportal.Salesorder.entity.SalesOrderLine;
import mutuku.invoicingportal.Salesorder.entity.SalesOrderRequest;
import mutuku.invoicingportal.Salesorder.repository.SalesOrderRepository;
import mutuku.invoicingportal.customer.entity.Customer;
import mutuku.invoicingportal.customer.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final SalesOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ItemRepository itemRepository;

    @Value("${app.vat-rate:16}")
    private BigDecimal vatRate;

    @Transactional
    public SalesOrder createDraft(SalesOrderRequest req) {
        SalesOrder so = new SalesOrder();
        so.setPortalOrderNo("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        apply(so, req);
        return orderRepository.save(so);
    }

    @Transactional
    public SalesOrder updateDraft(Long id, SalesOrderRequest req) {
        SalesOrder so = getDraft(id);
        apply(so, req);
        return orderRepository.save(so);
    }

    @Transactional
    public void deleteDraft(Long id) {
        orderRepository.delete(getDraft(id));
    }

    @Transactional(readOnly = true)
    public SalesOrder get(Long id) {
        SalesOrder so = find(id);
        so.getLines().size();   // load lines
        return so;
    }

    @Transactional(readOnly = true)
    public Page<SalesOrder> list(OrderStatus status, Pageable pageable) {
        return status == null ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
    }

    // ---- helpers ----

    private SalesOrder find(Long id) {
        return orderRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private SalesOrder getDraft(Long id) {
        SalesOrder so = find(id);
        if (so.getStatus() != OrderStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only DRAFT orders can be changed. Status is " + so.getStatus());
        }
        return so;
    }

    private void apply(SalesOrder so, SalesOrderRequest req) {
        Customer c = customerRepository.findById(req.customerId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        if (c.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer is blocked");
        }

        so.setCustomer(c);
        so.setCustomerNo(c.getBcNo());
        so.setCustomerName(c.getName());
        so.setOrderDate(req.orderDate() != null ? req.orderDate() : LocalDate.now());
        so.setLocationCode(req.locationCode());
        so.setSalesPersonCode(req.salesPersonCode());
        so.setCreditTerm(req.creditTerm());
        so.setRemarks(req.remarks());

        so.getLines().clear();
        BigDecimal net = BigDecimal.ZERO, vat = BigDecimal.ZERO;
        int lineNo = 10000;

        for (SalesOrderRequest.Line l : req.lines()) {
            Item item = itemRepository.findById(l.itemId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found: " + l.itemId()));
            if (item.isBlocked()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item is blocked: " + item.getBcNo());
            }

            BigDecimal price = l.unitPrice() != null ? l.unitPrice() : item.getUnitPrice();
            BigDecimal pct = l.lineDiscountPct() != null ? l.lineDiscountPct() : BigDecimal.ZERO;

            BigDecimal gross = price.multiply(l.quantity());
            BigDecimal disc = gross.multiply(pct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
            BigDecimal exVat = gross.subtract(disc).setScale(2, RoundingMode.HALF_UP);
            BigDecimal vatAmt = exVat.multiply(vatRate).divide(HUNDRED, 2, RoundingMode.HALF_UP);

            SalesOrderLine line = new SalesOrderLine();
            line.setItem(item);
            line.setLineNo(lineNo);
            line.setItemNo(item.getBcNo());
            line.setItemName(item.getDescription());
            line.setUnitOfMeasure(item.getUnitOfMeasure());
            line.setQuantity(l.quantity());
            line.setUnitPrice(price);
            line.setLineDiscountPct(pct);
            line.setLineDiscountAmount(disc);
            line.setAmountExclVat(exVat);
            line.setVatAmount(vatAmt);
            line.setAmount(exVat.add(vatAmt));
            so.addLine(line);

            net = net.add(exVat);
            vat = vat.add(vatAmt);
            lineNo += 10000;
        }

        so.setAmountExclVat(net);
        so.setVatAmount(vat);
        so.setTotalAmount(net.add(vat));
    }
}