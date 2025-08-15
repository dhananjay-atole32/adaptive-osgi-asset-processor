# UI.config Module - AEM Asset Processor

This module contains OSGi configurations for the Asset Processor project.

## Configuration Areas

### Asset Processing Settings

1. Dynamic Media Processing
   ```json
   {
     "threadPoolSize": 10,
     "queueSize": 1000,
     "retryAttempts": 3,
     "processingTimeout": 3600
   }
   ```

2. System Load Management
   ```json
   {
     "maxCpuThreshold": 80,
     "maxMemoryThreshold": 85,
     "monitoringInterval": 60
   }
   ```

### Service Configurations

1. AsyncCommandInvoker
   - Thread pool settings
   - Queue management
   - Retry policies

2. SystemLoadAdvisor
   - Resource thresholds
   - Monitoring intervals
   - Alert configurations

## Environment-Specific Configurations

Separate configurations for:
- Development
- Stage
- Production

## Installation

```bash
mvn clean install -PautoInstallPackage
```

## Configuration Validation

1. Use the AEM Web Console
2. Check error logs
3. Verify service status
