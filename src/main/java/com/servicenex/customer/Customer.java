package com.servicenex.customer;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank
    private String firstName;
    @Column(nullable = false)
    @NotBlank
    private String lastName;
    @Column(nullable = false, unique = true)
    @NotBlank
    private String phone;
    @Email
    @Column(unique = true)
    private String email;
    private String address;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @PrePersist

    private void onCreate(){
        this.createdAt = LocalDateTime.now();

    }
    @Builder
    public Customer(String firstName, String lastName, String phone, String email, String address) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }


    public void update(String firstName, String lastName, String phone, String email, String address){
        if(firstName!=null){
            this.firstName = firstName;
        }
        if(lastName!=null){
            this.lastName = lastName;
        }
        if(phone!=null){
            this.phone = phone;
        } if(email!=null){
            this.email = email;
        }
        if(address!=null){
            this.address = address;
        }

    }
}