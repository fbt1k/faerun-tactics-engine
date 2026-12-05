package io.github.fbt1k.faeruntactics.domain.rules.dice.chains;
/**
 * CriticalCheckStep
 * critical hit verification link
 * 
 */
public class CriticalCheckStep implements AttackModifierStep {

    @Override
    public boolean process(AttackContext context){
        int  naturalRoll = context.getNaturalRoll();
        if (naturalRoll == 1) {
            context.setHit(false);
            context.setCritical(false);
            return false;
        } 
        
        if (naturalRoll == 20) {
            context.setHit(true);
            context.setCritical(true);
            return false;
        }
        return true;
    }
}