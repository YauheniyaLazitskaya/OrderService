package com.entities;

import com.entities.audit.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Entity
@Table(name = "items")
public class Item extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name",  nullable = false, unique = true, length = 60)
    private String name;

    @PositiveOrZero(message = "Цена не может быть отрицательной.")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public Item(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }
}
