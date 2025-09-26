package com.epam.store_chat.controllers;

import com.epam.store_chat.model.Sale;
import com.epam.store_chat.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SalesController {

    @Autowired
    SaleService saleService;

    @PostMapping("/order-sale")
    public ResponseEntity<Sale> saleOrder(@RequestBody Sale sale) throws Exception {
        return ResponseEntity.of(saleService.orderSale(sale));
    }
}
