package io.github.fbt1k.faeruntactics.domain.rules;

import java.util.List;

public record AttackResult(
        boolean hit,
        boolean critical,
        int naturalRoll,
        int totalAttackRoll,
        int damageDealt,
        List<String> rollBreakdown
) {
}

