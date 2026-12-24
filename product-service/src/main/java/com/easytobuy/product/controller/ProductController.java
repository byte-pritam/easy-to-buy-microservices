package com.easytobuy.product.controller;

import com.easytobuy.product.dto.request.ProductCreateRequest;
import com.easytobuy.product.dto.response.ProductResponse;
import com.easytobuy.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private ProductService productService;

    @Autowired
    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @PostMapping
    public ProductResponse saveProduct(@RequestBody ProductCreateRequest request){
        return productService.saveProduct(request);
    }

    @GetMapping("/{productId}")
    public ProductResponse getProductById(@PathVariable Long productId){
        return productService.getProductById(productId);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts(){
        return productService.getAllProducts();
    }
}
