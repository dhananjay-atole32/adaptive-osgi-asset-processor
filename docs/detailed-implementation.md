# Dynamic Media Asset Reprocessing - Detailed System Documentation

## Table of Contents
1. Package Structure
2. Core Components
3. Service Architecture
4. Implementation Details
5. Configuration Guide
6. Integration Points
7. Usage Guide
8. Testing & Validation
9. Troubleshooting Guide

## 1. Package Structure

```
com.shreyx.assetprocessor.core.dmreprocess/
├── api/
│   └── DynamicMediaReprocessService.java     # Service interface
├── internal/
│   ├── DynamicMediaReprocessServiceImpl.java # Service implementation
│   ├── DMReprocessScheduler.java            # Scheduling component
│   └── DMReprocessServlet.java              # REST endpoint
└── DMConstants.java                         # Constants and configurations
```

### Package Components Description

1. **api Package**
   - Contains public interfaces and types
   - Provides service contract definition
   - Version-controlled for API stability

2. **internal Package**
   - Contains implementation classes
   - Not exposed to external consumers
   - Handles implementation details

3. **Root Package**
   - Contains shared constants
   - Common utilities and helpers
   - Shared types and enums

## 2. Core Components

### 2.1 DynamicMediaReprocessService Interface

```java
@ProviderType
public interface DynamicMediaReprocessService {
    int runOnce();
    int runOnce(int overrideBatchSize);
    void reset();
}
```

**Method Details:**

1. `runOnce()`
   - Purpose: Execute one complete processing cycle
   - Process: find → batch → reprocess
   - Returns: Number of items queued for processing
   - Auto-tunes batch size based on system load

2. `runOnce(int overrideBatchSize)`
   - Purpose: Execute with specific batch size
   - Parameters:
     * overrideBatchSize: Desired batch size (-1 for auto)
   - Returns: Number of items queued
   - Bypasses auto-tuning mechanism

3. `reset()`
   - Purpose: Reset internal state
   - Clears: Processing counters and metrics
   - Retains: Per-asset status information
   - Use: System recovery and maintenance

### 2.2 Service Implementation

```java
@Component(
    service = { DynamicMediaReprocessService.class },
    immediate = true
)
@Designate(ocd = DynamicMediaReprocessServiceImpl.Config.class)
public class DynamicMediaReprocessServiceImpl implements DynamicMediaReprocessService {
    @Reference private ResourceResolverFactory rrf;
    @Reference private QueryBuilder queryBuilder;
    @Reference private AsyncCommandInvoker asyncInvoker;
    
    // Implementation methods...
}
```

**Implementation Features:**

1. **Resource Resolution**
   ```java
   ResourceResolver resolver = rrf.getServiceResourceResolver(AUTH_INFO);
   ```
   - Handles JCR session management
   - Provides resource access
   - Manages authentication

2. **Asset Discovery**
   ```java
   Query query = queryBuilder.createQuery(predicates, session);
   ```
   - Uses QueryBuilder for efficient searches
   - Implements filtering logic
   - Handles pagination

3. **Processing Logic**
   ```java
   asyncInvoker.invokeCommand(command, priority);
   ```
   - Asynchronous execution
   - Priority-based processing
   - Resource-aware scheduling

## 3. Service Architecture

### 3.1 Processing Pipeline

```
┌───────────┐    ┌───────────┐    ┌────────────┐    ┌───────────┐
│  Asset    │ → │  Batch    │ → │  Process   │ → │  Status   │
│ Discovery │    │ Creation  │    │ Execution  │    │  Update  │
└───────────┘    └───────────┘    └────────────┘    └───────────┘
```

1. **Asset Discovery Phase**
   - Query DAM repository
   - Apply filters and criteria
   - Build asset list
   ```java
   PredicateGroup predicates = new PredicateGroup();
   predicates.add(new PropertyPredicate("jcr:primaryType", "dam:Asset"));
   ```

2. **Batch Creation Phase**
   - Determine optimal batch size
   - Group assets
   - Prepare processing queue
   ```java
   int batchSize = calculateOptimalBatchSize();
   List<Asset> batch = assets.subList(0, batchSize);
   ```

3. **Process Execution Phase**
   - Submit to async processor
   - Monitor execution
   - Handle errors
   ```java
   for (Asset asset : batch) {
       Command cmd = createProcessingCommand(asset);
       asyncInvoker.invokeCommand(cmd);
   }
   ```

4. **Status Update Phase**
   - Update asset metadata
   - Record processing status
   - Trigger notifications
   ```java
   asset.addMetadata("processedDate", now());
   asset.setProperty("processingStatus", "completed");
   ```

### 3.2 System Integration

```
┌─────────────┐    ┌──────────────┐    ┌─────────────┐
│   AEM DAM   │◄──▶│  DM Process  │◄──▶│  Async      │
│   Services  │    │   Service    │    │  Processor  │
└─────────────┘    └──────────────┘    └─────────────┘
       ▲                  ▲                   ▲
       │                  │                   │
       └──────────────────┴───────────────────┘
            System Resource Management
```

## 4. Implementation Details

### 4.1 Configuration Classes

```java
@ObjectClassDefinition(name = "DM Reprocess Service")
public @interface Config {
    @AttributeDefinition(name = "Search Path")
    String searchPath() default "/content/dam";
    
    @AttributeDefinition(name = "Batch Size")
    int batchSize() default 50;
    
    // Other configuration options...
}
```

### 4.2 Error Handling

```java
try {
    processAsset(asset);
} catch (AssetProcessingException e) {
    log.error("Processing failed for {}", asset.getPath(), e);
    handleProcessingError(asset, e);
} finally {
    cleanup();
}
```

### 4.3 Resource Management

```java
try (ResourceResolver resolver = getResourceResolver()) {
    // Use resolver
} catch (LoginException e) {
    // Handle error
} finally {
    // Cleanup
}
```

## 5. Configuration Guide

### 5.1 OSGi Configuration

```json
{
  "org.apache.sling.commons.scheduler.Scheduler": {
    "schedulerExpression": "0 0/5 * * * ?",
    "concurrent": false
  },
  "com.shreyx.assetprocessor.core.dmreprocess.internal.DynamicMediaReprocessServiceImpl": {
    "searchPath": "/content/dam",
    "batchSize": 50,
    "retryAttempts": 3
  }
}
```

### 5.2 System Properties

```properties
dm.process.timeout=3600
dm.process.maxBatchSize=100
dm.process.minBatchSize=10
```

## 6. Integration Points

### 6.1 REST API

```http
POST /bin/shreyx/dm-reprocess
Content-Type: application/json

{
  "batchSize": 50,
  "path": "/content/dam/mysite"
}
```

### 6.2 JMX Monitoring

```java
@MBean(description = "DM Processing Monitor")
public interface DMProcessingMonitorMBean {
    int getActiveJobs();
    int getCompletedJobs();
    double getSuccessRate();
}
```

## 7. Usage Guide

### 7.1 Command Line

```bash
# Trigger processing
curl -X POST http://localhost:4502/bin/shreyx/dm-reprocess

# With custom batch size
curl -X POST http://localhost:4502/bin/shreyx/dm-reprocess?batchSize=25
```

### 7.2 Java API

```java
@Reference
private DynamicMediaReprocessService dmService;

public void process() {
    int processed = dmService.runOnce();
    log.info("Processed {} items", processed);
}
```

## 8. Testing & Validation

### 8.1 Unit Tests

```java
@Test
public void testRunOnce() {
    DynamicMediaReprocessService service = new DynamicMediaReprocessServiceImpl();
    int processed = service.runOnce();
    assertTrue(processed > 0);
}
```

### 8.2 Integration Tests

```java
@Test
public void testEndToEnd() {
    // Setup test assets
    createTestAssets();
    
    // Trigger processing
    dmService.runOnce();
    
    // Verify results
    verifyProcessingResults();
}
```

## 9. Troubleshooting Guide

### 9.1 Common Issues

1. **Processing Failures**
   ```
   ERROR: Asset processing failed: /content/dam/sample.jpg
   CAUSE: Insufficient memory
   ACTION: Check system resources and batch size
   ```

2. **Performance Issues**
   ```
   WARN: Processing queue building up
   CAUSE: System overload
   ACTION: Reduce batch size or increase processing interval
   ```

### 9.2 Monitoring

1. **Log Analysis**
   ```
   tail -f crx-quickstart/logs/error.log | grep "DM-REPROCESS"
   ```

2. **Performance Metrics**
   ```
   JMX Console → com.shreyx.assetprocessor → DMProcessingMonitor
   ```

### 9.3 Recovery Procedures

1. **Service Reset**
   ```java
   dmService.reset();
   ```

2. **Queue Clear**
   ```
   POST /bin/shreyx/dm-reprocess/clear
   ```
