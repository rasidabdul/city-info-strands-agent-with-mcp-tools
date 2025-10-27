package com.example.async;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.Arrays;
import java.util.List;

/**
 * Example application demonstrating async Feign client usage
 */
@SpringBootApplication
@EnableFeignClients
@RequiredArgsConstructor
@Slf4j
public class AsyncFeignExample {

    private final AsyncUserService asyncUserService;

    public static void main(String[] args) {
        SpringApplication.run(AsyncFeignExample.class, args);
    }

    @Bean
    public CommandLineRunner demo() {
        return args -> {
            // Example user IDs to fetch
            List<Long> userIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

            log.info("=== Example 1: Basic Async Fetch ===");
            long startTime = System.currentTimeMillis();
            List<UserResponse> users = asyncUserService.fetchUsersAsync(userIds);
            long duration = System.currentTimeMillis() - startTime;
            log.info("Fetched {} users in {} ms", users.size(), duration);
            users.forEach(user -> log.info("User: {} - {}", user.getId(), user.getName()));

            log.info("\n=== Example 2: Async Fetch with Exception Handling ===");
            startTime = System.currentTimeMillis();
            List<UserResponse> usersWithErrorHandling =
                asyncUserService.fetchUsersAsyncWithExceptionHandling(userIds);
            duration = System.currentTimeMillis() - startTime;
            log.info("Fetched {} users with error handling in {} ms",
                usersWithErrorHandling.size(), duration);

            log.info("\n=== Example 3: Parallel Stream Approach ===");
            startTime = System.currentTimeMillis();
            List<UserResponse> usersParallel = asyncUserService.fetchUsersParallelStream(userIds);
            duration = System.currentTimeMillis() - startTime;
            log.info("Fetched {} users using parallel stream in {} ms",
                usersParallel.size(), duration);

            log.info("\n=== Example 4: Fetch with Detailed Information ===");
            startTime = System.currentTimeMillis();
            List<UserDetails> userDetails = asyncUserService.fetchUsersWithDetailsAsync(userIds);
            duration = System.currentTimeMillis() - startTime;
            log.info("Fetched {} user details in {} ms", userDetails.size(), duration);
            userDetails.forEach(detail ->
                log.info("User Details: {} - {} ({})", detail.getId(), detail.getName(), detail.getCompany()));

            log.info("\n=== Example 5: Batch Processing ===");
            List<Long> largeUserIdList = Arrays.asList(
                1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L,
                11L, 12L, 13L, 14L, 15L, 16L, 17L, 18L, 19L, 20L
            );
            startTime = System.currentTimeMillis();
            List<UserResponse> batchResults = asyncUserService.fetchUsersInBatches(largeUserIdList, 5);
            duration = System.currentTimeMillis() - startTime;
            log.info("Fetched {} users in batches in {} ms", batchResults.size(), duration);

            // Cleanup
            asyncUserService.shutdown();
        };
    }
}
