package io.github.fbt1k.faeruntactics.domain.model;

import java.util.HashMap;
import java.util.Map;
/**
 * 
 * Combatant base unit hero/enemy/monster
 * базовые статы
 * расчет модификаторов
 * логика получения урона
 * метод решения хода
 * метод смерти
 */
public abstract class Combatant {
    public enum Stats{
        STRENGTH,
        DEXTERITY,
        CONSTITUTION,
        INTELLIGENCE,
        WISDOM,
        CHARISMA
    }

    protected String name;
    protected int maxHealth;
    protected int currentHealth;
    protected int armorClass;

    protected final Map<Stats, Integer> stats = new HashMap<>();

    public Combatant(String name, int maxHealth, int armorClass) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.armorClass = armorClass;

        for (Stats stat : Stats.values()) {
            stats.put(stat, 10); // Default value for all stats
        }
    }

    public int getModifier(Stats stat) {
        return Math.floorDiv(stats.get(stat)-10, 2);
    }

    public void takeDamage(int damage) {
        this.currentHealth = Math.max(0, this.currentHealth - damage);
        if (this.currentHealth == 0) {
            onDeath();
        }
    }

    public abstract void takeTurn(Combatant target);
    
    protected abstract void onDeath();
    
}
