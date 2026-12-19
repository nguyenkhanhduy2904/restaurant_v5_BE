package com.nkduy.restaurant_application.order2.entity;

import com.nkduy.restaurant_application.product.entity.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
@Entity
@Table(name = "order_item")
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String id;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @NotNull
    @Column(name = "subtotal", nullable = false, precision = 12)
    private BigDecimal subtotal;

    @NotNull
    @Column(name = "discounted", nullable = false, precision = 12)
    private BigDecimal discounted;

    @NotNull
    @Column(name = "unit_price", nullable = false, precision = 12)
    private BigDecimal unitPrice;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Size(max = 255)
    @Column(name = "note")
    private String note;

    @Size(max = 50)
    @Column(name = "size")
    private String sizeName;

    // null when the product has no size

    @ElementCollection
    @CollectionTable(
            name = "order_item_option",
            joinColumns = @JoinColumn(name = "order_item_id")
    )
    @Column(name = "option_name")
    @Builder.Default
    private List<String> optionNames = new ArrayList<>();
    @NotNull
    @Column(name = "size_addition_price", nullable = false, precision = 12)
    private BigDecimal sizeAdditionPrice;

    @Size(max = 36)
    @Column(name = "size_id", length = 36)
    private String sizeId;


}