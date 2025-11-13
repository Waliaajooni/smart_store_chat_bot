package com.epam.store_chat.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Customer {

    public Customer(String customerName, String gender, List<Sale> sales) {
        this.customerName = customerName;
        this.gender = gender;
        this.sales = sales;
    }

    public Customer(String customerName, String gender) {
        this.customerName = customerName;
        this.gender = gender;
    }

    public Customer(Long customerId, String customerName, String gender) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.gender = gender;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long customerId;
    private String customerName;
    private String gender;
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Sale> sales;
}
