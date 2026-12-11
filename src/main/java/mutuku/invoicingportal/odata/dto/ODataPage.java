package mutuku.invoicingportal.odata.dto;

import com.fasterxml.jackson.annotation.*;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ODataPage<T>(
        List<T> value,
        @JsonProperty("@odata.nextLink") String nextLink) {}