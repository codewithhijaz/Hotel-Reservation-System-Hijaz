package com.example.hotelreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    @NotBlank(message = "Customer name is required.")
    @Size(max = 100, message = "Customer name cannot exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Phone number is required.")
    @Size(max = 25, message = "Phone number cannot exceed 25 characters.")
    @Column(nullable = false, length = 25)
    private String phone;

    @NotBlank(message = "Email address is required.")
    @Email(message = "Please provide a valid email address.")
    @Size(max = 150, message = "Email address cannot exceed 150 characters.")
    @Column(nullable = false, length = 150)
    private String email;

    public Customer() {
    }

    public Customer(String name, String phone, String email) {
        this.name = name != null ? name.trim() : null;
        this.phone = phone != null ? phone.trim() : null;
        this.email = normalizeEmail(email);
    }

    @PrePersist
    @PreUpdate
    private void normalize() {
        if (this.name != null) {
            this.name = this.name.trim();
        }
        if (this.phone != null) {
            this.phone = this.phone.trim();
        }
        if (this.email != null) {
            this.email = normalizeEmail(this.email);
        }
    }

    private static String normalizeEmail(String rawEmail) {
        return rawEmail != null ? rawEmail.trim().toLowerCase() : null;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
    }
}
