package com.estemagnet.dto;

import com.estemagnet.model.Product;
import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        String slug,
        String name,
        String subtitle,
        String description,
        String sizeLabel,
        Double aspectRatio,
        String magnetType,
        BigDecimal basePrice,
        BigDecimal oldPrice,
        BigDecimal extraMagnetPrice,
        List<Integer> packSizes,
        String badge,
        Boolean featured
) {
    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId(),
                p.getSlug(),
                p.getName(),
                p.getSubtitle(),
                p.getDescription(),
                p.getSizeLabel(),
                p.getAspectRatio(),
                p.getMagnetType(),
                p.getBasePrice(),
                p.getOldPrice(),
                p.getExtraMagnetPrice(),
                p.getPackSizeList(),
                p.getBadge(),
                p.getFeatured()
        );
    }
}
