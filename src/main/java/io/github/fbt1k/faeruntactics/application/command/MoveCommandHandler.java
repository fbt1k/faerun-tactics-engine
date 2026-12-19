package io.github.fbt1k.faeruntactics.application.command;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.application.engine.BattleState;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.grid.ThreatZoneEvaluator;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResolver;
import io.github.fbt1k.faeruntactics.domain.rules.dice.RollMode;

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

    public boolean handle(MoveCommand command) {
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

        if (from.distanceTo(targetPosition) != 1) {
            return false;
        }
        if (!arena.isWalkable(targetPosition)) {
            return false;
        }

        int moveCost = arena.getTerrain(targetPosition).getMovementCost();
        if (!actor.getActionEconomy().consumeRemainingMovement(moveCost)) {
            return false;
        }

        List<Combatant> attackers = threatZoneEvaluator.getOpportinityAttackers(arena, actor, from, targetPosition);

        for (Combatant enemy : attackers) {
            if (enemy.getTeam() == actor.getTeam()) {
                continue;
            }
            enemy.getActionEconomy().consumeReaction();

            attackResolver.resolveAttack(enemy, actor, Combatant.Stats.STRENGTH, RollMode.NORMAL, 1, 6);

            if (!actor.isAlive()) {
                engine.checkBattleOver();
                arena.removeCombatant(actor);
                return true;
            }

            return true;
        }
        arena.placeCombatant(actor, targetPosition);

        return true;

    }

}
