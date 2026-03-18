package dev.shop.domain.product.application;

import dev.shop.domain.product.controller.ProductApi;
import dev.shop.domain.product.dao.ProductRepository;
import dev.shop.domain.product.domain.Product;
import dev.shop.domain.product.dto.request.ProductCreateRequest;
import dev.shop.domain.product.dto.request.ProductUpdateRequest;
import dev.shop.domain.product.dto.response.ProductCreateResponse;
import dev.shop.domain.product.dto.response.ProductDeleteResponse;
import dev.shop.domain.product.dto.response.ProductListResponse;
import dev.shop.domain.product.dto.response.ProductResponse;
import dev.shop.domain.product.dto.response.ProductUpdateResponse;
import dev.shop.domain.user.dao.UserRepository;
import dev.shop.domain.user.domain.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProductCreateResponse create(ProductCreateRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(EntityNotFoundException::new);

        Product product = Product.of(
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.category(),
                user
        );

        Product savedProduct = productRepository.save(product);

        ProductCreateResponse productCreateResponse =  ProductCreateResponse.builder()
                .id(savedProduct.getId())
                .name(savedProduct.getName())
                .price(savedProduct.getPrice())
                .stock(savedProduct.getStock())
                .category(savedProduct.getCategory())
                .userId(savedProduct.getUser().getId())
                .build();

        productCreateResponse.add(linkTo(methodOn(ProductApi.class).getProduct(savedProduct.getId(), null)).withSelfRel());
        productCreateResponse.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        Link listLink = linkTo(methodOn(ProductApi.class).getProductList(null, 0, 10)).withRel("list-products");
        productCreateResponse.add(listLink.withType("GET"));

        Link updateLink = linkTo(methodOn(ProductApi.class).update(null, savedProduct.getId(), savedProduct.getUser().getId())).withRel("update-product");
        productCreateResponse.add(updateLink.withType("PUT"));

        Link deleteLink = linkTo(methodOn(ProductApi.class).delete(savedProduct.getId(), savedProduct.getUser().getId())).withRel("delete-product");
        productCreateResponse.add(deleteLink.withType("DELETE"));

        return productCreateResponse;
    }

    public ProductResponse getProduct(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(EntityNotFoundException::new);

        ProductResponse response =  ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .userId(product.getUser().getId())
                .build();

        response.add(linkTo(methodOn(ProductApi.class).getProduct(product.getId(), null)).withSelfRel());
        response.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        boolean isOwner = userId != null && userId.equals(product.getUser().getId());
        if (isOwner) {
            Link updateLink = linkTo(methodOn(ProductApi.class).update(null, product.getId(), userId)).withRel("update-product");
            response.add(updateLink.withType("PUT"));

            Link deleteLink = linkTo(methodOn(ProductApi.class).delete(product.getId(), userId)).withRel("delete-product");
            response.add(deleteLink.withType("DELETE"));
        }

        return response;
    }

    public ProductListResponse getProductList(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        List<Product> products = (category != null)
                ? productRepository.findByCategory(category, pageable).getContent()
                : productRepository.findAll(pageable).getContent();

        List<ProductResponse> productResponses = products.stream()
                .map(p -> ProductResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .price(p.getPrice())
                        .stock(p.getStock())
                        .category(p.getCategory())
                        .userId(p.getUser().getId())
                        .build())
                .toList();

        ProductListResponse productListResponse = ProductListResponse.builder()
                .products(productResponses)
                .build();

        productListResponse.add(Link.of("/swagger-ui/index.html").withRel("profile"));
        productListResponse.add(linkTo(methodOn(ProductApi.class).getProductList(category, page, size)).withSelfRel());
        productListResponse.add(linkTo(methodOn(ProductApi.class).getProductList(category, page + 1, size)).withSelfRel());

        return productListResponse;

    }

    @Transactional
    public ProductDeleteResponse delete(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(EntityNotFoundException::new);

        productRepository.delete(product);

        ProductDeleteResponse productDeleteResponse = ProductDeleteResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .userId(product.getUser().getId())
                .build();

        productDeleteResponse.add(linkTo(methodOn(ProductApi.class).getProduct(product.getId(), null)).withSelfRel());
        productDeleteResponse.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        Link listLink = linkTo(methodOn(ProductApi.class).getProductList(null, 0, 10)).withRel("list-products");
        productDeleteResponse.add(listLink.withType("GET"));

        return productDeleteResponse;
    }

    public ProductUpdateResponse update(ProductUpdateRequest request, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(EntityNotFoundException::new);

        product.update(request.name(), request.description(), request.price(), request.stock(), request.category());

        ProductUpdateResponse productUpdateResponse = ProductUpdateResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .userId(product.getUser().getId())
                .build();

        Link selfLink = linkTo(methodOn(ProductApi.class).getProduct(product.getId(), null)).withSelfRel();
        productUpdateResponse.add(selfLink.withType("GET"));

        productUpdateResponse.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        Link listLink = linkTo(methodOn(ProductApi.class).getProductList(null, 0, 10)).withRel("list-products");
        productUpdateResponse.add(listLink.withType("GET"));

        Link deleteLink = linkTo(methodOn(ProductApi.class).delete(product.getId(), product.getUser().getId())).withRel("delete-product");
        productUpdateResponse.add(deleteLink.withType("DELETE"));

        return productUpdateResponse;

    }
}
