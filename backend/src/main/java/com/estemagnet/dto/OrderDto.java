package com.estemagnet.dto;

import com.estemagnet.model.Order;
import com.estemagnet.model.OrderItem;
import com.estemagnet.model.OrderItemPhoto;
import com.estemagnet.model.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderDto(
        Long id,
        String orderNumber,
        String customerName,
        String customerPhone,
        String customerEmail,
        String deliveryMethod,
        String deliveryAddress,
        String comment,
        OrderStatus status,
        BigDecimal totalAmount,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<OrderItemDto> items
) {
    public record OrderItemDto(
            Long id,
            Long productId,
            String productName,
            String sizeLabel,
            Integer packSize,
            String finish,
            Boolean withBorder,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            List<PhotoDto> photos
    ) {
        public static OrderItemDto from(OrderItem item) {
            return new OrderItemDto(
                    item.getId(),
                    item.getProductId(),
                    item.getProductName(),
                    item.getSizeLabel(),
                    item.getPackSize(),
                    item.getFinish(),
                    item.getWithBorder(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal(),
                    item.getPhotos().stream().map(PhotoDto::from).toList()
            );
        }
    }

    public record PhotoDto(
            Long id,
            String fileUrl,
            String originalFilename,
            Integer copies,
            Integer sortOrder
    ) {
        public static PhotoDto from(OrderItemPhoto photo) {
            return new PhotoDto(
                    photo.getId(),
                    photo.getFileUrl(),
                    photo.getOriginalFilename(),
                    photo.getCopies(),
                    photo.getSortOrder()
            );
        }
    }

    public static OrderDto from(Order order) {
        return new OrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getCustomerPhone(),
                order.getCustomerEmail(),
                order.getDeliveryMethod(),
                order.getDeliveryAddress(),
                order.getComment(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getItems().stream().map(OrderItemDto::from).toList()
        );
    }
}
