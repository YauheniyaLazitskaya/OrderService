package com.repositories;

import com.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer>, JpaSpecificationExecutor<Order> {
    @Modifying
    @Query("UPDATE Order o SET o.deleted = CURRENT_TIMESTAMP WHERE o.id = :id")
    void softDeleteById(@Param("id") Integer id);
    List<Order> findAllByUserId(Integer userId);
}
