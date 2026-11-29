package com.accenture.capstone.dto;

import com.accenture.capstone.entity.Customer;
import java.time.LocalDate;

public record CustomerRes(
        Long customerId,
        String customerName,
        String email,
        LocalDate dateOfBirth,
        String phoneNumber
) {
    public static CustomerRes from(Customer c) {
        return new CustomerRes(
                c.getCustomerId(),
                c.getCustomerName(),
                c.getEmail(),
                c.getDateOfBirth(),
                c.getPhoneNumber()
        );
    }
}
