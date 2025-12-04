package com.integrationTests;

import com.dto.ItemDto.ItemDTO;
import com.dto.OrderItemDto.CreateOrderItemDTO;
import com.entities.Item;
import com.entities.Order;
import com.entities.User;
import com.enums.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.repositories.ItemRepository;
import com.repositories.OrderRepository;
import com.repositories.UserRepository;
import com.services.SecurityCheckService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@AutoConfigureWireMock(port = 8080)
@AutoConfigureMockMvc
public class OrderControllerIT extends BaseIT {

    private final MockMvc mockMvc;
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    @MockitoBean
    private SecurityCheckService securityCheckService;

    @Autowired
    public OrderControllerIT(MockMvc mockMvc,
                             OrderRepository orderRepository,
                             ItemRepository itemRepository,
                             ObjectMapper objectMapper,
                             UserRepository userRepository) {
        this.mockMvc = mockMvc;
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
    }

    private Integer userId;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        itemRepository.deleteAll();
        userRepository.deleteAll();

        WireMock.reset();

        when(securityCheckService.isUserOwner(anyInt(), any())).thenReturn(true);
        when(securityCheckService.isAdmin(any())).thenReturn(true);

        Item item = new Item();
        item.setName("iPhone 15");
        item.setPrice(BigDecimal.valueOf(1000));
        itemRepository.save(item);

        User user = new User();
        user.setName("TestUser");
        user.setSurname("TestSurname");
        user.setEmail("test@email.com");
        user.setActive(true);
        user.setBirthDate(LocalDate.of(2000, 1, 1));
        User savedUser = userRepository.save(user);

        this.userId = savedUser.getId();
    }

    @Test
    @WithMockUser(username = "any-user", roles = "user")
    void createOrderShouldReturnOrderWithUserInfo() throws Exception {
        stubFor(get(urlEqualTo("/api/users/" + this.userId))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "id": %d,
                                    "name": "Integration",
                                    "surname": "Test",
                                    "email": "test@it.com",
                                    "active": true
                                }
                                """.formatted(this.userId))
                        .withStatus(200)));

        CreateOrderItemDTO orderItemDTO = new CreateOrderItemDTO();
        ItemDTO iDto = new ItemDTO();
        iDto.setName("iPhone 15");
        orderItemDTO.setItemDTO(iDto);
        orderItemDTO.setQuantity(2);

        mockMvc.perform(post("/api/users/{userId}/orders", this.userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(orderItemDTO))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(2000.0))
                // Проверяем, что данные взялись из WireMock
                .andExpect(jsonPath("$.user.name").value("Integration"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "admin")
    void getOrderByIdWhenUserServiceDownShouldReturnFallback() throws Exception {
        Order order = new Order();
        order.setUserId(this.userId);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalPrice(BigDecimal.TEN);
        Order savedOrder = orderRepository.save(order);

        stubFor(get(urlEqualTo("/api/users/" + this.userId))
                .willReturn(aResponse().withStatus(500)));

        mockMvc.perform(get("/api/users/{userId}/orders/{orderId}", this.userId, savedOrder.getId()))
                .andExpect(status().isOk()) // Ожидаем 200, т.к. Fallback обработал ошибку
                .andExpect(jsonPath("$.id").value(savedOrder.getId()))
                // 4. Проверяем, что вернулся Fallback (Service Unavailable)
                .andExpect(jsonPath("$.user.name").value("Service Unavailable"))
                .andExpect(jsonPath("$.user.email").value("unknown"));
    }
}