package com.specifications;

import com.entities.Order;
import com.enums.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class OrderSpecification {
    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Order> createdAtRange(LocalDateTime min, LocalDateTime max) {
        return (root, query, criteriaBuilder) -> {
            if (min == null || max == null) return null;
            return criteriaBuilder.between(root.get("createdAt"), min, max.with(LocalTime.MAX));
        };
    }
}
