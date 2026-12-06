/*
 * TCSS 360 - Dungeon Adventure
 * Zachary Adams
 */
package model;

import java.util.Random;

/**
 * The player's character. Heroes may block incoming attacks.
 * and carry an inventory of items such as healing potions.
 *
 * @author Zachary Adams
 * @version 2026-11-01
 */
public abstract class Hero extends DungeonCharacter {

    /** Item name that identifies a healing potion in the inventory. */
    public static final String HEALING_POTION_NAME = "Healing Potion";

    /** Version identifier for serialized heroes. */
    private static final long serialVersionUID = 1L;

    /** Hit points restored by a healing potion. */
    private static final int POTION_HEAL = 50;

    /** How many times normal damage a critical hit deals. */
    private static final int CRITICAL_MULTIPLIER = 2;

    /** Random number generator shared by all heroes. */
    private static final Random RANDOM = new Random();

    /** Probability from 0.0 to 1.0 that the hero blocks an attack. */
    private final double myChanceToBlock;

    /** Probability from 0.0 to 1.0 that a landed attack is a critical hit. */
    private final double myChanceToCrit;

    /** Attacks blocked since the last call to collectBlocks. */
    private int myPendingBlocks;

    /** Items the hero is carrying. */
    private final Inventory myInventory;

    /**
     * Constructs a hero at full health with an empty inventory.
     *
     * @param theName the display name
     * @param theHitPoints the starting and maximum hit points
     * @param theAttackSpeed the attack speed
     * @param theChanceToHit the probability that an attack lands
     * @param theMinDamage the minimum attack damage
     * @param theMaxDamage the maximum attack damage
     * @param theChanceToBlock the probability of blocking an attack
     * @param theChanceToCrit the probability that a landed attack is a critical hit
     */
    public Hero(final String theName,
                final int theHitPoints,
                final int theAttackSpeed,
                final double theChanceToHit,
                final int theMinDamage,
                final int theMaxDamage,
                final double theChanceToBlock,
                final double theChanceToCrit) {
        super(theName, theHitPoints, theAttackSpeed, theChanceToHit,
              theMinDamage, theMaxDamage);
        myChanceToBlock = theChanceToBlock;
        myChanceToCrit = theChanceToCrit;
        myInventory = new Inventory();
    }

    /**
     * Reduces hit points by the given amount, stopping at zero.
     * Combat damage is blocked entirely if the hero's block roll succeeds;
     * other damage types cannot be blocked.
     *
     * @param theAmount the damage to take
     * @param theType the source of the damage
     */
    @Override
    public void takeDamage(final int theAmount, final DamageType theType) {
        if (theType != DamageType.COMBAT || RANDOM.nextDouble() >= myChanceToBlock) {
            super.takeDamage(theAmount, theType);
        } else {
            myPendingBlocks++;
        }
    }

    /**
     * Returns how many attacks this hero has blocked since this method was
     * last called, then resets the count. This lets the game report blocks
     * that happen as a side effect of taking damage.
     *
     * @return the number of blocked attacks
     */
    public int collectBlocks() {
        final int blocks = myPendingBlocks;
        myPendingBlocks = 0;
        return blocks;
    }

    /**
     * Attempts one attack on an opponent. If the attack lands, the opponent
     * takes a random amount of damage between the minimum and maximum damage,
     * and a critical hit deals double that amount.
     *
     * @param theOpponent the character being attacked
     * @return a message describing what happened
     * @throws IllegalArgumentException if the opponent is null
     */
    @Override
    public String attack(final DungeonCharacter theOpponent) {
        if (theOpponent == null) {
            throw new IllegalArgumentException("Opponent must not be null.");
        }
        final String result;
        if (RANDOM.nextDouble() >= getChanceToHit()) {
            result = getName() + " attacks " + theOpponent.getName() + " but misses.";
        } else {
            int damage = RANDOM.nextInt(getMaxDamage() - getMinDamage() + 1) + getMinDamage();
            final boolean critical = RANDOM.nextDouble() < myChanceToCrit;
            if (critical) {
                damage *= CRITICAL_MULTIPLIER;
            }
            theOpponent.takeDamage(damage, DamageType.COMBAT);
            result = getName() + (critical ? " lands a CRITICAL HIT on " : " hits ")
                    + theOpponent.getName() + " for " + damage + " damage.";
        }
        return result;
    }

    /**
     * Uses this hero's special skill against an opponent.
     *
     * @param theOpponent the character being fought
     * @return a message describing what happened
     */
    public abstract String specialSkill(DungeonCharacter theOpponent);

    /**
     * Drinks a healing potion from the inventory, if there is one,
     * restoring a fixed amount of hit points.
     *
     * @return true if a potion was used; false if none were carried
     */
    public boolean useHealingPotion() {
        boolean result = false;
        for (final Item item : myInventory.getItems()) {
            if (HEALING_POTION_NAME.equals(item.getName())) {
                myInventory.removeItem(item);
                heal(POTION_HEAL);
                result = true;
                break;
            }
        }
        return result;
    }

    /**
     * Returns the hero's inventory.
     *
     * @return the inventory
     */
    public Inventory getInventory() {
        return myInventory;
    }

    /**
     * Returns the probability that the hero blocks an attack.
     *
     * @return the chance to block, from 0.0 to 1.0
     */
    public double getChanceToBlock() {
        return myChanceToBlock;
    }

    /**
     * Returns the probability that a landed attack is a critical hit.
     *
     * @return the chance to crit, from 0.0 to 1.0
     */
    public double getChanceToCrit() {
        return myChanceToCrit;
    }

    /**
     * Returns the hero's name and hit points. The inventory is shown separately.
     *
     * @return a description of the hero
     */
    @Override
    public String toString() {
        return getName() + "\nHit Points: " + getHitPoints() + "/"
                + getMaxHitPoints();
    }
}
