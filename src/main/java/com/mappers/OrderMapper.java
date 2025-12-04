package com.mappers;

import com.dto.OrderDto.OrderDTO;
import com.dto.OrderDto.UpdateOrderDTO;
import com.entities.Order;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface OrderMapper {
    @Mapping(target = "user", ignore = true)
    OrderDTO toDto(Order order);
    @Mapping(source = "user.id", target = "userId")
    Order toEntity(OrderDTO orderDTO);
    List<OrderDTO> toDtoList(List<Order> orders);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateOrderFromDto(UpdateOrderDTO newOrderDTO, @MappingTarget Order oldOrder);
}
