package dev.sachin.productcatalogservice.dto;

import dev.sachin.productcatalogservice.model.Category;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class ProductDto {

    private UUID id;

    private String name;

    private BigDecimal price;

    private String description;

    private CategoryDto category;

    private String imageUrl;
}
