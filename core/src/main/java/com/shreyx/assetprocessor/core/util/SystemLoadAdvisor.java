package com.shreyx.assetprocessor.core.util;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

public class SystemLoadAdvisor {
    private static final OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

    private SystemLoadAdvisor() {
        // Utility class
    }

    public static double getSystemLoad() {
        return osBean.getSystemLoadAverage();
    }

    public static int getAvailableProcessors() {
        return osBean.getAvailableProcessors();
    }

    public static boolean isSystemOverloaded() {
        double load = getSystemLoad();
        return load > 0 && load > getAvailableProcessors();
    }
}
