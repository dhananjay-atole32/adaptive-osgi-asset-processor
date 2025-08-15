package com.shreyx.assetprocessor.core.dmreprocess.api;

import org.osgi.annotation.versioning.ProviderType;

@ProviderType
public interface DynamicMediaReprocessService {
    /** Triggers one full cycle (find → batch → reprocess). Returns number of items submitted. */
    int runOnce();

    /** Force a specific batch size (bypasses auto-tune just for this run). use -1 to auto. */
    int runOnce(int overrideBatchSize);

    /** Reset internal counters; does not clear per-asset status. */
    void reset();
}
