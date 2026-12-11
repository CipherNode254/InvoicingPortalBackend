package mutuku.invoicingportal.Salesorder.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Salesorder.entity.OrderStatus;
import mutuku.invoicingportal.Salesorder.entity.SalesOrder;
import mutuku.invoicingportal.Salesorder.entity.SalesOrderRequest;
import mutuku.invoicingportal.Salesorder.service.SalesOrderService;
import mutuku.invoicingportal.Salesorder.service.SalesOrderSubmitService;
import mutuku.invoicingportal.entity.*;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales-orders")
@RequiredArgsConstructor
public class SalesOrderController {

    private final SalesOrderService service;
    private final SalesOrderSubmitService submitService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalesOrder create(@Valid @RequestBody SalesOrderRequest req) {
        return service.createDraft(req);
    }

    @GetMapping
    public Page<SalesOrder> list(@RequestParam(required = false) OrderStatus status, Pageable pageable) {
        return service.list(status, pageable);
    }

    @GetMapping("/{id}")
    public SalesOrder get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public SalesOrder update(@PathVariable Long id, @Valid @RequestBody SalesOrderRequest req) {
        return service.updateDraft(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteDraft(id);
    }
    @PostMapping("/{id}/submit")
    public SalesOrder submit(@PathVariable Long id) {
        return submitService.submit(id);
    }
    @PostMapping("/{id}/post")
    public SalesOrder post(@PathVariable Long id) {
        return submitService.post(id);
    }

    @PostMapping("/{id}/submit-and-post")
    public SalesOrder submitAndPost(@PathVariable Long id) {
        return submitService.submitAndPost(id);
    }

}