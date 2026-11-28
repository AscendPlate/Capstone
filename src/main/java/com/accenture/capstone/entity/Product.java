package com.accenture.capstone.entity;

import jakarta.persistence.*;

@Entity 
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    
}
