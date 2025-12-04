package com.controllers;

import com.dto.OrderDto.OrderDTO;
import com.dto.OrderDto.OrderFilterDTO;
import com.dto.OrderDto.UpdateOrderDTO;
import com.dto.OrderItemDto.CreateOrderItemDTO;
import com.services.OrderService;
import com.services.SecurityCheckService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
public class OrderController {
    private final OrderService orderService;
    private final SecurityCheckService securityCheckService;

    @PostMapping("/api/users/{userId}/orders")
    @PreAuthorize("hasRole('admin') or @securityCheck.isUserOwner(#userId, authentication)")
    public ResponseEntity<OrderDTO> createOrder(@PathVariable Integer userId,
                                                @RequestBody @NotEmpty(message = "Order items can't be empty")
                                                List<@Valid CreateOrderItemDTO> createOrderItemDTOs) {
        OrderDTO orderDTO = orderService.createOrder(createOrderItemDTOs, userId);
        return new ResponseEntity<>(orderDTO, HttpStatus.CREATED);
    }

    @GetMapping("/api/users/{userId}/orders")
    @PreAuthorize("hasRole('admin') or @securityCheck.isUserOwner(#userId, authentication)")
    public ResponseEntity<List<OrderDTO>> getOrdersByUserId(@PathVariable Integer userId) {
        List<OrderDTO> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/api/users/{userId}/orders/{orderId}")
    @PreAuthorize("hasRole('admin') or @securityCheck.isUserOwner(#userId, authentication)")
    public ResponseEntity<OrderDTO> getUserOrder(@PathVariable Integer userId,
                                                 @PathVariable Integer orderId,
                                                 Authentication authentication) {
        OrderDTO orderDTO = orderService.getOrderById(orderId, userId,
                securityCheckService.isAdmin(authentication));
        return ResponseEntity.ok(orderDTO);
    }

    @PutMapping("/api/users/{userId}/orders/{orderId}")
    @PreAuthorize("hasRole('admin') or @securityCheck.isUserOwner(#userId, authentication)")
    public ResponseEntity<OrderDTO> updateOrder(@PathVariable Integer userId,
                                                @PathVariable Integer orderId,
                                                @Valid @RequestBody UpdateOrderDTO updateOrderDTO,
                                                Authentication authentication) {
        OrderDTO updatedOrder = orderService.updateOrder(orderId, updateOrderDTO, userId,
                securityCheckService.isAdmin(authentication));
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/api/orders")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(@ModelAttribute OrderFilterDTO filter,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        Page<OrderDTO> ordersPage = orderService.getAllOrders(filter, page, size);
        return ResponseEntity.ok(ordersPage);
    }

    @DeleteMapping("/api/orders/{orderId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Integer orderId) {
        orderService.deleteOrderById(orderId);
        return ResponseEntity.noContent().build();
    }
}