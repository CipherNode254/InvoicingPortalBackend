package mutuku.invoicingportal.BcProxy.service;
import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.Item.dto.BcItem;
import mutuku.invoicingportal.Item.entity.Item;
import mutuku.invoicingportal.Item.repository.ItemRepository;
import mutuku.invoicingportal.customer.dto.BcCustomer;
import mutuku.invoicingportal.customer.entity.Customer;
import mutuku.invoicingportal.customer.repository.CustomerRepository;
import mutuku.invoicingportal.odata.dto.ODataPage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BcSyncService {

    private final RestClient bcRestClient;
    private final CustomerRepository customerRepository;
    private final ItemRepository itemRepository;

    @Value("${bc.company}")
    private String company;

    /** Reads every page of an OData list. */
    private <T> List<T> fetchAll(String service, ParameterizedTypeReference<ODataPage<T>> type) {
        List<T> all = new ArrayList<>();

        ODataPage<T> page = bcRestClient.get()
                .uri("/Company('{c}')/{s}", company, service)
                .retrieve().body(type);

        while (page != null) {
            if (page.value() != null) all.addAll(page.value());
            if (page.nextLink() == null) break;
            page = bcRestClient.get().uri(URI.create(page.nextLink()))
                    .retrieve().body(type);
        }
        return all;
    }

    @Transactional
    public int syncCustomers() {
        List<BcCustomer> bcCustomers = fetchAll("Customers", new ParameterizedTypeReference<>() {});
        LocalDateTime now = LocalDateTime.now();

        for (BcCustomer b : bcCustomers) {
            Customer c = customerRepository.findByBcNo(b.no()).orElseGet(Customer::new);
            c.setBcNo(b.no());
            c.setName(b.name());
            c.setEmail(b.email());
            c.setPhone(b.phone());
            c.setAddress(b.address());
            c.setTaxNo(b.taxNo());
            c.setBlocked(b.blocked() != null && !b.blocked().isBlank());
            c.setLastSyncedAt(now);
            customerRepository.save(c);
        }
        return bcCustomers.size();
    }

    @Transactional
    public int syncItems() {
        List<BcItem> bcItems = fetchAll("Items", new ParameterizedTypeReference<>() {});
        LocalDateTime now = LocalDateTime.now();

        for (BcItem b : bcItems) {
            Item i = itemRepository.findByBcNo(b.no()).orElseGet(Item::new);
            i.setBcNo(b.no());
            i.setDescription(b.description());
            i.setUnitOfMeasure(b.unitOfMeasure());
            i.setUnitPrice(b.unitPrice());
            i.setBlocked(b.blocked());
            i.setLastSyncedAt(now);
            i.setBalance(b.inventory() != null ? b.inventory() : BigDecimal.ZERO);
            itemRepository.save(i);
        }
        return bcItems.size();
    }
}
