package mutuku.invoicingportal.customer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bc_no", nullable = false, unique = true, length = 20)
    private String bcNo;
    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;
    private String address;
    private String taxNo;
    private boolean blocked;

    private LocalDateTime lastSyncedAt;
}