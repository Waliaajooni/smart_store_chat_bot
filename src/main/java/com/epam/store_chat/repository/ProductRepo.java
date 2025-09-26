package com.epam.store_chat.repository;

import com.epam.store_chat.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {

    @Query("select p.stockQuantity from Product p where p.productId = :productId")
    Long findStockQuantityForProduct(@Param("productId") Long productId);

    @Modifying
    @Transactional
    @Query("update Product p set p.stockQuantity = :updatedStock where p.productId = :productId")
    void updateStockForProduct(@Param("productId") Long productId, @Param("updatedStock") Long updatedStock);

    @Query(value = "SELECT * FROM product p WHERE p.prod_id IN (" +
            "    SELECT prod_id FROM (" +
            "        :subQuery" +
            "    ) AS top_products" +
            ")", nativeQuery = true)
    List<Product> generateResultsForQuery(@Param("subQuery") String subQuery);


    @Query(value = "SELECT * FROM product p WHERE p.prod_id IN (" +
            "    SELECT prod_id FROM (" +
            "        SELECT prod_id FROM product ORDER BY price DESC LIMIT 3" +
            "    ) AS top_products" +
            ")", nativeQuery = true)
    List<Product> generateResultsForQuery1();
}
