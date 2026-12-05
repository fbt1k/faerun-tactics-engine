package io.github.fbt1k.faeruntactics.domain.rules.dice.chains;
/**
 * AttackModifierStep
 * common interface for a link in a chain
 * 
 */
public interface AttackModifierStep {
    boolean process(AttackContext context);
}