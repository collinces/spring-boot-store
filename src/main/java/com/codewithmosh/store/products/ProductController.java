package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.ProductDto;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    @GetMapping()
    public List<ProductDto> getProducts(@RequestParam(required = false, name = "categoryId") Byte categoryId) {
        List<Product> products;
        if(categoryId != null) {
            products = productRepository.findByCategoryId(categoryId);
        } else
            products = productRepository.findAllWithCategoryId(); // get all products from product table in db

        return products
                .stream() // we use stream api to map products obj to product dto
                .map(productMapper::productToProductDto) // automatically mapping product to productdto
                .toList(); // map returns a stream obj. here we convert it to a list

    }

    @GetMapping("/{id}")
    // with Generic class ResponseEntity we can customize our http response code
    public ResponseEntity<ProductDto> findProductById(@PathVariable long id) {
        var product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        var productDto = productMapper.productToProductDto(product);
        return ResponseEntity.ok(productDto);
    }

    @PostMapping()
    public ResponseEntity<ProductDto> addProduct(@RequestBody ProductDto request, UriComponentsBuilder uriBuilder) {
        // we get category id from our request payload
        var category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        if (category == null) {
            return ResponseEntity.badRequest().build(); // 400 bad request
        }

        var product = productMapper.toEntity(request); // mapping request obj to product obj entity
        product.setCategory(category); // assigning the category id to product before saving
        productRepository.save(product);

        var productDto = productMapper.productToProductDto(product); // mapping product to productDto
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(productDto.getId()).toUri(); // get an uri for new product added

        return ResponseEntity.created(uri).body(productDto); // returning a 201 http status

    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable(name = "id") long id, @RequestBody ProductDto request) {
        var category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        if (category == null) {
            return ResponseEntity.badRequest().build(); // 400 bad request
        }
        var product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        productMapper.updateProduct(request, product);
        product.setCategory(category);
        productRepository.save(product);
        var productDto = productMapper.productToProductDto(product);
        return ResponseEntity.ok(productDto);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable(name = "id") long id) {
        var product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        productRepository.delete(product);
        return ResponseEntity.noContent().build(); // return 204 No Content
    }
}
