package com.example.ecom.service;

import com.example.ecom.dto.OrderItemDTO;
import com.example.ecom.dto.OrderResponse;
import com.example.ecom.model.*;
import com.example.ecom.repository.CartRepository;
import com.example.ecom.repository.OrderRepository;
import com.example.ecom.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;

    @Autowired
    public OrderService(UserRepository userRepository, CartRepository cartRepository, OrderRepository orderRepository, CartService cartService) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.cartService = cartService;
    }

    public Optional<OrderResponse> createOrder(String userId) {
        List<CartItem> cartItemList = cartService.fetchAllCart(userId);
        if(cartItemList.isEmpty()){
            return Optional.empty();
        }

        // validate for users
        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
         if(userOpt.isEmpty()) {
            return Optional.empty();
         }

        // calculate total price
        BigDecimal totalPrice = cartItemList
                .stream()
                .map(item -> item.getPrice())
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        // create order
        Order order = new Order();
                order.setTotalAmount(totalPrice);
                order.setUser(userOpt.get());
                order.setStatus(OrderStatus.CONFIRMED);
        List<OrderItem> orderItems = cartItemList.stream().map(item -> new OrderItem(
                null,
                item.getProduct(),
                item.getQuantity(),
                item.getPrice(),
                order
        )).collect(Collectors.toList());

        order.setItems(orderItems);
        orderRepository.save(order);

        // clear the cart
         userRepository.findById(Long.valueOf(userId)).ifPresent(user -> cartRepository.deleteByUser(user));

         return Optional.of(mapOrderToOrderResponse(order));
    }

private OrderResponse mapOrderToOrderResponse(Order order) {
    OrderResponse orderResponse = new OrderResponse();

    orderResponse.setId(order.getId());
    orderResponse.setStatus(order.getStatus());
    orderResponse.setTotalAmount(order.getTotalAmount());
    orderResponse.setCreatedAt(order.getCreatedAt());

    if(!order.getItems().isEmpty()){
        List<OrderItemDTO> orderItemDTOList = order.getItems().stream().map(this::mapOrderItemToOrderItemDTO).collect(Collectors.toList());
        orderResponse.setItems(orderItemDTOList);
    }

    return orderResponse;
}

private OrderItemDTO mapOrderItemToOrderItemDTO(OrderItem orderItem) {
    OrderItemDTO orderItemDTO = new OrderItemDTO();
    orderItemDTO.setId(orderItem.getId());
    orderItemDTO.setProductId(orderItem.getProduct().getId());
    orderItemDTO.setPrice(orderItem.getPrice());
    orderItemDTO.setQuantity(orderItem.getQuantity());
    return orderItemDTO;
}
}
