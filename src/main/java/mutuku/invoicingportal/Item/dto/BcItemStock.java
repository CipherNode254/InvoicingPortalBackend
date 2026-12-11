package mutuku.invoicingportal.Item.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcItemStock(
        @JsonProperty("No") String no,
        @JsonProperty("Description") String description,
        @JsonProperty("Base_Unit_of_Measure") String unitOfMeasure,
        @JsonProperty("Unit_Price") BigDecimal unitPrice,
        @JsonProperty("Inventory") BigDecimal inventory) {}