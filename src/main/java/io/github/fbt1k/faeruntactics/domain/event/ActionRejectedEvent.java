package io.github.fbt1k.faeruntactics.domain.event;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public record  ActionRejectedEvent(Combatant actor, String reason) implements CombatEvent{}
