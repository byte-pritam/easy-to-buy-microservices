package com.easytobuy.product.service;

import com.easytobuy.product.dto.request.ProductCreateRequest;
import com.easytobuy.product.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {
    public ProductResponse saveProduct(ProductCreateRequest request);
    public List<ProductResponse> getAllProducts();
    public ProductResponse getProductById(Long productId);
    public ProductResponse updateProduct(ProductCreateRequest request, Long productId);
    public ProductResponse deleteProduct(Long productId);

}
