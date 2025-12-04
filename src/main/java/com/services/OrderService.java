package com.services;


import com.controllers.UserFeignClient;
import com.dto.OrderDto.OrderDTO;
import com.dto.OrderDto.OrderFilterDTO;
import com.dto.OrderDto.UpdateOrderDTO;
import com.dto.OrderItemDto.CreateOrderItemDTO;
import com.dto.usersDto.UserDTO;
import com.dto.usersDto.UserDataDTO;
import com.entities.Item;
import com.entities.Order;
import com.entities.OrderItem;
import com.enums.OrderStatus;
import com.exceptions.ItemException;
import com.exceptions.OrderException;
import com.mappers.ItemMapper;
import com.mappers.OrderItemMapper;
import com.mappers.OrderMapper;
import com.mappers.UserMapper;
import com.repositories.ItemRepository;
import com.repositories.OrderItemRepository;
import com.repositories.OrderRepository;
import com.specifications.OrderSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ItemRepository itemRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final UserFeignClient userFeignClient;
    private final UserIntegrationService userIntegrationService;

    @Transactional
    public OrderDTO createOrder(List<CreateOrderItemDTO> createOrderItemDTOs, Integer userId) {
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.CREATED);
        BigDecimal totalPrice = BigDecimal.ZERO;
        for(CreateOrderItemDTO createOrderItemDTO : createOrderItemDTOs) {
            Item item = itemRepository.findByName(createOrderItemDTO.getItemDTO().getName()).orElseThrow(()
                    -> new ItemException("Item with name: " + createOrderItemDTO.getItemDTO().getName()
                    + ", not found."));
            totalPrice = totalPrice.add(item.getPrice().
                    multiply(BigDecimal.valueOf(createOrderItemDTO.getQuantity())));
            OrderItem orderItem = orderItemMapper.toEntity(createOrderItemDTO);
            orderItem.setItem(item);
            order.addOrderItem(orderItem);
        }
        order.setTotalPrice(totalPrice);
        order.setDeleted(null);
        Order savedOrder = orderRepository.save(order);
        OrderDTO responseDto = orderMapper.toDto(savedOrder);
        responseDto.setUser(userIntegrationService.getUserInfoSafe(userId));
        return responseDto;
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Integer orderId, Integer userId, Boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order not found with id: " + orderId));
        if(!isAdmin && !order.getUserId().equals(userId))
            throw new OrderException("User (id=" + userId +") not owner of this order (id=" + orderId + ").");
        OrderDTO orderDTO = orderMapper.toDto(order);
        orderDTO.setUser(userIntegrationService.getUserInfoSafe(order.getUserId()));
        return orderDTO;
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUserId(Integer userId){
        List<Order> orders = orderRepository.findAllByUserId(userId);
        if (orders.isEmpty()) return Collections.emptyList();
        UserDataDTO userDataDTO = userIntegrationService.getUserInfoSafe(userId);
        return orders.stream().map(order -> {
                OrderDTO dto = orderMapper.toDto(order);
                dto.setUser(userDataDTO);
                return dto;
                }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(OrderFilterDTO filter, int page, int size){
        Specification<Order> spec = Specification.where(null);
        if (filter != null) {
            spec = spec.and(OrderSpecification.hasStatus(filter.getStatus()))
                    .and(OrderSpecification.createdAtRange(filter.getCreatedLowLimit(),
                            filter.getCreatedHighLimit()));
        }
        return orderRepository.findAll(spec, PageRequest.of(page, size))
                .map(order -> {
                    OrderDTO dto = orderMapper.toDto(order);
                    dto.setUser(userIntegrationService.getUserInfoSafe(order.getUserId()));
                    return dto;
                });
    }

    @Transactional
    public OrderDTO updateOrder(Integer orderId, UpdateOrderDTO updateOrderDTO, Integer userId, Boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order not found: " + orderId));
        if(!isAdmin && !order.getUserId().equals(userId))
            throw new OrderException("User (id=" + userId +") not owner of this order (id=" + orderId + ").");
        orderMapper.updateOrderFromDto(updateOrderDTO, order);
        Order updatedOrder = orderRepository.save(order);
        OrderDTO responseDto = orderMapper.toDto(updatedOrder);
        responseDto.setUser(userIntegrationService.getUserInfoSafe(updatedOrder.getUserId()));
        return responseDto;
    }

    @Transactional
    public void deleteOrderById(Integer orderId) {
        if(!orderRepository.existsById(orderId))
            throw new OrderException("Order not found with id: " + orderId);
        orderRepository.deleteById(orderId);
    }
}


