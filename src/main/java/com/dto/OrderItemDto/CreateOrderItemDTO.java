package com.dto.OrderItemDto;

import com.dto.ItemDto.ItemDTO;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateOrderItemDTO {
    //@NotNull(message = "OrderItem must have order id.")
    @Positive(message = "Order id must me more than 0.")
    private Integer orderId;

    @NotNull(message = "OrderItem must have an item.")
    private ItemDTO itemDTO;

    @NotNull(message = "OrderItem must have quantity of item.")
    @Positive(message = "Quantity of item must me more than 0.")
    private Integer quantity;
}
