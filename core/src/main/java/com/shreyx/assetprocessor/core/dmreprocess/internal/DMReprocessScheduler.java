package com.shreyx.assetprocessor.core.dmreprocess.internal;

import com.shreyx.assetprocessor.core.dmreprocess.api.DynamicMediaReprocessService;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.*;
import org.apache.sling.commons.scheduler.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = Runnable.class, immediate = true, configurationPolicy = ConfigurationPolicy.REQUIRE, property = {
        "scheduler.concurrent:Boolean=false",
        "scheduler.name=Shreyx - DM Reprocess Scheduler"
})
@Designate(ocd = DMReprocessScheduler.Config.class)
public class DMReprocessScheduler implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(DMReprocessScheduler.class);

    @ObjectClassDefinition(name = "Shreyx - DM Reprocess Scheduler")
    public @interface Config {
        @AttributeDefinition(name = "Cron", description = "e.g. every 5 min: 0 0/5 * * * ?")
        String schedulerExpression() default "0 0/5 * * * ?";

        @AttributeDefinition(name = "Enable")
        boolean enabled() default false;
    }

    @Reference private Scheduler scheduler;
    @Reference private DynamicMediaReprocessService service;

    private volatile boolean enabled;

    @Activate @Modified
    protected void activate(Config cfg) {
        this.enabled = cfg.enabled();
    }

    @Override
    public void run() {
        if (!enabled) {
            return;
        }
        try {
            service.runOnce();
        } catch (Exception e) {
            log.error("Failed to run DM reprocess", e);
        }
    }
}
