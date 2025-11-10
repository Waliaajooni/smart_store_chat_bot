package com.epam.store_chat.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Sale {

    public Sale(LocalDate saleDate, Double totalAmount, Customer customer, List<OrderItems> orders) {
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.customer = customer;
        this.orders = orders;
    }

    public Sale(Long saleId, LocalDate saleDate, Double totalAmount) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
    }

    public Sale(Double totalAmount, Customer customer, List<OrderItems> orders) {
        this.totalAmount = totalAmount;
        this.customer = customer;
        this.orders = orders;
    }


    @Id
    @Column(name = "sale_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long saleId;

    private LocalDate saleDate;

    @Column(name = "total_price")
    private Double totalAmount;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(cascade = CascadeType.PERSIST)
    private List<OrderItems> orders;
}
