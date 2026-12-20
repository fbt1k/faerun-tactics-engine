package io.github.fbt1k.faeruntactics.application.command;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.application.engine.BattleState;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;
import io.github.fbt1k.faeruntactics.application.port.EventPublisher;
import io.github.fbt1k.faeruntactics.domain.event.ActionRejectedEvent;
import io.github.fbt1k.faeruntactics.domain.event.AttackResolverEvent;
import io.github.fbt1k.faeruntactics.domain.event.CombatantMovedEvent;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.grid.ThreatZoneEvaluator;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResolver;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResult;
import io.github.fbt1k.faeruntactics.domain.rules.dice.RollMode;

public class MoveCommandHandler {

    private final CombatEngine engine;
    private final BattleArena arena;
    private final ThreatZoneEvaluator threatZoneEvaluator;
    private final AttackResolver attackResolver;
    private final EventPublisher eventPublisher;

    public MoveCommandHandler(
            CombatEngine engine,
            BattleArena arena,
            ThreatZoneEvaluator threatZoneEvaluator,
            AttackResolver attackResolver,
            EventPublisher eventPublisher) {
        this.engine = engine;
        this.arena = arena;
        this.threatZoneEvaluator = threatZoneEvaluator;
        this.attackResolver = attackResolver;
        this.eventPublisher = eventPublisher;
    }

    public boolean handle(MoveCommand command) {
        Combatant actor = command.actor();
        Position targetPosition = command.targetPosition();

        Optional<Position> fromOpt = arena.getPosition(actor);
        if (fromOpt.isEmpty()) {
            return false;
        }
        Position from = fromOpt.get();

        boolean actorCanAct = engine.getState() == BattleState.AWAITING_INPUT
                && actor.isAlive()
                && Objects.equals(engine.getCurrentCombatant(), actor);
        if (!actorCanAct) {
            return false;
        }

        if (from.distanceTo(targetPosition) != 1) {
            return false;
        }
        if (!arena.isWalkable(targetPosition)) {
            eventPublisher.publish(new ActionRejectedEvent(actor, "Paht is blocked"));
            return false;
        }

        int moveCost = arena.getTerrain(targetPosition).getMovementCost();
        if (!actor.getActionEconomy().consumeRemainingMovement(moveCost)) {
            eventPublisher.publish(new ActionRejectedEvent(actor, "Not enough movement"));
            return false;
        }

        List<Combatant> attackers = threatZoneEvaluator.getOpportinityAttackers(arena, actor, from, targetPosition);

        for (Combatant enemy : attackers) {
            if (enemy.getTeam() == actor.getTeam()) {
                continue;
            }
            enemy.getActionEconomy().consumeReaction();

            AttackResult result = attackResolver.resolveAttack(enemy, actor, Combatant.Stats.STRENGTH, RollMode.NORMAL, 1, 6);
            eventPublisher.publish(new AttackResolverEvent(enemy, actor, result, true));

            if (!actor.isAlive()) {
                engine.checkBattleOver();
                arena.removeCombatant(actor);
                return true;
            }

            return true;
        }
        arena.placeCombatant(actor, targetPosition);
        eventPublisher.publish(new CombatantMovedEvent(actor, from, targetPosition));

        return true;

    }

}
