package mutuku.invoicingportal.customer.dto;
import com.fasterxml.jackson.annotation.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcCustomer(
        @JsonProperty("No") String no,
        @JsonProperty("Name") String name,
        @JsonProperty("E_Mail") String email,
        @JsonProperty("Phone_No") String phone,
        @JsonProperty("Address") String address,
        @JsonProperty("VAT_Registration_No") String taxNo,
        @JsonProperty("Blocked") String blocked) {}