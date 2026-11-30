/*
 * TCSS 360 - Dungeon Adventure
 * Zachary Adams
 */
package model;

/**
 * The source of damage a dungeon character takes, which decides
 * whether the character can react to it.
 *
 * @author Zachary Adams
 * @version 2026-11-30
 */
public enum DamageType {

    /** Damage applied exactly as given, with no blocking and no reactions. */
    RAW,

    /** Damage from attacks and skills; heroes may block it and monsters may heal after it. */
    COMBAT,

    /** Damage from the dungeon itself, such as pits; it cannot be blocked. */
    ENVIRONMENTAL
}
