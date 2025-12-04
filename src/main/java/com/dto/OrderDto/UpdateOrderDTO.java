package com.dto.OrderDto;

import com.dto.OrderItemDto.OrderItemDTO;
import com.enums.OrderStatus;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UpdateOrderDTO {
    private OrderStatus status;
    private LocalDateTime deleted;
}
