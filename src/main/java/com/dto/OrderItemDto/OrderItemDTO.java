package com.dto.OrderItemDto;

import com.dto.ItemDto.ItemDTO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderItemDTO {
    private Integer id;
    private Integer orderId;
    private ItemDTO item;
    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
