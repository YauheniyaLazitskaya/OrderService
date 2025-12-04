package com.dto.OrderDto;

import com.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class OrderFilterDTO {
    private OrderStatus status;
    private LocalDateTime createdLowLimit;
    private LocalDateTime createdHighLimit;
}
