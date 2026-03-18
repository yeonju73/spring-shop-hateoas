package dev.shop.domain.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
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
