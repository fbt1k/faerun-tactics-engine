package io.github.fbt1k.faeruntactics.application.command;

import  io.github.fbt1k.faeruntactics.domain.model.Combatant;
public record AttackCommand(Combatant attacker, Combatant target) implements CombatCommand {
}
