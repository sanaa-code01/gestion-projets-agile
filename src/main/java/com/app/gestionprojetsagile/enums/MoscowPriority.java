package com.app.gestionprojetsagile.enums;

/**
 * MoSCoW categories used to prioritise the Product Backlog.
 */
public enum MoscowPriority {
    MUST_HAVE(4),
    SHOULD_HAVE(3),
    COULD_HAVE(2),
    WONT_HAVE(0);

    private final int weight;

    MoscowPriority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
