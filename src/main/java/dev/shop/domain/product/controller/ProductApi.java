package dev.shop.domain.product.controller;

import dev.shop.domain.product.application.ProductService;
import dev.shop.domain.product.dto.request.ProductCreateRequest;
import dev.shop.domain.product.dto.request.ProductUpdateRequest;
import dev.shop.domain.product.dto.response.ProductCreateResponse;
import dev.shop.domain.product.dto.response.ProductDeleteResponse;
import dev.shop.domain.product.dto.response.ProductListResponse;
import dev.shop.domain.product.dto.response.ProductResponse;
import dev.shop.domain.product.dto.response.ProductUpdateResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductApi {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductCreateResponse> create(
            @Valid @RequestBody ProductCreateRequest request,
            @AuthenticationPrincipal Long userId
    ) {
        ProductCreateResponse productCreateResponse = productService.create(request, userId);
        return new ResponseEntity<>(productCreateResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ProductListResponse> getProductList(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ProductListResponse productListResponse = productService.getProductList(category, page, size);
        return new ResponseEntity<>(productListResponse, HttpStatus.OK);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long productId,
            @AuthenticationPrincipal Long userId
    ) {
        ProductResponse productResponse = productService.getProduct(productId, userId);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("@productSecurityService.isOwner(#userId, #productId)")
    public ResponseEntity<ProductDeleteResponse> delete(
            @PathVariable Long productId,
            @AuthenticationPrincipal Long userId
    ) {
        ProductDeleteResponse productDeleteResponse = productService.delete(productId);
        return new ResponseEntity<>(productDeleteResponse, HttpStatus.OK);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("@productSecurityService.isOwner(#userId, #productId)")
    public ResponseEntity<ProductUpdateResponse> update(
            @Valid @RequestBody ProductUpdateRequest request,
            @PathVariable Long productId,
            @AuthenticationPrincipal Long userId
    ) {
        ProductUpdateResponse productUpdateResponse = productService.update(request, productId);
        return new ResponseEntity<>(productUpdateResponse, HttpStatus.OK);
    }
}
