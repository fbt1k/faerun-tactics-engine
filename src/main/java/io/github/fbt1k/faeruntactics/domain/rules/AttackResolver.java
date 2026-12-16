package io.github.fbt1k.faeruntactics.domain.rules;

import java.util.List;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.model.Combatant.Stats;
import io.github.fbt1k.faeruntactics.domain.rules.dice.DiceRoller;
import io.github.fbt1k.faeruntactics.domain.rules.dice.RollMode;
import io.github.fbt1k.faeruntactics.domain.rules.dice.chains.AbilityBonusStep;
import io.github.fbt1k.faeruntactics.domain.rules.dice.chains.ArmorClassCheck;
import io.github.fbt1k.faeruntactics.domain.rules.dice.chains.AttackContext;
import io.github.fbt1k.faeruntactics.domain.rules.dice.chains.AttackModifierStep;
import io.github.fbt1k.faeruntactics.domain.rules.dice.chains.CriticalCheckStep;
public final class AttackResolver {
    
    private final DiceRoller diceRoller;
    private final List<AttackModifierStep> steps;
    
    public AttackResolver( DiceRoller diceRoller) {
        this.diceRoller = diceRoller;
        this.steps = List.of(
            new CriticalCheckStep(),
            new AbilityBonusStep(),
            // new ProficiencyBonusStep(),
            new ArmorClassCheck()
        );
    }

    public AttackResult resolveAttack(
        Combatant attacker,
        Combatant target,
        Stats attackStat,
        //boolean isProficient,
        RollMode rollMode,
        int damageDiceCount,
        int damageDiceSides
    ){
        int naturalRoll = diceRoller.rollD20(rollMode);

        AttackContext context = new AttackContext(attacker, target, attackStat, true, naturalRoll);
        
        for (AttackModifierStep step : steps) {
            boolean shouldContinue = step.process(context);
            if (!shouldContinue) {
                break;
            }
        }

        if (!context.isHit()) {
            return new AttackResult(
                false,
                false,
                context.getNaturalRoll(),
                context.getTotalAttackRoll(),
                0,
                context.getRollBreackdown()
            );
        }

        int actualDiceCount = context.isCritical() ? damageDiceCount * 2 : damageDiceCount;
        int diceDamage = diceRoller.roll(actualDiceCount, damageDiceSides);
        int statBounus = attacker.getModifier(attackStat);

        int totalDamage = Math.max(diceDamage, statBounus);
        
        target.takeDamage(totalDamage);
        return new AttackResult(
            true,
            context.isCritical(),
            context.getNaturalRoll(),
            context.getTotalAttackRoll(),
            totalDamage,
            context.getRollBreackdown()
        );
    }
}
