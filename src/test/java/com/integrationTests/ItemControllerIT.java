package com.integrationTests;

import com.dto.ItemDto.CreateItemDTO;
import com.dto.ItemDto.UpdateItemDTO;
import com.entities.Item;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.repositories.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class ItemControllerIT extends BaseIT {
    private final MockMvc mockMvc;
    private final ItemRepository itemRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public ItemControllerIT(MockMvc mockMvc, ItemRepository itemRepository, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.itemRepository = itemRepository;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", roles = "admin")
    void createItemAsAdminShouldReturnCreated() throws Exception {
        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("MacBook Pro");
        createDto.setPrice(BigDecimal.valueOf(2500.00));

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("MacBook Pro"))
                .andExpect(jsonPath("$.price").value(2500.00))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "user")
    void createItemAsUserShouldReturnForbidden() throws Exception {
        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("Forbidden Item");
        createDto.setPrice(BigDecimal.TEN);

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "admin")
    void createItemInvalidInputShouldReturnBadRequest() throws Exception {
        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("");
        createDto.setPrice(BigDecimal.valueOf(-100));

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "admin")
    void createItemDuplicateNameShouldReturnError() throws Exception {
        itemRepository.save(new Item("Duplicate", BigDecimal.TEN));

        CreateItemDTO createDto = new CreateItemDTO();
        createDto.setName("Duplicate");
        createDto.setPrice(BigDecimal.valueOf(20));

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                        .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    void getItemByIdShouldReturnItem() throws Exception {
        Item saved = itemRepository.save(new Item("Watch", BigDecimal.valueOf(150)));

        mockMvc.perform(get("/api/items/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.name").value("Watch"));
    }

    @Test
    @WithMockUser
    void getItemByIdNotFoundShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/items/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void getAllItems_ShouldReturnPage() throws Exception {
        itemRepository.save(new Item("Item A", BigDecimal.TEN));
        itemRepository.save(new Item("Item B", BigDecimal.ONE));

        mockMvc.perform(get("/api/items")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    @WithMockUser(roles = "admin")
    void updateItem_AsAdmin_ShouldSuccess() throws Exception {
        Item saved = itemRepository.save(new Item("Old Phone", BigDecimal.valueOf(500)));

        UpdateItemDTO updateDto = new UpdateItemDTO();
        updateDto.setName("New Phone");
        updateDto.setPrice(BigDecimal.valueOf(600));

        mockMvc.perform(put("/api/items/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Phone"))
                .andExpect(jsonPath("$.price").value(600));

        Item updatedInDb = itemRepository.findById(saved.getId()).orElseThrow();
        assert(updatedInDb.getName().equals("New Phone"));
    }
}