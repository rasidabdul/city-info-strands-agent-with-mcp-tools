package com.example.async;

import lombok.Data;

/**
 * Detailed user information model
 */
@Data
public class UserDetails {
    private Long id;
    private String name;
    private String email;
    private String address;
    private String phone;
    private String company;
}
