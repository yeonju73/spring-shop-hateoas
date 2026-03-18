package dev.shop.domain.product.dto.request;

import jakarta.validation.constraints.*;

public record ProductCreateRequest (
        @NotBlank
        @NotNull
        String name,

        @NotBlank
        @Size(max = 1000)
        String description,

        @Min(0)
        Long price,

        @Min(1)
        Long stock,

        @NotBlank
        @NotNull
        String category

){
}
