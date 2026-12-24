package com.easytobuy.product.mapper;

import com.easytobuy.product.dto.request.ProductCreateRequest;
import com.easytobuy.product.dto.response.ProductResponse;
import com.easytobuy.product.entity.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductMapper {
    // Product Request to Entity
    public Product toProductEntity(ProductCreateRequest request){
        Product product= new Product();
        product.setProductName(request.productName());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setActive(request.active());
        return product;
    }

    // Entity to Product Response

    public ProductResponse toProductResponse(Product product){
        return new ProductResponse(
                product.getProductId(),
                product.getProductName(),
                product.getDescription(), product.getCategory(),
                product.getPrice(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    // List of Entity to Response

    public List<ProductResponse> toProductResponseList(List<Product> list){
       return list.stream()
                .map(this::toProductResponse)
               .toList();
    }
}