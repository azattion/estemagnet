package com.estemagnet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false)
    private String subtitle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "size_label", nullable = false, length = 60)
    private String sizeLabel;

    @Column(name = "aspect_ratio", nullable = false)
    private Double aspectRatio = 1.0;

    @Column(name = "magnet_type", nullable = false, length = 40)
    private String magnetType;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "old_price", precision = 10, scale = 2)
    private BigDecimal oldPrice;

    @Column(name = "extra_magnet_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraMagnetPrice = BigDecimal.ZERO;

    @Column(name = "pack_sizes", nullable = false, length = 60)
    private String packSizes;

    @Column(length = 60)
    private String badge;

    @Column(nullable = false)
    private Boolean featured = false;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public List<Integer> getPackSizeList() {
        return Arrays.stream(packSizes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .toList();
    }

    public BigDecimal calculateUnitPrice(int selectedPackSize) {
        List<Integer> sizes = getPackSizeList();
        int minSize = sizes.isEmpty() ? selectedPackSize : sizes.get(0);
        int extra = Math.max(0, selectedPackSize - minSize);
        return basePrice.add(extraMagnetPrice.multiply(BigDecimal.valueOf(extra)));
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public String getDescription() { return description; }
    public String getSizeLabel() { return sizeLabel; }
    public Double getAspectRatio() { return aspectRatio; }
    public String getMagnetType() { return magnetType; }
    public BigDecimal getBasePrice() { return basePrice; }
    public BigDecimal getOldPrice() { return oldPrice; }
    public BigDecimal getExtraMagnetPrice() { return extraMagnetPrice; }
    public String getPackSizes() { return packSizes; }
    public String getBadge() { return badge; }
    public Boolean getFeatured() { return featured; }
    public Integer getSortOrder() { return sortOrder; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
