package com.epam.store_chat.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {

    String name;
    String productDesc;
    double price;
    String department;
    String brand;
    Long stockQuantity;
}
