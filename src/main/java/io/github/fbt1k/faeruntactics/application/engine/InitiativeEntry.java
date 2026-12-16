package io.github.fbt1k.faeruntactics.application.engine;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public record  InitiativeEntry(
    Combatant combatant,
    int initiative
) {
    
}
