package io.github.fbt1k.faeruntactics.application.command;

import  io.github.fbt1k.faeruntactics.domain.model.Combatant;
public record EndTurnCommand(Combatant actor) implements CombatCommand {
}

