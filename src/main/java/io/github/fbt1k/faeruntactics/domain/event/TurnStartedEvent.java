package io.github.fbt1k.faeruntactics.domain.event;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public record TurnStartedEvent(Combatant combatant, int round) implements CombatEvent{}
