package com.entities;

import com.entities.audit.AuditableEntity;
import com.enums.OrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"user", "orderItems"})
@Entity
@Table(name = "orders")
@SQLRestriction("deleted IS NULL")
public class Order extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private OrderStatus status;

    @PositiveOrZero(message = "Общая цена не может быть отрицательной.")
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "deleted")
    private LocalDateTime deleted;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> orderItems = new ArrayList<>();

    public Order(OrderStatus status, BigDecimal totalPrice, Integer userId) {
        this.status = status;
        this.totalPrice = totalPrice;
        this.userId = userId;
    }

    public void addOrderItem(Item item, int quantity){
        OrderItem orderItem = new OrderItem(item, quantity, this);
        orderItems.add(orderItem);
    }

    public void addOrderItem(OrderItem orderItem){
        orderItem.setOrder(this);
        orderItems.add(orderItem);
    }

    public void DeleteOrder(){
        this.deleted = LocalDateTime.now();
    }
}
