# Asset Processor - Technical Architecture

## System Architecture

### High-Level Component Diagram
```mermaid
graph TD
    subgraph AEM
        A[Asset Processor Service] --> B[Dynamic Media Service]
        A --> C[System Monitor]
        A --> D[Job Queue]
        E[REST API] --> A
        F[Scheduler] --> A
        G[JMX Monitor] --> C
    end
    B --> H[Dynamic Media Cloud]
    I[Client Applications] --> E
```

## Core Components

### 1. Asset Processor Service
- **Interface**: `DynamicMediaReprocessService`
- **Implementation**: `DynamicMediaReprocessServiceImpl`
- **Purpose**: Orchestrates asset processing operations
- **Key Features**:
  * Batch processing
  * Queue management
  * Status tracking

### 2. System Monitor
- **Interface**: `SystemResourceMonitor`
- **Implementation**: `SystemResourceMonitorImpl`
- **Purpose**: Monitors system resources
- **Metrics**:
  * CPU usage
  * Memory utilization
  * Thread pool status

### 3. Job Queue
- **Interface**: `ProcessingQueue`
- **Implementation**: `ProcessingQueueImpl`
- **Purpose**: Manages processing requests
- **Features**:
  * Priority handling
  * Batch optimization
  * Status tracking

## Service Implementation

### 1. Asset Processing Flow
```mermaid
sequenceDiagram
    participant C as Client
    participant API as REST API
    participant S as ProcessorService
    participant Q as Queue
    participant DM as DynamicMedia

    C->>API: Request Processing
    API->>S: Process Assets
    S->>Q: Queue Request
    Q->>S: Process Batch
    S->>DM: Update Assets
    DM-->>S: Status Update
    S-->>API: Response
    API-->>C: Status
```

### 2. Monitoring Integration
```mermaid
sequenceDiagram
    participant M as Monitor
    participant S as Service
    participant J as JMX

    M->>S: Check Status
    S->>M: Resource Usage
    M->>J: Update Metrics
```

## OSGi Configuration

### 1. Service Configuration
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jcr:root xmlns:sling="http://sling.apache.org/jcr/sling/1.0"
          xmlns:jcr="http://www.jcp.org/jcr/1.0"
          jcr:primaryType="sling:OsgiConfig"
          searchPath="/content/dam"
          batchSize="{Long}50"
          enabled="{Boolean}true"/>
```

### 2. Monitor Configuration
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jcr:root xmlns:sling="http://sling.apache.org/jcr/sling/1.0"
          xmlns:jcr="http://www.jcp.org/jcr/1.0"
          jcr:primaryType="sling:OsgiConfig"
          cpuThreshold="{Long}80"
          memoryThreshold="{Long}85"
          checkInterval="{Long}60"/>
```

## API Specification

### 1. REST Endpoints

#### Process Assets
```
POST /api/assets/process
Content-Type: application/json

{
    "path": "/content/dam/folder",
    "recursive": true,
    "batchSize": 50
}
```

#### Check Status
```
GET /api/assets/status/{jobId}
```

### 2. Response Format
```json
{
    "status": "running|complete|failed",
    "processed": 100,
    "total": 150,
    "errors": [],
    "startTime": "2025-08-15T10:00:00Z",
    "endTime": "2025-08-15T10:30:00Z"
}
```

## Data Model

### 1. Processing Job
```java
public class ProcessingJob {
    private String id;
    private String path;
    private int batchSize;
    private JobStatus status;
    private Date startTime;
    private Date endTime;
    private List<ProcessingError> errors;
}
```

### 2. System Metrics
```java
public class SystemMetrics {
    private double cpuUsage;
    private double memoryUsage;
    private int activeThreads;
    private int queuedJobs;
    private Date timestamp;
}
```

## Security

### 1. Authentication
- Service user authentication
- API endpoint security
- JMX security

### 2. Authorization
- Service ACLs
- API permissions
- Monitor access control

## Performance Considerations

### 1. Batch Processing
- Dynamic batch sizing
- Resource-aware scheduling
- Queue optimization

### 2. Memory Management
- Batch memory limits
- Cache configuration
- GC optimization

## Error Handling

### 1. Error Categories
- Asset processing errors
- System resource errors
- Configuration errors

### 2. Recovery Strategies
- Automatic retries
- Batch size adjustment
- Error notification

## Monitoring

### 1. JMX MBeans
```java
public interface ProcessorMBean {
    int getActiveJobs();
    int getQueuedJobs();
    double getAverageProcessingTime();
    Map<String, Integer> getErrorCounts();
}
```

### 2. Metrics
- Processing rates
- Success/failure ratios
- Resource utilization
- Queue status
