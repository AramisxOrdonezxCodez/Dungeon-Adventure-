package test;

import data.MonsterDefinition;
import model.DamageType;
import model.Monster;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests monster healing.
 */
public class MonsterTest {

    /**
     * Creates a monster that always heals between 10 and 20 hit points.
     *
     * @param theChanceToHeal the probability that the monster heals
     * @return the monster
     */
    private Monster createMonster(final double theChanceToHeal) {
        return new Monster(new MonsterDefinition("Test", "Test Monster", 100, 1, 0.5,
                1, 2, theChanceToHeal, 10, 20));
    }

    /**
     * Checks that healing after combat damage is reported once, then cleared
     */
    @Test
    void testHealingIsReportedOnce() {
        final Monster monster = createMonster(1.0);
        monster.takeDamage(50, DamageType.COMBAT);

        final int healed = monster.collectHealing();
        assertTrue(healed >= 10 && healed <= 20);
        assertEquals(50 + healed, monster.getHitPoints());
        assertEquals(0, monster.collectHealing());
    }

    /**
     * Checks that a monster that never heals reports no healing
     */
    @Test
    void testNoHealingReportedWhenMonsterDoesNotHeal() {
        final Monster monster = createMonster(0.0);
        monster.takeDamage(50, DamageType.COMBAT);

        assertEquals(0, monster.collectHealing());
        assertEquals(50, monster.getHitPoints());
    }

    /**
     * Checks that a defeated monster or non-combat damage does not heal
     */
    @Test
    void testNoHealingWhenDefeatedOrNotCombatDamage() {
        final Monster defeated = createMonster(1.0);
        defeated.takeDamage(100, DamageType.COMBAT);
        assertEquals(0, defeated.collectHealing());

        final Monster raw = createMonster(1.0);
        raw.takeDamage(50, DamageType.RAW);
        assertEquals(0, raw.collectHealing());
    }

    /**
     * Checks that the reported healing is only what was actually restored
     */
    @Test
    void testHealingReportedStopsAtMaxHitPoints() {
        final Monster monster = createMonster(1.0);
        monster.takeDamage(1, DamageType.COMBAT);

        assertEquals(1, monster.collectHealing());
        assertEquals(100, monster.getHitPoints());
    }
}
