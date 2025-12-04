package com.unitTests;

import com.dto.ItemDto.ItemDTO;
import com.dto.OrderDto.OrderDTO;
import com.dto.OrderDto.UpdateOrderDTO;
import com.dto.OrderItemDto.CreateOrderItemDTO;
import com.dto.usersDto.UserDataDTO;
import com.entities.Item;
import com.entities.Order;
import com.entities.OrderItem;
import com.enums.OrderStatus;
import com.exceptions.ItemException;
import com.exceptions.OrderException;
import com.mappers.OrderItemMapper;
import com.mappers.OrderMapper;
import com.repositories.ItemRepository;
import com.repositories.OrderRepository;
import com.services.OrderService;
import com.services.UserIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private OrderItemMapper orderItemMapper;

    @Mock private UserIntegrationService userIntegrationService;

    @InjectMocks
    private OrderService orderService;

    private Integer userId = 1;
    private Integer orderId = 10;
    private Item item;
    private Order order;

    private UserDataDTO userDataDTO;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1);
        item.setName("Laptop");
        item.setPrice(BigDecimal.valueOf(1000));

        order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalPrice(BigDecimal.valueOf(2000));

        userDataDTO = new UserDataDTO(userId, "John", "Doe", "test@email.com", true);
    }

    @Test
    void createOrderSuccess() {
        CreateOrderItemDTO itemDTO = new CreateOrderItemDTO();
        itemDTO.setQuantity(2);
        ItemDTO iDto = new ItemDTO();
        iDto.setName("Laptop");
        itemDTO.setItemDTO(iDto);

        when(itemRepository.findByName("Laptop")).thenReturn(Optional.of(item));
        when(orderItemMapper.toEntity(any(CreateOrderItemDTO.class))).thenReturn(new OrderItem());
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);
        when(orderMapper.toDto(any(Order.class))).thenReturn(new OrderDTO());

        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);

        OrderDTO result = orderService.createOrder(List.of(itemDTO), userId);

        assertNotNull(result);
        verify(orderRepository).save(any(Order.class));

        verify(userIntegrationService).getUserInfoSafe(userId);

        verify(orderRepository).save(argThat(o ->
                o.getTotalPrice().compareTo(BigDecimal.valueOf(2000)) == 0
        ));
    }

    @Test
    void createOrderItemNotFound() {
        CreateOrderItemDTO itemDTO = new CreateOrderItemDTO();
        ItemDTO iDto = new ItemDTO();
        iDto.setName("Unknown");
        itemDTO.setItemDTO(iDto);

        when(itemRepository.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(ItemException.class, () -> orderService.createOrder(List.of(itemDTO), userId));

        verifyNoInteractions(userIntegrationService);
    }

    @Test
    void getOrderByIdSuccessOwner() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderMapper.toDto(order)).thenReturn(new OrderDTO());
        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);

        OrderDTO result = orderService.getOrderById(orderId, userId, false);

        assertNotNull(result);
        verify(userIntegrationService).getUserInfoSafe(userId);
    }

    @Test
    void getOrderByIdAccessDenied() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThrows(OrderException.class, () -> orderService.getOrderById(orderId, 999, false));

        verifyNoInteractions(userIntegrationService);
    }

    @Test
    void getOrderByIdSuccessAdminEvenIfDifferentUser() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderMapper.toDto(order)).thenReturn(new OrderDTO());
        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);

        assertDoesNotThrow(() -> orderService.getOrderById(orderId, 999, true));
    }

    @Test
    void getOrdersByUserIdSuccess() {
        when(orderRepository.findAllByUserId(userId)).thenReturn(List.of(order));
        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);
        when(orderMapper.toDto(any())).thenReturn(new OrderDTO());

        List<OrderDTO> results = orderService.getOrdersByUserId(userId);

        assertEquals(1, results.size());
        verify(userIntegrationService, times(1)).getUserInfoSafe(userId);
    }

    @Test
    void getAllOrdersSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        when(orderRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(orderMapper.toDto(any())).thenReturn(new OrderDTO());
        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);

        Page<OrderDTO> result = orderService.getAllOrders(null, 0, 10);

        assertEquals(1, result.getTotalElements());
        verify(userIntegrationService).getUserInfoSafe(userId);
    }

    @Test
    void updateOrderSuccess() {
        UpdateOrderDTO updateDTO = new UpdateOrderDTO();
        updateDTO.setStatus(OrderStatus.PACKED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any())).thenReturn(new OrderDTO());
        when(userIntegrationService.getUserInfoSafe(userId)).thenReturn(userDataDTO);

        orderService.updateOrder(orderId, updateDTO, userId, false);

        verify(orderMapper).updateOrderFromDto(updateDTO, order);
        verify(orderRepository).save(order);
        verify(userIntegrationService).getUserInfoSafe(userId);
    }

    @Test
    void deleteOrderByIdSuccess() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        orderService.deleteOrderById(orderId);
        verify(orderRepository).deleteById(orderId);
    }
}