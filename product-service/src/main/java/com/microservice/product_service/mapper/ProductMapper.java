package com.microservice.product_service.mapper;

import com.microservice.product_service.dto.ProductRequest;
import com.microservice.product_service.dto.ProductResponse;
import com.microservice.product_service.model.Product;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product requestToProduct(ProductRequest productRequest);

    ProductResponse productToProductResponse(Product product);

    List<ProductResponse> productToProductResponse(List<Product> product);
}
