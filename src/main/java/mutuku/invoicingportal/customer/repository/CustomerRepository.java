package mutuku.invoicingportal.customer.repository;

import mutuku.invoicingportal.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByBcNo(String bcNo);
}