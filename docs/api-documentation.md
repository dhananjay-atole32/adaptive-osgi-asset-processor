# Dynamic Media Reprocess Service API Documentation

## Overview

The `DynamicMediaReprocessService` interface provides a robust API for managing Dynamic Media asset reprocessing in AEM. This service handles the discovery, batching, and reprocessing of assets while managing system resources efficiently.

## Interface Definition

```java
@ProviderType
public interface DynamicMediaReprocessService {
    int runOnce();
    int runOnce(int overrideBatchSize);
    void reset();
}
```

## Method Details

### runOnce()

Executes one complete processing cycle.

**Purpose:**
- Discovers assets requiring reprocessing
- Creates optimal batch sizes
- Triggers reprocessing
- Updates asset status

**Returns:**
- `int`: Number of assets submitted for processing

**Process Flow:**
1. Asset Discovery
   ```java
   // Internal process
   List<Asset> assets = findAssetsForProcessing();
   ```

2. Batch Creation
   ```java
   // Internal process
   int batchSize = calculateOptimalBatchSize();
   List<Asset> batch = createBatch(assets, batchSize);
   ```

3. Processing
   ```java
   // Internal process
   submitForProcessing(batch);
   ```

**Example Usage:**
```java
@Reference
private DynamicMediaReprocessService service;

public void processAssets() {
    int processed = service.runOnce();
    log.info("Submitted {} assets for processing", processed);
}
```

### runOnce(int overrideBatchSize)

Executes processing cycle with a specified batch size.

**Parameters:**
- `overrideBatchSize`: 
  - Desired batch size for this run
  - Use -1 for automatic batch sizing
  - Must be > 0 for manual sizing

**Returns:**
- `int`: Number of assets submitted for processing

**Process Flow:**
1. Validate Batch Size
   ```java
   if (overrideBatchSize != -1 && overrideBatchSize < 1) {
       throw new IllegalArgumentException("Invalid batch size");
   }
   ```

2. Process with Override
   ```java
   int actualBatchSize = (overrideBatchSize == -1) 
       ? calculateOptimalBatchSize() 
       : overrideBatchSize;
   ```

**Example Usage:**
```java
// Use specific batch size
int processed = service.runOnce(50);

// Use automatic batch sizing
int processed = service.runOnce(-1);
```

### reset()

Resets internal service state.

**Purpose:**
- Clears internal counters
- Resets performance metrics
- Maintains asset status information

**Process:**
1. Counter Reset
   ```java
   // Internal process
   resetProcessingCounters();
   ```

2. Metric Reset
   ```java
   // Internal process
   resetPerformanceMetrics();
   ```

**Example Usage:**
```java
// After system maintenance
service.reset();

// Before bulk processing
service.reset();
processLargeAssetBatch();
```

## Usage Guidelines

### 1. Optimal Batch Sizing

```java
// Let system determine batch size
int processed = service.runOnce();

// For large asset sets
int processed = service.runOnce(100);

// For sensitive assets
int processed = service.runOnce(10);
```

### 2. Error Handling

```java
try {
    int processed = service.runOnce();
    if (processed == 0) {
        log.info("No assets require processing");
    }
} catch (Exception e) {
    log.error("Processing failed", e);
    service.reset();
}
```

### 3. Performance Monitoring

```java
// Before processing
long startTime = System.currentTimeMillis();

int processed = service.runOnce();

// After processing
long duration = System.currentTimeMillis() - startTime;
log.info("Processed {} assets in {} ms", processed, duration);
```

## Best Practices

1. **Batch Size Selection**
   - Use automatic sizing for general use
   - Use smaller batches for high-priority assets
   - Use larger batches for bulk processing

2. **Error Recovery**
   - Call `reset()` after system errors
   - Implement retry logic for failed batches
   - Monitor processing results

3. **Resource Management**
   - Schedule large batches during off-peak hours
   - Monitor system resources during processing
   - Implement circuit breakers for resource protection

4. **Monitoring**
   - Log processing statistics
   - Track success/failure rates
   - Monitor processing duration

## Integration Examples

### 1. Scheduled Processing

```java
@Component
public class DMProcessingScheduler {
    @Reference
    private DynamicMediaReprocessService service;
    
    @Scheduled(cron = "0 0 * * * ?")
    public void scheduledProcessing() {
        service.reset();
        service.runOnce();
    }
}
```

### 2. REST Endpoint

```java
@Component(service = Servlet.class)
public class DMProcessingServlet extends SlingAllMethodsServlet {
    @Reference
    private DynamicMediaReprocessService service;
    
    @Override
    protected void doPost(SlingHttpServletRequest request, 
                         SlingHttpServletResponse response) {
        int batchSize = getBatchSizeFromRequest(request);
        int processed = service.runOnce(batchSize);
        
        response.setContentType("application/json");
        response.getWriter().write(
            String.format("{\"processed\": %d}", processed)
        );
    }
}
```

### 3. Event Handler

```java
@Component
public class AssetUpdateHandler {
    @Reference
    private DynamicMediaReprocessService service;
    
    @Subscribe
    public void handleAssetUpdate(AssetEvent event) {
        if (requiresReprocessing(event)) {
            service.runOnce();
        }
    }
}
```

## Security Considerations

1. **Access Control**
   - Service requires appropriate permissions
   - Validate user permissions for manual triggers
   - Log access attempts

2. **Resource Protection**
   - Implement rate limiting
   - Monitor resource usage
   - Protect against DOS attacks

3. **Data Integrity**
   - Validate asset states
   - Maintain processing audit logs
   - Implement rollback mechanisms
