package mutuku.invoicingportal.BcProxy.controller;


import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.BcProxy.service.BcSyncService;
import org.springframework.web.bind.annotation.*;
        import java.util.Map;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class SyncController {

    private final BcSyncService syncService;

    @PostMapping("/customers")
    public Map<String, Integer> syncCustomers() {
        return Map.of("synced", syncService.syncCustomers());
    }

    @PostMapping("/items")
    public Map<String, Integer> syncItems() {
        return Map.of("synced", syncService.syncItems());
    }
}