package com.example.ecom.service;

import com.example.ecom.dto.ProductRequest;
import com.example.ecom.dto.ProductResponse;
import com.example.ecom.model.Product;
import com.example.ecom.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository ;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        mapProductRequestToProduct(productRequest,product);
        return mapProductToProductResponse(productRepository.save(product));
    }

    public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest) {

        return productRepository.findById(id).map(existingProduct ->{
           Product updatedProduct =   mapProductRequestToProduct(productRequest,existingProduct);
           return mapProductToProductResponse(productRepository.save(updatedProduct));
        });
    }

    public List<ProductResponse> fetchAllProducts() {
        return productRepository.findByActiveTrue().stream().map(this::mapProductToProductResponse).collect(Collectors.toList());
    }

    public List<ProductResponse> searchProduct(String keyword) {
        return productRepository.searchProducts(keyword).stream().map(this::mapProductToProductResponse).collect(Collectors.toList());
    }

    public Boolean deleteProduct(Long id) {
        return  productRepository.findById(id).map(p -> {
            p.setActive(false);
            productRepository.save(p);
            return true;
        }).orElse(false);
    }

    private Product mapProductRequestToProduct(ProductRequest productRequest, Product product) {
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(productRequest.getImageUrl());
        return product;
    }

    private ProductResponse mapProductToProductResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setCategory(product.getCategory());
        response.setImageUrl(product.getImageUrl());
        response.setActive(product.getActive());

        return response;
    }
}
