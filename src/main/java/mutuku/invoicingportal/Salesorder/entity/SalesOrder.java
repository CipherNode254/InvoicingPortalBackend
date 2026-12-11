package mutuku.invoicingportal.Salesorder.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import mutuku.invoicingportal.customer.entity.Customer;
import mutuku.invoicingportal.entity.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@Entity
@Table(name = "sales_orders", indexes = {
        @Index(name = "idx_so_status", columnList = "status"),
        @Index(name = "idx_so_customer_no", columnList = "customerNo")
})
public class SalesOrder extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String portalOrderNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JsonIgnore
    private Customer customer;


    private String customerNo;
    private String customerName;

    private LocalDate orderDate;
    private String locationCode;
    private String salesPersonCode;
    private String creditTerm;

    @Column(length = 1024)
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.DRAFT;

    @Column(precision = 18, scale = 2) private BigDecimal amountExclVat = BigDecimal.ZERO;
    @Column(precision = 18, scale = 2) private BigDecimal vatAmount = BigDecimal.ZERO;
    @Column(precision = 18, scale = 2) private BigDecimal totalAmount = BigDecimal.ZERO;

    // filled by the submit/post steps later
    private String bcOrderNo;
    private String bcInvoiceNo;
    private LocalDateTime submittedAt;
    private LocalDateTime postedAt;

    @Column(length = 2000)
    private String lastError;

    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNo ASC")
    private List<SalesOrderLine> lines = new ArrayList<>();

    public void addLine(SalesOrderLine line) {
        line.setSalesOrder(this);
        lines.add(line);
    }
}