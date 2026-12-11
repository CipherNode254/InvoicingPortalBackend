package mutuku.invoicingportal.BcProxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcPostResult(
        String invoiceNo,
        String orderNo,
        String postingDate,
        BigDecimal amountExclVat,
        BigDecimal totalAmount) {}