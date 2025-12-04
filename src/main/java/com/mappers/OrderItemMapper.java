package com.mappers;

import com.dto.OrderItemDto.CreateOrderItemDTO;
import com.dto.OrderItemDto.OrderItemDTO;
import com.dto.OrderItemDto.UpdateOrderItemDTO;
import com.entities.OrderItem;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ItemMapper.class})
public interface OrderItemMapper {
    @Mapping(source = "order.id", target = "orderId")
    OrderItemDTO toDto(OrderItem orderItem);
    OrderItem toEntity(OrderItemDTO orderItemDTO);
    OrderItem toEntity(CreateOrderItemDTO createOrderItemDTO);
    List<OrderItemDTO> toDtoList(List<OrderItem> orderItems);

}
