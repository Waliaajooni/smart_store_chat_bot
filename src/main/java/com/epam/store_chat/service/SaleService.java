package com.epam.store_chat.service;

import com.epam.store_chat.model.Sale;
import com.epam.store_chat.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SaleService {

    @Autowired
    ProductService productService;

    @Autowired
    OrderItemsService orderItemsService;

    @Autowired
    SaleRepository saleRepository;

    public Optional<Sale> orderSale(Sale sale) throws Exception {
        //1. Check for stock
        if (!productService.validateStockForOrder(sale.getOrders())) {
            throw new Exception("Out of Stock");
        }
        //2. Processing Orders and Sale
//        sale.getOrders().forEach(order -> order.setSale(sale));
        productService.UpdateStockForEachItemInOrder(sale.getOrders());

        return Optional.of(saleRepository.save(sale));
    }
}
