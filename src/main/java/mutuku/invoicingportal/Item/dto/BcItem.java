package mutuku.invoicingportal.Item.dto;

import com.fasterxml.jackson.annotation.*;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcItem(
        @JsonProperty("No") String no,
        @JsonProperty("Description") String description,
        @JsonProperty("Base_Unit_of_Measure") String unitOfMeasure,
        @JsonProperty("Unit_Price") BigDecimal unitPrice,
        @JsonProperty("Blocked") boolean blocked,
        @JsonProperty("Inventory") BigDecimal inventory
) {}
