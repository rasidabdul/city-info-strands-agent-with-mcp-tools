# Async Feign Client Example

This example demonstrates how to invoke a Feign client asynchronously while iterating through a loop and collecting all results from the asynchronous API calls.

## Overview

The code provides **5 different approaches** for making asynchronous Feign client calls:

1. **CompletableFuture with Custom Executor** - Full control over threading
2. **CompletableFuture with Exception Handling** - Graceful error handling
3. **Parallel Streams** - Simpler approach using Java streams
4. **Nested Async Operations** - Making multiple async calls per iteration
5. **Batch Processing** - Controlled load with configurable batch sizes

## Project Structure

```
java-async-feign/
├── AsyncFeignExample.java       # Main application with usage examples
├── AsyncUserService.java        # Service with 5 async patterns
├── UserApiClient.java           # Feign client interface
├── UserResponse.java            # Response model
├── UserDetails.java             # Detailed response model
├── application.yml              # Configuration
├── pom.xml                      # Maven dependencies
└── README.md                    # This file
```

## Key Components

### 1. Feign Client Interface (`UserApiClient.java`)

```java
@FeignClient(name = "user-api", url = "${user.api.url}")
public interface UserApiClient {
    @GetMapping("/users/{id}")
    UserResponse getUser(@PathVariable("id") Long id);
}
```

### 2. Async Service (`AsyncUserService.java`)

Contains 5 methods demonstrating different async patterns:

#### Method 1: Basic CompletableFuture Approach

```java
public List<UserResponse> fetchUsersAsync(List<Long> userIds) {
    List<CompletableFuture<UserResponse>> futures = new ArrayList<>();

    for (Long userId : userIds) {
        CompletableFuture<UserResponse> future = CompletableFuture.supplyAsync(() -> {
            return userApiClient.getUser(userId);
        }, executorService);
        futures.add(future);
    }

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    return futures.stream()
        .map(CompletableFuture::join)
        .collect(Collectors.toList());
}
```

**Advantages:**
- Full control over thread pool
- All calls execute in parallel
- Waits for all calls to complete before returning

#### Method 2: With Exception Handling

```java
public List<UserResponse> fetchUsersAsyncWithExceptionHandling(List<Long> userIds) {
    List<CompletableFuture<UserResponse>> futures = userIds.stream()
        .map(userId -> CompletableFuture.supplyAsync(() -> {
            return userApiClient.getUser(userId);
        }, executorService)
        .exceptionally(ex -> {
            // Handle exception gracefully
            UserResponse errorResponse = new UserResponse();
            errorResponse.setId(userId);
            errorResponse.setStatus("ERROR");
            return errorResponse;
        }))
        .collect(Collectors.toList());

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
}
```

**Advantages:**
- Graceful error handling
- Returns partial results even if some calls fail
- Doesn't throw exception on single failure

#### Method 3: Parallel Stream

```java
public List<UserResponse> fetchUsersParallelStream(List<Long> userIds) {
    return userIds.parallelStream()
        .map(userId -> {
            try {
                return userApiClient.getUser(userId);
            } catch (Exception e) {
                return null;
            }
        })
        .filter(response -> response != null)
        .collect(Collectors.toList());
}
```

**Advantages:**
- Simplest approach
- Less boilerplate code
- Good for quick prototypes

**Disadvantages:**
- Uses common ForkJoinPool (less control)
- Less control over thread pool size

#### Method 4: Nested Async Operations

```java
public List<UserDetails> fetchUsersWithDetailsAsync(List<Long> userIds) {
    List<CompletableFuture<UserDetails>> futures = userIds.stream()
        .map(userId -> CompletableFuture.supplyAsync(() -> {
            return userApiClient.getUserDetails(userId);
        }, executorService))
        .collect(Collectors.toList());

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
}
```

**Use Case:** When you need to make multiple API calls per item.

#### Method 5: Batch Processing

```java
public List<UserResponse> fetchUsersInBatches(List<Long> userIds, int batchSize) {
    List<UserResponse> allResults = new ArrayList<>();

    for (int i = 0; i < userIds.size(); i += batchSize) {
        int end = Math.min(i + batchSize, userIds.size());
        List<Long> batch = userIds.subList(i, end);
        List<UserResponse> batchResults = fetchUsersAsync(batch);
        allResults.addAll(batchResults);
    }

    return allResults;
}
```

**Advantages:**
- Controls load on target API
- Prevents overwhelming the server
- Good for large datasets

## How It Works

### The Async Flow

1. **Loop Iteration**: Iterate through a list of IDs (e.g., user IDs)
2. **Async Invocation**: For each ID, create a CompletableFuture that calls the Feign client
3. **Parallel Execution**: All API calls execute in parallel using the thread pool
4. **Wait for Completion**: Use `CompletableFuture.allOf()` to wait for all calls to finish
5. **Collect Results**: Map all futures to their results and collect into a list

### Visual Flow

```
User IDs: [1, 2, 3, 4, 5]
    |
    v
Loop & Create CompletableFutures
    |
    +---> Future1: API Call(1) ---+
    +---> Future2: API Call(2) ---+
    +---> Future3: API Call(3) ---+--> ExecutorService (Parallel)
    +---> Future4: API Call(4) ---+
    +---> Future5: API Call(5) ---+
                |
                v
    CompletableFuture.allOf() - Wait for all
                |
                v
        Collect all results
                |
                v
    [Result1, Result2, Result3, Result4, Result5]
```

## Dependencies

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Spring Cloud OpenFeign -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-openfeign</artifactId>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
</dependencies>
```

## Configuration

Update `application.yml` with your API endpoint:

```yaml
user:
  api:
    url: https://your-api-endpoint.com

feign:
  client:
    config:
      default:
        connectTimeout: 5000
        readTimeout: 5000
```

## Running the Example

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### Expected Output

```
=== Example 1: Basic Async Fetch ===
Fetching user with ID: 1
Fetching user with ID: 2
...
Fetched 10 users in 523 ms

=== Example 2: Async Fetch with Exception Handling ===
Fetched 10 users with error handling in 498 ms

=== Example 3: Parallel Stream Approach ===
Fetched 10 users using parallel stream in 445 ms
```

## Performance Benefits

### Sequential vs Async Comparison

**Sequential (Synchronous):**
```
Time = API_Call_Time × Number_of_Calls
If each call takes 500ms and you have 10 calls:
Total Time = 500ms × 10 = 5000ms (5 seconds)
```

**Parallel (Asynchronous):**
```
Time ≈ API_Call_Time (all calls execute in parallel)
If each call takes 500ms and you have 10 calls:
Total Time ≈ 500ms (0.5 seconds)
```

**Speedup:** Up to 10x faster for 10 parallel calls!

## Best Practices

1. **Thread Pool Sizing**
   - Size based on expected concurrent calls
   - Too small = bottleneck
   - Too large = resource exhaustion
   ```java
   Executors.newFixedThreadPool(10) // Adjust based on needs
   ```

2. **Error Handling**
   - Always handle exceptions in async calls
   - Use `.exceptionally()` or try-catch
   - Return partial results when appropriate

3. **Timeout Configuration**
   - Set appropriate connect and read timeouts in Feign
   - Prevents hanging threads
   ```yaml
   feign:
     client:
       config:
         default:
           connectTimeout: 5000
           readTimeout: 5000
   ```

4. **Resource Cleanup**
   - Shutdown ExecutorService when done
   ```java
   executorService.shutdown()
   ```

5. **Batch Processing**
   - Use for large datasets to control load
   - Prevents overwhelming target API

## Common Pitfalls to Avoid

1. **Not waiting for completion**
   ```java
   // WRONG - Returns before futures complete
   List<CompletableFuture<UserResponse>> futures = ...;
   return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());

   // RIGHT - Wait for all to complete first
   CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
   return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
   ```

2. **Ignoring exceptions**
   - Always handle exceptions in async operations
   - Use `.exceptionally()` or proper try-catch

3. **Using blocking calls in async context**
   - Don't use `.get()` inside the async lambda
   - Keep the async chain non-blocking

4. **Not cleaning up resources**
   - Always shutdown ExecutorService
   - Consider using try-with-resources

## When to Use Each Approach

| Approach | Use When |
|----------|----------|
| Method 1 (CompletableFuture) | Need full control over threading |
| Method 2 (With Exception Handling) | Some failures are acceptable |
| Method 3 (Parallel Stream) | Quick prototype or simple use case |
| Method 4 (Nested Async) | Multiple API calls per item |
| Method 5 (Batch Processing) | Large datasets or rate-limiting needed |

## Additional Resources

- [Spring Cloud OpenFeign Docs](https://spring.io/projects/spring-cloud-openfeign)
- [CompletableFuture Guide](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/CompletableFuture.html)
- [Async Programming in Spring](https://spring.io/guides/gs/async-method/)

## License

MIT License - Feel free to use and modify as needed.
