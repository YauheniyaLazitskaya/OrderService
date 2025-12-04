package com.services;

import com.dto.ItemDto.CreateItemDTO;
import com.dto.ItemDto.ItemDTO;
import com.dto.ItemDto.UpdateItemDTO;
import com.entities.Item;
import com.exceptions.ItemException;
import com.mappers.ItemMapper;
import com.repositories.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    @Transactional
    public ItemDTO createItem(CreateItemDTO createItemDTO) {
        if(itemRepository.findByName(createItemDTO.getName()).isPresent()) {
            throw new RuntimeException("Item with name: " + createItemDTO.getName() + ", already exists.");
        }
        Item item = itemMapper.toEntity(createItemDTO);
        itemRepository.save(item);
        return itemMapper.toDTO(item);
    }

    @Transactional(readOnly = true)
    public ItemDTO getItemById(Integer id) {
        Item item = itemRepository.findById(id).orElseThrow(()
                -> new ItemException("Item with id: " + id + " not found."));
        return itemMapper.toDTO(item);
    }

    @Transactional
    public ItemDTO updateItem(Integer itemId, UpdateItemDTO updateItemDTO) {
        Item item = itemRepository.findById(itemId).orElseThrow(()
                -> new ItemException("Item with id: " + itemId + " not found."));
        itemMapper.updateItemFromDTO(updateItemDTO, item);
        Item savedItem = itemRepository.save(item);
        return itemMapper.toDTO(savedItem);
    }

    @Transactional(readOnly = true)
    public Page<ItemDTO> getAllItems(int page, int size) {
        return itemRepository.findAll(PageRequest.of(page, size)).map(itemMapper::toDTO);
    }
}
