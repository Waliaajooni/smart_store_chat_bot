package com.epam.store_chat.repository;

import com.epam.store_chat.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {
    @PersistenceContext
    EntityManager entityManager;

    public List<Product> generateResultsForQuery(String subQuery) {
        Query query = entityManager.createNativeQuery(subQuery, Product.class);
        return query.getResultList();
    }
}
