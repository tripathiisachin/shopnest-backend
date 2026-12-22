package dev.sachin.productcatalogservice.controller;

import dev.sachin.productcatalogservice.dto.CategoryDto;
import dev.sachin.productcatalogservice.dto.ProductDto;
import dev.sachin.productcatalogservice.dto.ProductPitchDto;
import dev.sachin.productcatalogservice.mappers.ProductMapper;
import dev.sachin.productcatalogservice.model.Product;
import dev.sachin.productcatalogservice.service.IProductService;
import dev.sachin.productcatalogservice.service.PitchService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final IProductService productService;
    private final PitchService pitchService;
   // private final IProductService supplierService;
    private final ProductMapper productMapper;

    public ProductController(IProductService productService,
                             PitchService pitchService,
                          //   @Qualifier("dummyProductService") IProductService supplierService,
                             ProductMapper productMapper) {
        this.productService = productService;
        this.pitchService = pitchService;
       // this.supplierService = supplierService;
        this.productMapper = productMapper;
    }

    @GetMapping
    List<ProductDto> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        List<ProductDto> productDtos = new ArrayList<>();
        for(Product product: products) {
            productDtos.add(productMapper.toDto(product));
        }
        return productDtos;
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductDto> getProductById(@PathVariable("id") UUID id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        }
        return new ResponseEntity<>(productMapper.toDto(product), HttpStatus.OK);
    }



    @GetMapping("/{id}/pitch")
    public ResponseEntity<ProductPitchDto> generatePitch(@PathVariable UUID id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        ProductPitchDto productPitchDto = new ProductPitchDto();
        productPitchDto.setId(product.getId());
        productPitchDto.setPitch(pitchService.generatePitch(product));
        return new ResponseEntity<>(productPitchDto, HttpStatus.OK);

    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
        Product product = productService.createProduct(productDto);
        return new ResponseEntity<>(productMapper.toDto(product), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable("id") UUID id,
                                                    @RequestBody ProductDto productDto) {
        Product product = productService.updateProduct(id, productDto);
        if (product == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(productMapper.toDto(product), HttpStatus.OK);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        boolean isDeleted = productService.deleteProductById(id);
        if (isDeleted) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/search")
    public PagedModel<ProductDto> getProductsInPriceRange(
                                   @RequestParam(required = false) BigDecimal minPrice,
                                   @RequestParam(required = false) BigDecimal maxPrice,
                                   Pageable pageable) {

        Page<ProductDto> products = productService
                .getProductsInPriceRange(minPrice,maxPrice,pageable)
                .map(x -> productMapper.toDto(x));

        return new PagedModel<>(products);

    }
}

