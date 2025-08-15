# UI.apps Module - AEM Asset Processor

This module contains the AEM components, templates, and clientlibs for the Asset Processor project.

## Components

### Asset Processing Components

1. `asset-processor`
   - Component for initiating asset processing
   - Progress tracking and status display
   - Error handling and retry options

2. `batch-processor`
   - Batch processing interface
   - Queue management
   - Progress monitoring

3. `processing-status`
   - Status display component
   - Processing history
   - Error logs visualization

## Clientlibs

### CSS/LESS
- `clientlib-base`: Base styles
- `clientlib-processor`: Asset processor specific styles
- `clientlib-status`: Status display styles

### JavaScript
- `clientlib-processor.js`: Processing functionality
  * Queue management
  * Progress tracking
  * Status updates
  * Error handling

## Templates

1. Asset Processor Console
   - Processing queue management
   - System status display
   - Configuration interface

2. Status Dashboard
   - Real-time status updates
   - Processing history
   - System metrics visualization

## Overlays

Custom overlays for:
- DAM admin interface
- Processing dialogs
- Status displays

## Build and Installation

```bash
mvn clean install -PautoInstallPackage
```
