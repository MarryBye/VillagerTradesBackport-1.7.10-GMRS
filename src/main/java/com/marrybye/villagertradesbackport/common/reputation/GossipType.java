package com.marrybye.villagertradesbackport.common.reputation;

/**
 * Gossip types and their exact 1.14+ parameters, matching the 26.4 reference source.
 */
public enum GossipType {

    MAJOR_NEGATIVE("major_negative", -5, 100, 10, 10),
    MINOR_NEGATIVE("minor_negative", -1, 200, 20, 20),
    MINOR_POSITIVE("minor_positive", 1, 25, 1, 5),
    MAJOR_POSITIVE("major_positive", 5, 20, 0, 20),
    TRADING("trading", 1, 25, 2, 20);

    public static final int REPUTATION_CHANGE_PER_EVENT = 25;
    public static final int REPUTATION_CHANGE_PER_EVERLASTING_MEMORY = 20;
    public static final int REPUTATION_CHANGE_PER_TRADE = 2;

    public final String id;
    public final int weight;
    public final int max;
    public final int decayPerDay;
    public final int decayPerTransfer;

    GossipType(String id, int weight, int max, int decayPerDay, int decayPerTransfer) {
        this.id = id;
        this.weight = weight;
        this.max = max;
        this.decayPerDay = decayPerDay;
        this.decayPerTransfer = decayPerTransfer;
    }

    public static GossipType fromId(String id) {
        if (id != null) {
            for (GossipType type : values()) {
                if (type.id.equals(id) || type.name()
                    .equalsIgnoreCase(id)) {
                    return type;
                }
            }
        }
        return null;
    }
}
