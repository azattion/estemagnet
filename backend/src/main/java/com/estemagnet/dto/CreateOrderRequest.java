package com.estemagnet.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "Укажите имя")
        @Size(max = 150)
        String customerName,

        @NotBlank(message = "Укажите телефон")
        @Size(max = 50)
        String customerPhone,

        @Email(message = "Некорректный email")
        @Size(max = 150)
        String customerEmail,

        @NotBlank(message = "Выберите способ доставки")
        String deliveryMethod,

        String deliveryAddress,

        String comment,

        @NotEmpty(message = "Корзина пуста")
        @Valid
        List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer packSize,
            @NotBlank String finish,
            Boolean withBorder,
            @NotNull @Min(1) Integer quantity,
            @NotEmpty(message = "Добавьте хотя бы одну фотографию")
            @Valid
            List<PhotoRequest> photos
    ) {}

    public record PhotoRequest(
            @NotBlank String fileUrl,
            String originalFilename,
            @Min(1) Integer copies
    ) {}
}
