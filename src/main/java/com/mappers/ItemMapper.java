package com.mappers;

import com.dto.ItemDto.CreateItemDTO;
import com.dto.ItemDto.ItemDTO;
import com.dto.ItemDto.UpdateItemDTO;
import com.entities.Item;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ItemMapper {
    ItemDTO toDTO(Item item);
    Item toEntity(ItemDTO itemDTO);
    Item toEntity(CreateItemDTO createItemDTO);
    List<ItemDTO> toDtoList(List<Item> items);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateItemFromDTO(UpdateItemDTO newItemDTO, @MappingTarget Item oldItem);
}
