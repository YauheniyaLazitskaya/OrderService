package com.entities;

import com.entities.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "order")
@Entity
@Table(name = "order_items")
public class OrderItem extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "quantity",  nullable = false)
    private Integer quantity;

    public OrderItem(Item item, Integer quantity, Order order) {
        this.item = item;
        this.quantity = quantity;
        this.order = order;
    }

    public OrderItem(Item item, Integer quantity) {
        this.item = item;
        this.quantity = quantity;
    }
}
