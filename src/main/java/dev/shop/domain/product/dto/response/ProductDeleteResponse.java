package dev.shop.domain.product.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;

@Getter
@Builder
@JsonPropertyOrder({"id", "name", "description", "price", "stock", "category", "userId", "_links"})
public class ProductDeleteResponse extends RepresentationModel<ProductDeleteResponse> {
    private Long id;
    private String name;
    private String description;
    private Long price;
    private Long stock;
    private String category;
    private Long userId;
}