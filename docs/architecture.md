# Dynamic Media Asset Reprocessing - Architecture & Solution Design

## Overview

The Dynamic Media Asset Reprocessing system is a robust OSGi-based solution for AEM that enables automated reprocessing of Dynamic Media assets. The system provides a scalable, configurable, and monitored approach to handling large-scale asset reprocessing tasks.

## Architecture

### Component Diagram
```
┌──────────────────┐    ┌─────────────────┐    ┌────────────────┐
│  DMReprocess     │    │  DynamicMedia   │    │    System      │
│    Servlet       │───▶│ Reprocess       │◀───│Load Advisor    │
└──────────────────┘    │   Service       │    └────────────────┘
                        └─────────────────┘
             ▲                  ▲                      ▲
             │                  │                      │
             │          ┌──────────────┐              │
             └──────────│   Async      │──────────────┘
                       │   Command     │
                       │   Invoker     │
                       └──────────────┘
```

### Core Components

1. **Dynamic Media Reprocess Service**
   - Interface: `DynamicMediaReprocessService`
   - Implementation: `DynamicMediaReprocessServiceImpl`
   - Purpose: Core service managing asset reprocessing workflow
   - Features:
     * Batch processing control
     * Resource resolution
     * Asset discovery and processing

2. **DMReprocess Scheduler**
   - Component: `DMReprocessScheduler`
   - Purpose: Scheduled execution of reprocessing tasks
   - Features:
     * Configurable scheduling via cron expressions
     * Concurrent execution control
     * Enable/disable functionality

3. **DMReprocess Servlet**
   - Component: `DMReprocessServlet`
   - Purpose: REST endpoint for triggering reprocessing
   - Endpoint: `/bin/shreyx/dm-reprocess`
   - Features:
     * Manual trigger capability
     * Batch size override
     * JSON response with status

4. **Supporting Services**
   - AsyncCommandInvoker: Asynchronous command execution
   - SystemLoadAdvisor: System resource monitoring
   - QueryBuilder: Asset discovery and filtering

## Configuration

### DynamicMediaReprocessService Configuration
```json
{
    "searchPath": "/content/dam",
    "dmProfilePath": "/conf/global/settings/dam/dm-profiles/my-dm-profile",
    "migratedFlag": "dam:migrated",
    "minBatch": 25,
    "maxBatch": 100
}
```

### Scheduler Configuration
```json
{
    "schedulerExpression": "0 0/5 * * * ?",
    "enabled": false,
    "scheduler.concurrent": false
}
```

## Implementation Details

### 1. Asset Processing Flow

```
1. Discovery → 2. Batching → 3. Processing → 4. Status Update
```

#### Discovery Phase
- Uses QueryBuilder to find eligible assets
- Filters based on migration status
- Respects configured search paths

#### Batching Phase
- Dynamic batch size based on system load
- Configurable min/max batch sizes
- Optimized for system resources

#### Processing Phase
- Asynchronous command execution
- Resource-aware processing
- Error handling and retries

#### Status Update Phase
- Asset metadata updates
- Processing status tracking
- Completion verification

### 2. System Integration

#### OSGi Service Registration
```java
@Component(
    service = { DynamicMediaReprocessService.class },
    immediate = true
)
```

#### Dependency Injection
```java
@Reference private ResourceResolverFactory rrf;
@Reference private QueryBuilder queryBuilder;
@Reference private AsyncCommandInvoker asyncInvoker;
```

### 3. API Methods

#### RunOnce Operation
```java
int runOnce();  // Auto batch size
int runOnce(int overrideBatchSize);  // Manual batch size
```

#### Reset Operation
```java
void reset();  // Reset internal counters
```

## Security Considerations

1. **Authentication & Authorization**
   - Servlet requires admin privileges
   - Resource resolver session management
   - Secure configuration handling

2. **Resource Protection**
   - Session cleanup
   - Resource resolver cleanup
   - Error state handling

## Performance Optimization

1. **Batch Processing**
   - Dynamic batch sizing
   - System load monitoring
   - Resource-aware execution

2. **Asynchronous Execution**
   - Non-blocking operations
   - Parallel processing where possible
   - Queue management

3. **Resource Management**
   - Session pooling
   - Connection management
   - Memory optimization

## Monitoring & Maintenance

### JMX Monitoring
- Processing queue status
- System resource utilization
- Error rates and types

### Logging
- Processing status logs
- Error tracking
- Performance metrics

### Health Checks
- Service status
- Resource availability
- System capacity

## Error Handling

1. **Recovery Mechanisms**
   - Automatic retries
   - Batch size adjustments
   - Error logging and reporting

2. **Error Categories**
   - Asset processing errors
   - System resource errors
   - Configuration errors

## Best Practices

1. **Implementation**
   - Use appropriate batch sizes
   - Monitor system resources
   - Implement error handling

2. **Configuration**
   - Regular schedule updates
   - Resource threshold tuning
   - Error threshold configuration

3. **Maintenance**
   - Regular log review
   - Performance monitoring
   - Configuration updates

## Troubleshooting

### Common Issues
1. Processing Failures
   - Check system resources
   - Verify asset accessibility
   - Review error logs

2. Performance Issues
   - Monitor batch sizes
   - Check system load
   - Review concurrent operations

3. Configuration Problems
   - Verify OSGi configurations
   - Check service references
   - Review path settings
