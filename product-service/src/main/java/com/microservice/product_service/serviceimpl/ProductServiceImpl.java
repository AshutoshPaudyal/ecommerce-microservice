package com.microservice.product_service.serviceimpl;

import com.microservice.product_service.dto.ProductRequest;
import com.microservice.product_service.dto.ProductResponse;
import com.microservice.product_service.mapper.ProductMapper;
import com.microservice.product_service.repository.ProductRepository;
import com.microservice.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;
    @Override
    public void createProduct(ProductRequest productRequest) {

        var product = productMapper.requestToProduct(productRequest);
        productRepository.save(product);

        log.info("Product {} is created successfully",product.getId());
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        var allProducts = productRepository.findAll();
        return productMapper.productToProductResponse(allProducts);
    }
}
