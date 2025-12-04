package com.unitTests;

import com.dto.ItemDto.CreateItemDTO;
import com.dto.ItemDto.ItemDTO;
import com.dto.ItemDto.UpdateItemDTO;
import com.entities.Item;
import com.exceptions.ItemException;
import com.mappers.ItemMapper;
import com.repositories.ItemRepository;
import com.services.ItemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemService itemService;

    @Test
    void createItemSuccess() {
        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("New Item");
        createDto.setPrice(BigDecimal.valueOf(100));

        Item itemEntity = new Item("New Item", BigDecimal.valueOf(100));
        ItemDTO itemDto = new ItemDTO();
        itemDto.setName("New Item");

        when(itemRepository.findByName("New Item")).thenReturn(Optional.empty());
        when(itemMapper.toEntity(createDto)).thenReturn(itemEntity);
        when(itemRepository.save(any(Item.class))).thenReturn(itemEntity);
        when(itemMapper.toDTO(itemEntity)).thenReturn(itemDto);

        ItemDTO result = itemService.createItem(createDto);

        assertNotNull(result);
        assertEquals("New Item", result.getName());
        verify(itemRepository).save(itemEntity);
    }

    @Test
    void createItemDuplicateNameThrowException() {
        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("Existing Item");
        createDto.setPrice(BigDecimal.TEN);

        when(itemRepository.findByName("Existing Item")).thenReturn(Optional.of(new Item()));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> itemService.createItem(createDto));

        assertTrue(exception.getMessage().contains("already exists"));
        verify(itemRepository, never()).save(any());
    }

    @Test
    void getItemByIdSuccess() {
        Integer id = 1;
        Item item = new Item("Item 1", BigDecimal.TEN);
        item.setId(id);
        ItemDTO itemDto = new ItemDTO();
        itemDto.setId(id);

        when(itemRepository.findById(id)).thenReturn(Optional.of(item));
        when(itemMapper.toDTO(item)).thenReturn(itemDto);

        ItemDTO result = itemService.getItemById(id);

        assertEquals(id, result.getId());
    }

    @Test
    void getItemById_NotFound_ShouldThrowException() {
        Integer id = 99;
        when(itemRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ItemException.class, () -> itemService.getItemById(id));
    }

    @Test
    void updateItemSuccess() {
        Integer id = 1;
        UpdateItemDTO updateDto = new UpdateItemDTO();
        updateDto.setPrice(BigDecimal.valueOf(200));

        Item existingItem = new Item("Old Name", BigDecimal.valueOf(100));
        existingItem.setId(id);

        Item savedItem = new Item("Old Name", BigDecimal.valueOf(200));

        ItemDTO resultDto = new ItemDTO();
        resultDto.setPrice(BigDecimal.valueOf(200));

        when(itemRepository.findById(id)).thenReturn(Optional.of(existingItem));
        when(itemRepository.save(existingItem)).thenReturn(savedItem);
        when(itemMapper.toDTO(savedItem)).thenReturn(resultDto);

        ItemDTO result = itemService.updateItem(id, updateDto);

        verify(itemMapper).updateItemFromDTO(updateDto, existingItem);
        verify(itemRepository).save(existingItem);
        assertEquals(BigDecimal.valueOf(200), result.getPrice());
    }

    @Test
    void updateItemNotFound() {
        when(itemRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ItemException.class,
                () -> itemService.updateItem(1, new UpdateItemDTO()));
    }

    @Test
    void getAllItemsSuccess() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        List<Item> items = List.of(new Item("A", BigDecimal.ONE), new Item("B", BigDecimal.TEN));
        Page<Item> itemPage = new PageImpl<>(items);

        when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemPage);
        when(itemMapper.toDTO(any(Item.class))).thenReturn(new ItemDTO());

        Page<ItemDTO> result = itemService.getAllItems(0, 10);

        assertEquals(2, result.getTotalElements());
        verify(itemRepository).findAll(pageRequest);
    }
}