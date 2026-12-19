package io.github.fbt1k.faeruntactics.domain.event;

import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public record CombatantMovedEvent(Combatant actor, Position from, Position to) implements CombatEvent {}
