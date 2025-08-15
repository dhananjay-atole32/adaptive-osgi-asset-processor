package com.shreyx.assetprocessor.core.dmreprocess;

public final class DMConstants {
    private DMConstants() {}
    /** custom metadata props written on dam:Asset's jcr:content/metadata */
    public static final String PN_MIGRATED_FLAG = "dam:migrated";
    public static final String PN_REP_STATUS    = "cq:lastReplicationAction";
    public static final String PN_REP_TIME      = "cq:lastReplicated";

    public static final String PN_TRACK_STATUS  = "shreyx:dmReprocessStatus"; // NOT_STARTED, QUEUED, DONE, FAILED
    public static final String PN_TRACK_JOBID   = "shreyx:dmReprocessJobId";
    public static final String PN_TRACK_AT      = "shreyx:dmReprocessAt";     // Date

    /** values */
    public static final String STATUS_NOT_STARTED = "NOT_STARTED";
    public static final String STATUS_QUEUED      = "QUEUED";
    public static final String STATUS_DONE        = "DONE";
    public static final String STATUS_FAILED      = "FAILED";
}
