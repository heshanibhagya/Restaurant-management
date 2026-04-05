package com.sliit.restaurantmanagement.repository;

import com.sliit.restaurantmanagement.entity.Order;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Count of all orders grouped by orderType */
    @Query("SELECT o.orderType, COUNT(o) FROM Order o GROUP BY o.orderType")
    List<Object[]> countByOrderType();

    /** Count of orders per day (day-of-week 1=Mon…7=Sun) for the past 7 days */
    @Query("SELECT FUNCTION('DAYOFWEEK', o.createdAt), COUNT(o) " +
           "FROM Order o " +
           "WHERE o.createdAt >= :since " +
           "GROUP BY FUNCTION('DAYOFWEEK', o.createdAt)")
    List<Object[]> countByDayOfWeekSince(@Param("since") LocalDateTime since);

    /** Fetch all orders by their payment status (e.g., PAID, PENDING) */
    List<Order> findByStatus(String status);
}


