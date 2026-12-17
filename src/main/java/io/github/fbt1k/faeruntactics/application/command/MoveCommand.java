package io.github.fbt1k.faeruntactics.application.command;

import  io.github.fbt1k.faeruntactics.domain.model.Combatant;
import  io.github.fbt1k.faeruntactics.domain.grid.Position;
public record MoveCommand(Combatant actor, Position targetPosition) implements CombatCommand {
}
