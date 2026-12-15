package com.example.ecom.service;

import com.example.ecom.dto.CartRequest;
import com.example.ecom.dto.CartResponse;
import com.example.ecom.model.CartItem;
import com.example.ecom.model.Product;
import com.example.ecom.model.User;
import com.example.ecom.repository.CartRepository;
import com.example.ecom.repository.ProductRepository;
import com.example.ecom.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    @Autowired
    public CartService(ProductRepository productRepository, UserRepository userRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
    }

    public boolean addToCart(String userId, CartRequest request) {
        // Look for product
        Optional<Product> productOptional = productRepository.findById(request.getProductId());
        if(productOptional.isEmpty()) return false;

        Product product = productOptional.get();
        if(product.getStockQuantity() < request.getQuantity()) return false;

        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
        if(userOpt.isEmpty()) return false;

        User user = userOpt.get();
        CartItem existingCartItem = cartRepository.findByUserAndProduct(user,product);
        if(existingCartItem != null){
            // update quantity
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
            cartRepository.save(existingCartItem);
        }
        else{
            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cartRepository.save(cartItem);
        }
        return true;
    }

    public boolean removeCart(String userId, Long productId) {
        return userRepository.findById(Long.valueOf(userId))
                .flatMap(user -> productRepository.findById(productId)
                        .map(product -> {
                            cartRepository.deleteByUserAndProduct(user,product);
                            return true;
                        }))
                .orElse(false);
    }

    public List<CartResponse> fetchAllCart(String userId) {
        Optional<User> userOpt =  userRepository.findById(Long.valueOf(userId));
        if(userOpt.isEmpty()) return new ArrayList<>();

        return cartRepository.findByUser(userOpt.get()).stream().map(this::mapCartItemToCartResponse).collect(Collectors.toList());
    }

    private CartResponse mapCartItemToCartResponse(CartItem cartItem) {
        CartResponse cartResponse = new CartResponse();
        cartResponse.setProductId(cartItem.getProduct().getId());
        cartResponse.setQuantity(cartItem.getQuantity());
        cartResponse.setPrice(cartItem.getPrice());

        return cartResponse;
    }

}
