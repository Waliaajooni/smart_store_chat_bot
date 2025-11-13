package com.epam.store_chat.repository;

import com.epam.store_chat.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Long> {

    @Query(value = "SELECT s.sale_id, s.sale_date, s.total_price " +
            "FROM customer c " +
            "JOIN sale s ON c.customer_id = s.customer_id " +
            "WHERE c.customer_id = :customerId",
            nativeQuery = true)
    List<Object[]> findSalesByCustomerId(@Param("customerId") Long customerId);
}
