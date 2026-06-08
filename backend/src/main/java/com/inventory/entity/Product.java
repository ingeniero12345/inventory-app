package com.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String characteristics;

    @Column(name = "price_cop", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal priceCop = BigDecimal.ZERO;

    @Column(name = "price_usd", precision = 15, scale = 2)
    private BigDecimal priceUsd;

    @Column(name = "price_eur", precision = 15, scale = 2)
    private BigDecimal priceEur;

    @Column(name = "price_gbp", precision = 15, scale = 2)
    private BigDecimal priceGbp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_nit", nullable = false)
    private Company company;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "product_categories",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
