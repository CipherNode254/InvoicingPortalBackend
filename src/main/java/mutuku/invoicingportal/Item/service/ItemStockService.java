package mutuku.invoicingportal.Item.service;

import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Item.dto.BcItemStock;
import mutuku.invoicingportal.Item.dto.ItemStockResult;
import mutuku.invoicingportal.Item.entity.Item;
import mutuku.invoicingportal.Item.repository.ItemRepository;
import mutuku.invoicingportal.odata.dto.ODataPage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemStockService {

    private final RestClient bcRestClient;
    private final ItemRepository itemRepository;

    @Value("${bc.company}")
    private String company;

    /** Search items by name in MySQL (any case), then read live stock for them from BC. */
    public List<ItemStockResult> search(String name, String location, int limit) {
        if (name == null || name.trim().length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type at least 2 characters");
        }

        List<Item> found = itemRepository.findByBlockedFalseAndDescriptionContainingIgnoreCase(
                name.trim(),
                PageRequest.of(0, Math.min(limit, 50), Sort.by("description")));
        if (found.isEmpty()) return List.of();

        Map<String, BigDecimal> stock = inventoryFor(location, found.stream().map(Item::getBcNo).toList());

        return found.stream()
                .map(i -> new ItemStockResult(i.getId(), i.getBcNo(), i.getDescription(),
                        i.getUnitOfMeasure(), i.getUnitPrice(),
                        stock.getOrDefault(i.getBcNo(), BigDecimal.ZERO)))
                .toList();
    }

    /** Live inventory  */
    public Map<String, BigDecimal> inventoryFor(String location, Collection<String> itemNos) {
        if (location == null || !location.matches("[A-Za-z0-9 _-]{1,10}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid location");
        }
        if (itemNos.isEmpty()) return Map.of();

        String nos = itemNos.stream()
                .map(n -> "No eq '" + esc(n) + "'")
                .collect(Collectors.joining(" or "));
        String filter = "Location_Filter eq '" + esc(location) + "' and (" + nos + ")";

        try {
            ODataPage<BcItemStock> page = bcRestClient.get()
                    .uri("/Company('{c}')/PortalItemStock?$filter={f}&$top={t}",
                            company, filter, itemNos.size())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            Map<String, BigDecimal> result = new HashMap<>();
            if (page != null && page.value() != null) {
                for (BcItemStock s : page.value()) {
                    result.put(s.no(), s.inventory() != null ? s.inventory() : BigDecimal.ZERO);
                }
            }
            return result;

        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not read stock from Business Central");
        }
    }

    private static String esc(String s) {
        return s.replace("'", "''");   // OData escape, stops filter injection
    }
}