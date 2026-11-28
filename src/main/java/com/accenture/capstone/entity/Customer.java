package com.accenture.capstone.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customer")
@Getter
@Setter
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int customerId;

    private String email;
    private String pwdhash;
    private String fullName;
    private LocalDate date_of_birth;
    private String phone;
    private String status;
    // private LocalDate date_of_birth_limit;
    private LocalDate created_at;
    private LocalDate updated_at;
}
