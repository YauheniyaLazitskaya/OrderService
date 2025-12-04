package com.dto.OrderDto;

import com.dto.OrderItemDto.OrderItemDTO;
import com.dto.usersDto.UserDataDTO;
import com.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Integer id;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime deleted;
    private UserDataDTO user;
    private List<OrderItemDTO> orderItems;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
