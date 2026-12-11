package mutuku.invoicingportal.Item.dto;

import java.math.BigDecimal;

public record ItemStockResult(
        Long id,
        String itemNo,
        String description,
        String unitOfMeasure,
        BigDecimal unitPrice,
        BigDecimal inventory) {}
