package com.davidblackcn.lorianarchorbit.client.distance;

/** CUSTOM represents observed settings, never a choice to write. */
public enum DistanceMode {
    NORMAL, BOBBY, VOXY, CUSTOM;

    public static DistanceMode from(boolean bobby, boolean voxy, boolean rendering, boolean ingest) {
        if (!voxy && !rendering && !ingest) return bobby ? BOBBY : NORMAL;
        if (!bobby && voxy && rendering && ingest) return VOXY;
        return CUSTOM;
    }
}
