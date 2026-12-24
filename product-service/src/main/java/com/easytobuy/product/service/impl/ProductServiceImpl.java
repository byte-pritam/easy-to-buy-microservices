package com.easytobuy.product.service.impl;

import com.easytobuy.product.dto.request.ProductCreateRequest;
import com.easytobuy.product.dto.response.ProductResponse;
import com.easytobuy.product.entity.Product;
import com.easytobuy.product.mapper.ProductMapper;
import com.easytobuy.product.repository.ProductRepository;
import com.easytobuy.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private ProductRepository productRepository;
    private ProductMapper productMapper;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository,
                              ProductMapper productMapper){
        this.productRepository=productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public ProductResponse saveProduct(ProductCreateRequest request) {

        return productMapper.toProductResponse( productRepository.save(productMapper.toProductEntity(request)));
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productMapper.toProductResponseList(productRepository.findAll());
    }

    @Override
    public ProductResponse getProductById(Long productId) {

        return productMapper.toProductResponse(productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found :"+productId)));
    }

    @Override
    public ProductResponse updateProduct(ProductCreateRequest request, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found : "+productId));
        product.setProductName(request.productName());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(request.category());
        product.setActive(request.active());
        return productMapper.toProductResponse( productRepository.save(product));
    }

    @Override
    public ProductResponse deleteProduct(Long productId) {
        return null;
    }
}
