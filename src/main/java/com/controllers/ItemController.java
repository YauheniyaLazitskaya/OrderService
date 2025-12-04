package com.controllers;

import com.dto.ItemDto.CreateItemDTO;
import com.dto.ItemDto.ItemDTO;
import com.dto.ItemDto.UpdateItemDTO;
import com.services.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService itemService;

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ItemDTO> createItem(@Valid @RequestBody CreateItemDTO createItemDTO) {
        ItemDTO itemDTO = itemService.createItem(createItemDTO);
        return new ResponseEntity<>(itemDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDTO> getItemById(@PathVariable Integer id) {
        ItemDTO itemDTO = itemService.getItemById(id);
        return ResponseEntity.ok(itemDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ItemDTO> updateItem(@PathVariable Integer id,
                                              @Valid @RequestBody UpdateItemDTO updateItemDTO) {
        ItemDTO itemDTO = itemService.updateItem(id, updateItemDTO);
        return ResponseEntity.ok(itemDTO);
    }

    @GetMapping
    public ResponseEntity<Page<ItemDTO>> getAllItems(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        Page<ItemDTO> itemsPage = itemService.getAllItems(page, size);
        return ResponseEntity.ok(itemsPage);
    }
}