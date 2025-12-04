package com.dto.OrderItemDto;

import com.dto.ItemDto.ItemDTO;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdateOrderItemDTO {
    @NotNull(message = "Quantity of item must me more than 0 for updating.")
    @Positive(message = "Quantity of item must me more than 0.")
    private Integer quantity;
}
