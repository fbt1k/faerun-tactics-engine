package io.github.fbt1k.faeruntactics.domain.rules.dice.chains;
/**
 * ArmorClassCheck
 * final stage of hit comparison
 * 
 */
public final class ArmorClassCheck implements AttackModifierStep {

    @Override
    public boolean process(AttackContext context) {
       int totalAttack = context.getTotalAttackRoll();
       int targetAC = context.getTarget().getArmorClass();

       boolean isHit = totalAttack >= targetAC;
       context.setHit(isHit);
       
       return false;
    }
}