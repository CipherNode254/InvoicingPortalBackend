package mutuku.invoicingportal.Salesorder.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
        import lombok.Getter;
import lombok.Setter;
import mutuku.invoicingportal.Item.entity.Item;
import mutuku.invoicingportal.entity.BaseEntity;

import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "sales_order_lines")
public class SalesOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JsonIgnore
    private SalesOrder salesOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private Item item;

    private Integer lineNo;
    private String itemNo;
    private String itemName;
    private String unitOfMeasure;

    @Column(precision = 18, scale = 5) private BigDecimal quantity;
    @Column(precision = 18, scale = 2) private BigDecimal unitPrice;
    @Column(precision = 18, scale = 2) private BigDecimal lineDiscountPct;
    @Column(precision = 18, scale = 2) private BigDecimal lineDiscountAmount;
    @Column(precision = 18, scale = 2) private BigDecimal amountExclVat;
    @Column(precision = 18, scale = 2) private BigDecimal vatAmount;
    @Column(precision = 18, scale = 2) private BigDecimal amount;
}