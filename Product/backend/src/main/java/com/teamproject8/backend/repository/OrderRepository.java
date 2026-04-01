package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


/**
 * JPA repository for Order.
 */
@Repository
public interface OrderRepository
    extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

  /**
   * Per-waiter aggregate: menu subtotals (pence) and count of distinct orders with lines.
   *
   * @param status Order status to select.
   * @return List of rows.
   */
  @Query("""
      SELECT o.waiter.id, SUM(omi.quantity * COALESCE(mi.price, 0)), COUNT(DISTINCT o.id)
      FROM Order o
      JOIN o.orderMenuItems omi
      JOIN omi.menuItem mi
      WHERE o.waiter IS NOT NULL AND o.status = :status
      GROUP BY o.waiter.id
      """)
  List<Object[]> summarizeSalesByWaiterForStatus(@Param("status") OrderStatus status);
}
