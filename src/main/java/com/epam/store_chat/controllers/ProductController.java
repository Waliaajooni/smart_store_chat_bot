package com.epam.store_chat.controllers;

import com.epam.store_chat.model.Product;
import com.epam.store_chat.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    @Autowired
    ProductService productService;

    @PostMapping("/save")
    public void saveProducts(@RequestBody List<Product> products) {
        productService.saveProducts(products);
    }
}
