package mutuku.invoicingportal.BcProxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcOrderResult(
        String orderNo,
        BigDecimal amountExclVat,
        BigDecimal vatAmount,
        BigDecimal totalAmount,
        List<Line> lines) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Line(
            Integer lineNo,
            String itemNo,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal discountPct,
            BigDecimal discountAmount,
            BigDecimal amountExclVat,
            BigDecimal amountInclVat) {}
}