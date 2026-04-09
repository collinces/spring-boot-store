package com.codewithmosh.store.mappers;

import com.codewithmosh.store.products.ProductDto;
import com.codewithmosh.store.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    ProductDto productToProductDto(Product product);
    Product toEntity(ProductDto request);

    // when updating existing product we tell mapstruct not to change id value
    @Mapping(target = "id", ignore = true)
    void updateProduct(ProductDto request, @MappingTarget Product product);
}
