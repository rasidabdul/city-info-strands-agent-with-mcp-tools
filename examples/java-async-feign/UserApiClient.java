package com.example.async;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client interface for calling User API
 */
@FeignClient(name = "user-api", url = "${user.api.url}")
public interface UserApiClient {

    @GetMapping("/users/{id}")
    UserResponse getUser(@PathVariable("id") Long id);

    @GetMapping("/users/{id}/details")
    UserDetails getUserDetails(@PathVariable("id") Long id);
}
