package mutuku.invoicingportal.customer.controller;


import lombok.RequiredArgsConstructor;
import mutuku.invoicingportal.customer.entity.Customer;
import mutuku.invoicingportal.customer.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;

    @GetMapping
    public Page<Customer> list(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }
}