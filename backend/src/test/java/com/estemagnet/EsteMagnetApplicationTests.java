package com.estemagnet;

import com.estemagnet.dto.CreateOrderRequest;
import com.estemagnet.dto.OrderDto;
import com.estemagnet.dto.ProductDto;
import com.estemagnet.service.OrderService;
import com.estemagnet.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class EsteMagnetApplicationTests {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Test
    void loadsSeededProductsAndCreatesOrder() {
        List<ProductDto> products = productService.getAllProducts();
        assertThat(products).hasSizeGreaterThanOrEqualTo(6);

        ProductDto first = products.get(0);
        CreateOrderRequest req = new CreateOrderRequest(
                "Алина Смирнова",
                "+7 999 123-45-67",
                "alina@example.com",
                "COURIER",
                "ул. Пушкина, д. 10, кв. 5",
                "Пожалуйста, упакуйте в подарок",
                List.of(new CreateOrderRequest.OrderItemRequest(
                        first.id(),
                        9,
                        "GLOSSY",
                        true,
                        1,
                        List.of(new CreateOrderRequest.PhotoRequest("/uploads/sample.jpg", "vacation.jpg", 9))
                ))
        );

        OrderDto created = orderService.createOrder(req);
        assertThat(created.orderNumber()).startsWith("EM-");
        assertThat(created.items()).hasSize(1);
        assertThat(created.totalAmount()).isPositive();
    }
}
