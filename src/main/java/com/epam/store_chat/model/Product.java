package com.epam.store_chat.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Product {

    Product(String name, String productDesc, double price, String department, String brand, Long stockQuantity) {
        this.name = name;
        this.productDesc = productDesc;
        this.price = price;
        this.department = department;
        this.brand = brand;
        this.stockQuantity = stockQuantity;
    }


    Product(Long productId, String brand, String department, String name, double price, String productDesc, long stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.productDesc = productDesc;
        this.price = price;
        this.department = department;
        this.brand = brand;
        this.stockQuantity = stockQuantity;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "prod_id")
    private Long productId;

    private String name;

    @Column(name = "prod_desc")
    private String productDesc;

    private double price;
    private String department;
    private String brand;
    private Integer store;

    @Column(name = "stock_quantity")
    private long stockQuantity;


}
