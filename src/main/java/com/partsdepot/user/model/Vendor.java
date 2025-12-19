package com.partsdepot.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class Vendor extends User {

    @Column(nullable = false)
    private String businessName;
    private String name;
    private String address;
    private LocalDateTime lastLoginAt;
}