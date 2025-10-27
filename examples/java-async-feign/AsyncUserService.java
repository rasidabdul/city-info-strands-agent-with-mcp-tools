package com.example.async;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Service class demonstrating async Feign client invocation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncUserService {

    private final UserApiClient userApiClient;

    // Thread pool for async operations
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    /**
     * Method 1: Using CompletableFuture.supplyAsync with custom executor
     * This approach gives you more control over the thread pool
     */
    public List<UserResponse> fetchUsersAsync(List<Long> userIds) {
        log.info("Starting async fetch for {} users", userIds.size());

        // Create list of CompletableFuture for each API call
        List<CompletableFuture<UserResponse>> futures = new ArrayList<>();

        // Iterate through user IDs and make async calls
        for (Long userId : userIds) {
            CompletableFuture<UserResponse> future = CompletableFuture.supplyAsync(() -> {
                log.info("Fetching user with ID: {}", userId);
                try {
                    return userApiClient.getUser(userId);
                } catch (Exception e) {
                    log.error("Error fetching user {}: {}", userId, e.getMessage());
                    return null; // or throw exception
                }
            }, executorService);

            futures.add(future);
        }

        // Wait for all futures to complete and collect results
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );

        // Block and wait for all to complete, then collect results
        allFutures.join();

        // Collect all results, filtering out nulls
        List<UserResponse> results = futures.stream()
            .map(CompletableFuture::join)
            .filter(response -> response != null)
            .collect(Collectors.toList());

        log.info("Completed fetching {} users out of {}", results.size(), userIds.size());
        return results;
    }

    /**
     * Method 2: Using CompletableFuture with exception handling
     * This approach handles exceptions gracefully and returns partial results
     */
    public List<UserResponse> fetchUsersAsyncWithExceptionHandling(List<Long> userIds) {
        log.info("Starting async fetch with exception handling for {} users", userIds.size());

        List<CompletableFuture<UserResponse>> futures = userIds.stream()
            .map(userId -> CompletableFuture.supplyAsync(() -> {
                log.info("Fetching user with ID: {}", userId);
                return userApiClient.getUser(userId);
            }, executorService)
            .exceptionally(ex -> {
                log.error("Failed to fetch user {}: {}", userId, ex.getMessage());
                // Return a default/error response or null
                UserResponse errorResponse = new UserResponse();
                errorResponse.setId(userId);
                errorResponse.setStatus("ERROR");
                return errorResponse;
            }))
            .collect(Collectors.toList());

        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Collect results
        return futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
    }

    /**
     * Method 3: Using parallel streams (simpler approach)
     * Note: This uses the common ForkJoinPool, less control over threading
     */
    public List<UserResponse> fetchUsersParallelStream(List<Long> userIds) {
        log.info("Starting parallel stream fetch for {} users", userIds.size());

        return userIds.parallelStream()
            .map(userId -> {
                log.info("Fetching user with ID: {}", userId);
                try {
                    return userApiClient.getUser(userId);
                } catch (Exception e) {
                    log.error("Error fetching user {}: {}", userId, e.getMessage());
                    return null;
                }
            })
            .filter(response -> response != null)
            .collect(Collectors.toList());
    }

    /**
     * Method 4: Advanced - Fetch with details, making two async calls per user
     * Demonstrates nested async operations
     */
    public List<UserDetails> fetchUsersWithDetailsAsync(List<Long> userIds) {
        log.info("Starting async fetch with details for {} users", userIds.size());

        List<CompletableFuture<UserDetails>> futures = userIds.stream()
            .map(userId -> CompletableFuture.supplyAsync(() -> {
                log.info("Fetching details for user with ID: {}", userId);
                return userApiClient.getUserDetails(userId);
            }, executorService)
            .exceptionally(ex -> {
                log.error("Failed to fetch user details {}: {}", userId, ex.getMessage());
                return null;
            }))
            .collect(Collectors.toList());

        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Collect results, filtering nulls
        return futures.stream()
            .map(CompletableFuture::join)
            .filter(details -> details != null)
            .collect(Collectors.toList());
    }

    /**
     * Method 5: Batch processing with configurable batch size
     * Useful for controlling load on the target API
     */
    public List<UserResponse> fetchUsersInBatches(List<Long> userIds, int batchSize) {
        log.info("Starting batch fetch for {} users with batch size {}", userIds.size(), batchSize);

        List<UserResponse> allResults = new ArrayList<>();

        // Process in batches
        for (int i = 0; i < userIds.size(); i += batchSize) {
            int end = Math.min(i + batchSize, userIds.size());
            List<Long> batch = userIds.subList(i, end);

            log.info("Processing batch {}-{}", i, end);
            List<UserResponse> batchResults = fetchUsersAsync(batch);
            allResults.addAll(batchResults);
        }

        return allResults;
    }

    /**
     * Cleanup method to shutdown executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }
}
