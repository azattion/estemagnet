package com.estemagnet.service;

import com.estemagnet.dto.CreateOrderRequest;
import com.estemagnet.dto.OrderDto;
import com.estemagnet.model.*;
import com.estemagnet.repository.OrderRepository;
import com.estemagnet.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderDto createOrder(CreateOrderRequest req) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerName(req.customerName().trim());
        order.setCustomerPhone(req.customerPhone().trim());
        order.setCustomerEmail(req.customerEmail() != null ? req.customerEmail().trim() : null);
        order.setDeliveryMethod(req.deliveryMethod().trim().toUpperCase());
        order.setDeliveryAddress(req.deliveryAddress() != null ? req.deliveryAddress().trim() : null);
        order.setComment(req.comment() != null ? req.comment().trim() : null);
        order.setStatus(OrderStatus.NEW);

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderItemRequest itemReq : req.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new NoSuchElementException("Товар не найден: " + itemReq.productId()));

            BigDecimal unitPrice = product.calculateUnitPrice(itemReq.packSize());
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(lineTotal);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setSizeLabel(product.getSizeLabel());
            item.setPackSize(itemReq.packSize());
            item.setFinish(itemReq.finish().toUpperCase());
            item.setWithBorder(Boolean.TRUE.equals(itemReq.withBorder()));
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(unitPrice);
            item.setLineTotal(lineTotal);

            int sortOrder = 0;
            for (CreateOrderRequest.PhotoRequest photoReq : itemReq.photos()) {
                OrderItemPhoto photo = new OrderItemPhoto();
                photo.setFileUrl(photoReq.fileUrl());
                photo.setOriginalFilename(photoReq.originalFilename());
                photo.setCopies(photoReq.copies() != null ? photoReq.copies() : 1);
                photo.setSortOrder(sortOrder++);
                item.addPhoto(photo);
            }

            order.addItem(item);
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);
        return OrderDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrders(OrderStatus status) {
        List<Order> orders = status == null
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByStatusOrderByCreatedAtDesc(status);
        return orders.stream().map(OrderDto::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .map(OrderDto::from)
                .orElseThrow(() -> new NoSuchElementException("Заказ не найден: " + orderNumber));
    }

    @Transactional
    public OrderDto updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Заказ не найден: " + id));
        order.setStatus(status);
        return OrderDto.from(orderRepository.save(order));
    }

    private String generateOrderNumber() {
        int year = Year.now().getValue();
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "EM-" + year + "-" + rand;
    }
}
