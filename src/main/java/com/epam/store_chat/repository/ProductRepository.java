package com.epam.store_chat.repository;

import com.epam.store_chat.model.Product;
import com.epam.store_chat.model.Sale;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.Tuple;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {
    @PersistenceContext
    EntityManager entityManager;

    public List<Product> generateProductsResultsForQuery(String subQuery) {
        Query query = entityManager.createNativeQuery(subQuery, Product.class);
        return query.getResultList();
    }

    public List<Object[]> generateResultsForQuery(String subQuery) {
        Query query = entityManager.createNativeQuery(subQuery);
        return query.getResultList();
    }

    public List<Tuple> generateResultsForQuery1(String subQuery) {
        Query query = entityManager.createNativeQuery(subQuery, Tuple.class);
        return query.getResultList();
    }
}
