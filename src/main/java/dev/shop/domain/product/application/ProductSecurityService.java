package dev.shop.domain.product.application;

import dev.shop.domain.product.dao.ProductRepository;
import dev.shop.domain.product.domain.Product;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("productSecurityService")
@RequiredArgsConstructor
public class ProductSecurityService {

    private final ProductRepository productRepository;

    public boolean isOwner(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(EntityNotFoundException::new);
        return product.getUser().getId().equals(userId);
    }
}