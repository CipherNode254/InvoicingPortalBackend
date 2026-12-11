package mutuku.invoicingportal.BcProxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BcSubmitPostResult(
        BcOrderResult order,
        BcPostResult invoice
) {


}
