package io.github.fbt1k.faeruntactics.domain.event;


import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResult;

public record  AttackResolverEvent(Combatant attacker, Combatant target, AttackResult result, boolean opportunityAttack) implements CombatEvent {}
