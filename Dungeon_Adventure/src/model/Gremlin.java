/*
 * TCSS 360 - Dungeon Adventure
 * Zachary Adams
 */
package model;

import data.MonsterDefinition;

/**
 * A small, fast monster that deals very light damage and heals rarely.
 *
 * @author Zachary Adams
 * @version 2026-11-08
 */
public class Gremlin extends Monster {

    /** Version identifier for serialized gremlins. */
    private static final long serialVersionUID = 1L;

    /** The stats shared by every gremlin. */
    private static final MonsterDefinition DEFINITION =
            new MonsterDefinition("Gremlin", "Gremlin", 50, 5, 0.8, 5, 10, 0.1, 10, 15);

    /**
     * Constructs a gremlin at full health.
     */
    public Gremlin() {
        super(DEFINITION);
    }

    /**
     * Constructs a gremlin at full health using stats loaded from the database.
     *
     * @param theDefinition the stats for this gremlin
     */
    public Gremlin(final MonsterDefinition theDefinition) {
        super(theDefinition);
    }
}
