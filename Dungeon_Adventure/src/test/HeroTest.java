package test;



import data.HeroFactory;
import model.Hero;
import model.HeroType;
import model.Warrior;
import model.Priestess;
import model.Thief;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests hero creation using the HeroFactory.
 */

public class HeroTest {
    /**
     * Checks that the factory creates a Warrior.
     */
    @Test
    void testCreateWarrior() {
        final Hero hero = HeroFactory.createHero(
                HeroType.WARRIOR, "Test Warrior");

        assertInstanceOf(Warrior.class, hero);
        assertEquals("Test Warrior", hero.getName());
    }

    /**
     * Checks that the factory creates a Priestess.
     */
    @Test
    void testCreatePriestess() {
        final Hero hero = HeroFactory.createHero(
                HeroType.PRIESTESS, "Test Priestess");

        assertInstanceOf(Priestess.class, hero);
        assertEquals("Test Priestess", hero.getName());
    }

    /**
     * Checks that the factory creates a Thief
     */
    @Test
    void testCreateThief() {
        final Hero hero = HeroFactory.createHero(
                HeroType.THIEF, "Test Thief");

        assertInstanceOf(Thief.class, hero);
        assertEquals("Test Thief", hero.getName());
    }

    /**
     * makes sure that new heroes start at full health
     */
    @Test
    void testHeroStartsAtFullHealth() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(
                    type, "Test Hero");

            assertEquals(hero.getMaxHitPoints(),
                    hero.getHitPoints());
        }
    }

    /**
     * Checks that new heroes start with empty inventories
     */
    @Test
    void testHeroStartsWithEmptyInventory() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(
                    type, "Test Hero");

            assertNotNull(hero.getInventory());
            assertTrue(hero.getInventory().isEmpty());
            assertEquals(0, hero.getInventory().getPillarCount());
        }
    }

    /**
     * Checks that the factory rejects a null hero type
     */
    @Test
    void testNullHeroType() {
        assertThrows(IllegalArgumentException.class,
                () -> HeroFactory.createHero(null, "Test Hero"));
    }

    /**
     * Checks that creating two heroes produces
     * separate objects.
     */
    @Test
    void testSeparateHeroObjects() {
        final Hero first = HeroFactory.createHero(
                HeroType.WARRIOR, "First Hero");

        final Hero second = HeroFactory.createHero(
                HeroType.WARRIOR, "Second Hero");

        assertNotSame(first, second);
        assertNotSame(first.getInventory(), second.getInventory());
    }

    /**
     * Checks that every available hero type
     * can be created by the factory
     */
    @Test
    void testAllHeroTypes() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(
                    type, "Test Hero");

            assertNotNull(hero);
            assertEquals("Test Hero", hero.getName());
        }
    }

}
