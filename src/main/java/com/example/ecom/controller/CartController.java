package com.example.ecom.controller;

import com.example.ecom.dto.CartRequest;
import com.example.ecom.dto.CartResponse;
import com.example.ecom.model.CartItem;
import com.example.ecom.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<String> addToCart(
            @RequestHeader("X-USER-ID") String userId,
            @RequestBody CartRequest request
    )
    {
         if(!cartService.addToCart(userId,request)){
             return ResponseEntity.badRequest().body("Product Out of Stock or User Not Found");
         }
         return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeCart(
            @RequestHeader("X-USER-ID") String userId,
            @PathVariable Long productId){
      boolean deleted =   cartService.removeCart(userId,productId);

      return deleted ? ResponseEntity.noContent().build():ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> fetchAllCart(
            @RequestHeader("X-USER-ID") String userId){
        return ResponseEntity.ok(cartService.fetchAllCart(userId));
    }
}
