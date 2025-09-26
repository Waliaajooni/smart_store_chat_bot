package com.epam.store_chat.service;

import com.epam.store_chat.model.OrderItems;
import com.epam.store_chat.model.Product;
import com.epam.store_chat.repository.ProductRepo;
import org.hibernate.query.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    ProductRepo productRepo;

    public void saveProducts(List<Product> products) {
        try {
            for (Product product : products) {
                productRepo.save(product);
            }
        }
        catch (Exception e) {
            System.out.println("Error while saving products");
        }
    }

    public Boolean validateStockForOrder(List<OrderItems> orderItemsList) {
        return orderItemsList.stream()
                .allMatch(orderItem -> checkStockForProduct(
                        orderItem.getProduct().getProductId(),
                        orderItem.getQuantity()
                ));
    }

    private Boolean checkStockForProduct(Long productId, Long demandStock) {
        return productRepo.findStockQuantityForProduct(productId) >= demandStock;
    }

    public void UpdateStockForEachItemInOrder(List<OrderItems> orders) {
        orders.forEach(this::updateStock);
    }

    private void updateStock(OrderItems orderItem) {
        Long productId = orderItem.getProduct().getProductId();
        Long presentStock = productRepo.findStockQuantityForProduct(productId);
        Long updatedStock = presentStock - orderItem.getQuantity();
        productRepo.updateStockForProduct(productId, updatedStock);
    }


    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    public Product getProductById(Long id) {
        Product product = null;
        try {
            product = productRepo.findById(id).get();
        }
        catch (Exception e) {
            System.out.println("Invalid ID passed!!");
        }

        return product;
    }
}
