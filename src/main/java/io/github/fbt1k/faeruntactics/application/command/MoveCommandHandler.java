package io.github.fbt1k.faeruntactics.application.command;


import java.util.Objects;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.application.engine.BattleState;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.grid.ThreatZoneEvaluator;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResolver;

public class MoveCommandHandler {
    private final CombatEngine engine;
    private final BattleArena arena;
    private final ThreatZoneEvaluator threatZoneEvaluator;
    private final AttackResolver attackResolver;

    public MoveCommandHandler(
        CombatEngine engine, 
        BattleArena arena,
        ThreatZoneEvaluator threatZoneEvaluator,
        AttackResolver attackResolver) {
            this.engine = engine;
            this.arena = arena;
            this.threatZoneEvaluator = threatZoneEvaluator;
            this.attackResolver = attackResolver;
    }
    
    public boolean handle(MoveCommand command){
        Combatant actor = command.actor();
        Position targetPosition = command.targetPosition();

        Optional<Position> fromOpt = arena.getPosition(actor);
        if (fromOpt.isEmpty()) {
            return false;
        }
        Position from = fromOpt.get();
        
        boolean actorCanAct = engine.getState() == BattleState.AWATING_INPUT
            && actor.isAlive()
            && Objects.equals(engine.getCurrentCombatant(), actor);
        if (!actorCanAct) {
            return false;
        }

        // TODO: проверить, хватает ли актёру очков перемещения.
        // TODO: проверить, доступна ли целевая клетка.

        return actorCanAct;

    }
    
}
