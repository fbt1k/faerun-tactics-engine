package io.github.fbt1k.faeruntactics.domain.rules.dice.chains;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
 
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.model.Combatant.Stats; 
/**
 * AttackContext 
 * container for all the information needed to resolve an attack
 */
public final class AttackContext {
    private final Combatant attacker;
    private final Combatant target;
    private final Stats attackStat;
    private final boolean proficient;
    private final int naturalRoll;


    private int totalModifier = 0;
    private final List<String> rollBreackdown = new ArrayList<>();

    private boolean hit = false;
    private boolean critical = false;

    public AttackContext(Combatant attacker, Combatant target, Stats attackStat, boolean proficient, int naturalRoll) {
        this.attacker = attacker;
        this.target = target;
        this.attackStat = attackStat;
        this.proficient = proficient;
        this.naturalRoll = naturalRoll;
        this.rollBreackdown.add("d20:" + naturalRoll);
    }

    public void addModifier(int value, String reason) {
        this.totalModifier += value;
        String sign = value >= 0 ? "+" : "";
        this.rollBreackdown.add(sign + value + " (" + reason + ")");
    }
    

    public int getTotalAttackRoll() {
        return naturalRoll + totalModifier;
    }

    public Combatant getAttacker() {return attacker;}
    public Combatant getTarget() {return target;}
    public Stats getAttackStat() {return attackStat;}
    public boolean isProficient() {return proficient;}
    public int getNaturalRoll() {return naturalRoll;}
    public int getTotalModifier() {return totalModifier;}

    public List<String> getRollBreackdown() {
        return Collections.unmodifiableList(rollBreackdown);
    }

    public boolean isHit() {return hit;}
    public void setHit(boolean hit) {this.hit = hit;}

    public boolean isCritical() {return critical;}
    public void setCritical(boolean critical) {this.critical = critical;}
}