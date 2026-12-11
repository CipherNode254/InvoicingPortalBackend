package mutuku.invoicingportal.Salesorder.entity;

import org.antlr.v4.runtime.misc.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SalesOrderRequest(
        Long customerId,
        LocalDate orderDate,
        String locationCode,
        String salesPersonCode,
        String creditTerm,
        String remarks,
        List<Line> lines) {

    public record Line(
            @NotNull Long itemId,
            @NotNull  BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal lineDiscountPct) {}
}