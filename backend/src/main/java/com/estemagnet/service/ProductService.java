package com.estemagnet.service;

import com.estemagnet.dto.ProductDto;
import com.estemagnet.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAllByOrderBySortOrderAscIdAsc()
                .stream()
                .map(ProductDto::from)
                .toList();
    }

    public ProductDto getBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .map(ProductDto::from)
                .orElseThrow(() -> new NoSuchElementException("Товар не найден: " + slug));
    }
}
