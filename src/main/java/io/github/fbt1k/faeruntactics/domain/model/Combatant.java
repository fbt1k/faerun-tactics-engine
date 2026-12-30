package io.github.fbt1k.faeruntactics.domain.model;

import java.util.HashMap;
import java.util.Map;

import  io.github.fbt1k.faeruntactics.domain.grid.Direction;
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
    protected int speed;
    protected Team team;
    protected Direction facing;

    protected final Map<Stats, Integer> stats = new HashMap<>();
    protected final ActionEconomy actionEconomy;

    public Combatant(String name, int maxHealth, int armorClass, int speed, Direction facing) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.armorClass = armorClass;
        this.speed = speed;
        this.actionEconomy = new ActionEconomy(speed);
        this.facing = Direction.NORTH;

        for (Stats stat : Stats.values()) {
            stats.put(stat, 10); // Default value for all stats
        }
    }

   public Combatant(String name, int maxHealth, int armorClass, Direction facing) {
    this(name, maxHealth, armorClass, 6, facing);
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

    public void turnTo(Direction facing){
        this.facing = facing;
    }

    public boolean isAlive() {
        return this.currentHealth > 0;
    }
    
    public String getName() {return name;}
    public int getMaxHealth() {return maxHealth;}
    public int getCurrentHealth() {return currentHealth;}
    public int getArmorClass() {return armorClass;}
    public int getSpeed() {return speed;}
    public ActionEconomy getActionEconomy() {return actionEconomy;}
    public Team getTeam() { return team; }

    protected abstract void onDeath();
    
}
