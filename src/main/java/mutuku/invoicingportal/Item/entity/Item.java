package mutuku.invoicingportal.Item.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bc_no", nullable = false, unique = true, length = 20)
    private String bcNo;

    @Column(nullable = false)
    private String description;

    private String unitOfMeasure;

    @Column(precision = 18, scale = 2)
    private BigDecimal unitPrice;

    private boolean blocked;
    @Column(precision = 18, scale = 5)
    private BigDecimal balance = BigDecimal.ZERO;
    private LocalDateTime lastSyncedAt;
}