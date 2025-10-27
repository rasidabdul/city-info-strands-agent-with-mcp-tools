package com.example.async;

import lombok.Data;

/**
 * Response model for User API
 */
@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String status;
}
