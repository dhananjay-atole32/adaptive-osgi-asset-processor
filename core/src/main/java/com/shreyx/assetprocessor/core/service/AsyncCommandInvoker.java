package com.shreyx.assetprocessor.core.service;

import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.annotation.versioning.ProviderType;

@ProviderType
public interface AsyncCommandInvoker {
    void invokeCommand(String command, ResourceResolver resolver);
}
