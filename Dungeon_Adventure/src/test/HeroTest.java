package test;



import data.HeroFactory;
import model.Hero;
import model.DamageType;
import model.DungeonCharacter;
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
     * Checks that only the Thief starts with a vision potion and only the
     * Warrior starts with a healing potion
     */
    @Test
    void testStartingPotions() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(type, "Test Hero");
            final int expected = type == HeroType.THIEF || type == HeroType.WARRIOR ? 1 : 0;
            assertEquals(expected, hero.getInventory().getItemCount());
        }
        final Hero thief = HeroFactory.createHero(HeroType.THIEF, "Test Thief");
        assertTrue(thief.getInventory().useVisionPotion());
        assertFalse(thief.getInventory().useVisionPotion());

        final Hero warrior = HeroFactory.createHero(HeroType.WARRIOR, "Test Warrior");
        assertFalse(warrior.getInventory().useVisionPotion());
        assertTrue(warrior.useHealingPotion());
        assertFalse(warrior.useHealingPotion());
    }

    /**
     * Checks each hero's critical hit chance
     */
    @Test
    void testCriticalHitChances() {
        assertEquals(0.1, HeroFactory.createHero(HeroType.WARRIOR, "W").getChanceToCrit());
        assertEquals(0.15, HeroFactory.createHero(HeroType.PRIESTESS, "P").getChanceToCrit());
        assertEquals(0.3, HeroFactory.createHero(HeroType.THIEF, "T").getChanceToCrit());
    }

    /**
     * Checks that critical hits happen, that they deal at most double damage,
     * and that normal hits stay within the damage range
     */
    @Test
    void testCriticalHitsDoubleDamage() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(type, "Test Hero");
            boolean sawCritical = false;
            for (int i = 0; i < 2000; i++) {
                final int[] damageTaken = {0};
                final DungeonCharacter dummy =
                        new DungeonCharacter("Dummy", 1000, 1, 0.0, 1, 1) {
                    @Override
                    public void takeDamage(final int theAmount, final DamageType theType) {
                        damageTaken[0] = theAmount;
                    }
                };
                final String message = hero.attack(dummy);
                final int damage = damageTaken[0];
                if (message.contains("CRITICAL HIT")) {
                    sawCritical = true;
                    assertTrue(damage >= hero.getMinDamage() * 2
                            && damage <= hero.getMaxDamage() * 2);
                } else if (message.contains("hits")) {
                    assertTrue(damage >= hero.getMinDamage()
                            && damage <= hero.getMaxDamage());
                } else {
                    assertEquals(0, damage);
                }
            }
            assertTrue(sawCritical, type + " never landed a critical hit.");
        }
    }

    /**
     * Checks that blocked combat attacks are reported once and block all damage,
     * while other damage types are never blocked
     */
    @Test
    void testBlocksAreReported() {
        final Hero hero = HeroFactory.createHero(HeroType.WARRIOR, "Test Hero");
        int blocked = 0;
        for (int i = 0; i < 2000; i++) {
            final int before = hero.getHitPoints();
            hero.takeDamage(1, DamageType.COMBAT);
            final int blocks = hero.collectBlocks();
            assertTrue(blocks == 0 || blocks == 1);
            assertEquals(before - (1 - blocks), hero.getHitPoints());
            assertEquals(0, hero.collectBlocks());
            blocked += blocks;
            hero.setHitPoints(hero.getMaxHitPoints());
        }
        assertTrue(blocked > 0, "No attack was ever blocked.");

        for (int i = 0; i < 500; i++) {
            hero.takeDamage(1, DamageType.ENVIRONMENTAL);
            hero.takeDamage(1, DamageType.RAW);
            assertEquals(0, hero.collectBlocks());
            hero.setHitPoints(hero.getMaxHitPoints());
        }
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
     * Checks that new heroes start with no pillars and, except for the
     * starting potions of the Thief and Warrior, an empty inventory
     */
    @Test
    void testHeroStartsWithEmptyInventory() {
        for (final HeroType type : HeroType.values()) {
            final Hero hero = HeroFactory.createHero(
                    type, "Test Hero");

            assertNotNull(hero.getInventory());
            if (type != HeroType.THIEF && type != HeroType.WARRIOR) {
                assertTrue(hero.getInventory().isEmpty());
            }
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
