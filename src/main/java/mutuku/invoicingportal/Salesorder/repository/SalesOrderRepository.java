package mutuku.invoicingportal.Salesorder.repository;


import jakarta.transaction.Transactional;
import mutuku.invoicingportal.Salesorder.entity.OrderStatus;
import mutuku.invoicingportal.Salesorder.entity.SalesOrder;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    Page<SalesOrder> findByStatus(OrderStatus status, Pageable pageable);
    @Query("select so from SalesOrder so left join fetch so.lines where so.id = :id")
    Optional<SalesOrder> findWithLinesById(@Param("id") Long id);
    @Modifying
    @Transactional
    @Query("""
    UPDATE SalesOrder s
    SET s.status = :target
    WHERE s.id = :id
    AND s.status IN :expected
""")
    int claimOrder(
            @Param("id") Long id,
            @Param("expected") Collection<OrderStatus> expected,
            @Param("target") OrderStatus target
    );
}