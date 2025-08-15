package com.shreyx.assetprocessor.core.service.internal;

import com.shreyx.assetprocessor.core.service.AsyncCommandInvoker;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
    service = AsyncCommandInvoker.class,
    immediate = true
)
public class AsyncCommandInvokerImpl implements AsyncCommandInvoker {

    private static final Logger log = LoggerFactory.getLogger(AsyncCommandInvokerImpl.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void invokeCommand(String command, ResourceResolver resolver) {
        try {
            // Implementation for async command invocation
            log.info("Invoking command: {}", command);
            // Add your implementation here
        } catch (Exception e) {
            log.error("Error executing command: " + command, e);
        }
    }
}
