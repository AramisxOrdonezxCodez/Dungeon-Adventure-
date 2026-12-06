/*
 * TCSS 360 - Dungeon Adventure
 * Zachary Adams
 */
package model;

import data.MonsterDefinition;

/**
 * A balanced monster with moderate damage and a fair chance to heal.
 *
 * @author Zachary Adams
 * @version 2026-11-08
 */
public class Skeleton extends Monster {

    /** Version identifier for serialized skeletons. */
    private static final long serialVersionUID = 1L;

    /** The stats shared by every skeleton. */
    private static final MonsterDefinition DEFINITION =
            new MonsterDefinition("Skeleton", "Skeleton", 75, 3, 0.8, 15, 30, 0.3, 25, 35);

    /**
     * Constructs a skeleton at full health.
     */
    public Skeleton() {
        super(DEFINITION);
    }

    /**
     * Constructs a skeleton at full health using stats loaded from the database.
     *
     * @param theDefinition the stats for this skeleton
     */
    public Skeleton(final MonsterDefinition theDefinition) {
        super(theDefinition);
    }
}
