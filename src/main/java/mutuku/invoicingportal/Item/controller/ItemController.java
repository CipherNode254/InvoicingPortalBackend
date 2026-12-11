package mutuku.invoicingportal.Item.controller;

import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Item.entity.Item;

import mutuku.invoicingportal.Item.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemRepository itemRepository;

    @GetMapping
    public Page<Item> list(Pageable pageable) {
        return itemRepository.findAll(pageable);
    }
}