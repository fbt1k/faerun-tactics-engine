package io.github.fbt1k.faeruntactics.domain.rules.dice.chains;

import io.github.fbt1k.faeruntactics.domain.model.Combatant.Stats;

/**
 * AbilityBonusStep
 * stat modifier verification step
 * 
 */
public final class AbilityBonusStep implements AttackModifierStep {

    @Override
    public boolean process(AttackContext context) {
        Stats stat = context.getAttackStat();
        int modifier = context.getAttacker().getModifier(stat);
        
        context.addModifier(modifier, stat.name());
        return true;
    }

}
