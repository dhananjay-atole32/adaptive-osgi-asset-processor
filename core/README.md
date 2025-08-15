# Core Module - AEM Asset Processor

This module contains the core functionality for the AEM Asset Processor project. It provides OSGi services and components for asset processing and system management.

## Features

### Asset Processing
* `DynamicMediaReprocessService`: Service for reprocessing Dynamic Media assets
* `AsyncCommandInvoker`: Service for asynchronous command execution
* `SystemLoadAdvisor`: System load monitoring and management service

### Services

#### DynamicMediaReprocessService
* Handles asset reprocessing requests
* Manages reprocessing queues and workflows
* Provides status tracking for reprocessing jobs

#### AsyncCommandInvoker
* Executes commands asynchronously
* Provides command status tracking
* Supports command prioritization
* Command retry mechanisms

#### SystemLoadAdvisor
* Monitors system resources
* Provides load balancing recommendations
* JMX integration for system metrics
* Configurable thresholds

### Configuration

The core services can be configured through the AEM OSGi configuration console:

1. DynamicMediaReprocessService Configuration
   - Queue Size
   - Thread Pool Settings
   - Retry Attempts
   - Error Handling

2. SystemLoadAdvisor Configuration
   - CPU Threshold
   - Memory Threshold
   - Thread Pool Settings
   - Monitoring Interval

### JMX Integration

System metrics are exposed through JMX MBeans:
- CPU Usage
- Memory Usage
- Queue Status
- Processing Statistics

### Dependencies

* AEM SDK API: 2024.4.15860.20240410T113939Z-240300
* Core Components: 2.28.0
* Java Version: 11

### OSGi Dependencies

The following packages are dynamically imported:
- com.sun.management.*
- com.day.cq.search
- com.day.cq.wcm.api

## Build and Installation

To build the core module:

```bash
mvn clean install
```

To install only the core bundle:

```bash
mvn clean install -PautoInstallBundle
```

## Testing

The module includes both unit tests and integration tests:

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify -Plocal
```
