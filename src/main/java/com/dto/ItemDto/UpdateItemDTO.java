package com.dto.ItemDto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateItemDTO {
    @Size(max = 60, min = 3, message = "Name must be more than 3 and less than 60 characters.")
    private String name;

    @Positive(message = "Price must be more than 0.")
    private BigDecimal price;
}
