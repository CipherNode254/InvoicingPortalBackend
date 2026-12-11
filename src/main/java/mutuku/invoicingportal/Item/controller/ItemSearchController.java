package mutuku.invoicingportal.Item.controller;

import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Item.dto.BcItemStock;
import mutuku.invoicingportal.Item.dto.ItemStockResult;
import mutuku.invoicingportal.Item.service.ItemStockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemSearchController {

    private final ItemStockService stockService;

    @GetMapping("/search")
    public List<ItemStockResult> search(@RequestParam String name,
                                        @RequestParam String location,
                                        @RequestParam(defaultValue = "20") int limit) {
        return stockService.search(name, location, limit);
    }
}