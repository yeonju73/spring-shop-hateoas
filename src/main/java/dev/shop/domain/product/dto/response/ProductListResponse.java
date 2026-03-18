package dev.shop.domain.product.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;

import java.util.List;

@Getter
@Builder
@JsonPropertyOrder({"products", "_links"})
public class ProductListResponse extends RepresentationModel<ProductListResponse> {
    private List<ProductResponse> products;
}
