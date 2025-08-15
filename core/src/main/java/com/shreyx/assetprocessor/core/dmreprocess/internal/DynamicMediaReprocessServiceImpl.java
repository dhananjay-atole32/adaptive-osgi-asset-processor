package com.shreyx.assetprocessor.core.dmreprocess.internal;

import com.shreyx.assetprocessor.core.dmreprocess.api.DynamicMediaReprocessService;
import com.shreyx.assetprocessor.core.dmreprocess.DMConstants;
import com.shreyx.assetprocessor.core.service.AsyncCommandInvoker;
import com.shreyx.assetprocessor.core.util.SystemLoadAdvisor;

import com.day.cq.search.QueryBuilder;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;

@Component(
    service = { DynamicMediaReprocessService.class },
    immediate = true
)
@Designate(ocd = DynamicMediaReprocessServiceImpl.Config.class)
public class DynamicMediaReprocessServiceImpl implements DynamicMediaReprocessService {

    private static final Logger log = LoggerFactory.getLogger(DynamicMediaReprocessServiceImpl.class);

    @Reference private ResourceResolverFactory rrf;
    @Reference private QueryBuilder queryBuilder;
    @Reference private AsyncCommandInvoker asyncInvoker;

    @ObjectClassDefinition(name = "Shreyx - DM Reprocess Service")
    public @interface Config {
        @AttributeDefinition(name = "Search root", description = "DAM path to scan")
        String searchPath() default "/content/dam";

        @AttributeDefinition(name = "DM profile path", description = "e.g. /conf/global/settings/dam/dm-profiles/my-dm-profile")
        String dmProfilePath();

        @AttributeDefinition(name = "Migrated flag property")
        String migratedFlag() default DMConstants.PN_MIGRATED_FLAG;

        @AttributeDefinition(name = "Min batch size")
        int minBatch() default 25;

        @AttributeDefinition(name = "Max batch size")
        int maxBatch() default 100;
    }

    private Config config;

    @Activate
    @Modified
    protected void activate(Config config) {
        this.config = config;
    }

    @Override
    public int runOnce() {
        return runOnce(-1);
    }

    @Override
    public int runOnce(int overrideBatchSize) {
        try (ResourceResolver resolver = rrf.getServiceResourceResolver(null)) {
            Session session = resolver.adaptTo(Session.class);
            if (session == null) {
                log.error("Could not get JCR session");
                return 0;
            }

            int batchSize = overrideBatchSize > 0 ? overrideBatchSize : calculateBatchSize();
            return processAssets(resolver, batchSize);
        } catch (Exception e) {
            log.error("Error in runOnce", e);
            return 0;
        }
    }

    @Override
    public void reset() {
        // Implementation for reset
        log.info("Resetting DM reprocess service");
    }

    private int calculateBatchSize() {
        if (SystemLoadAdvisor.isSystemOverloaded()) {
            return config.minBatch();
        }
        return config.maxBatch();
    }

    private int processAssets(ResourceResolver resolver, int batchSize) {
        // Implementation for processing assets
        // Returns number of assets submitted for processing
        return 0;
    }
}
