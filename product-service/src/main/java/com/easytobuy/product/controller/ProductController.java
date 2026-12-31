package com.easytobuy.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.easytobuy.product.dto.request.ProductCreateRequest;
import com.easytobuy.product.dto.response.ProductResponse;
import com.easytobuy.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Products")
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private ProductService productService;

    @Autowired
    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @Operation(summary = "Create a product")
    @PostMapping
    public ProductResponse saveProduct(@RequestBody ProductCreateRequest request){
        return productService.saveProduct(request);
    }

    @Operation(summary = "Get a product")
    @GetMapping("/{productId}")
    public ProductResponse getProductById(@PathVariable Long productId){
        return productService.getProductById(productId);
    }

    @Operation(summary = "List products")
    @GetMapping
    public List<ProductResponse> getAllProducts(){
        return productService.getAllProducts();
    }
}
