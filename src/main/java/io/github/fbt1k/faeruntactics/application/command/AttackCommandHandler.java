package io.github.fbt1k.faeruntactics.application.command;

import java.util.Objects;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.application.engine.BattleState;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;
import io.github.fbt1k.faeruntactics.application.port.EventPublisher;
import io.github.fbt1k.faeruntactics.domain.event.ActionRejectedEvent;
import io.github.fbt1k.faeruntactics.domain.event.AttackResolverEvent;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResolver;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResult;
import io.github.fbt1k.faeruntactics.domain.rules.dice.RollMode;

public class AttackCommandHandler {
    private final CombatEngine engine;
    private final BattleArena arena;
    private final AttackResolver attackResolver;
    private final EventPublisher eventPublisher;

    public AttackCommandHandler(CombatEngine engine, BattleArena arena, AttackResolver attackResolver, EventPublisher eventPublisher){
        this.engine = engine;
        this.arena = arena;
        this.attackResolver = attackResolver;
        this.eventPublisher = eventPublisher;
    }
    
    public Optional<AttackResult> handle(AttackCommand command){
        Combatant attacker = command.attacker();
        Combatant target  = command.target();

        if (engine.getState() != BattleState.AWAITING_INPUT
                || !Objects.equals(engine.getCurrentCombatant(), attacker)) {
            return rejectAttack(attacker, "It is not your turn");
        }
        if (!attacker.isAlive()) {
            return rejectAttack(attacker, "You are dead");
        }
        if (!target.isAlive()) {
            return rejectAttack(attacker, "The target is dead");
        }
        if (attacker.equals(target)) {
            return rejectAttack(attacker, "You cannot attack yourself");
        }
        if (!isInRange(attacker, target)) {
            return rejectAttack(attacker, "The target is out of range");
        }
        if (!attacker.getActionEconomy().hasMainAction()) {
            return rejectAttack(attacker, "Not enough action");
        }

        
        attacker.getActionEconomy().consumeMainAction();
        AttackResult result = attackResolver.resolveAttack(attacker, target, Combatant.Stats.STRENGTH, RollMode.NORMAL, 1, 6);
        eventPublisher.publish(new AttackResolverEvent(attacker, target, result, false));

        return Optional.of(result);

    }

    private Optional<AttackResult> rejectAttack(Combatant attacker, String reason) {
        eventPublisher.publish(new ActionRejectedEvent(attacker, reason));
        return Optional.empty();
    }

    private boolean  isInRange(Combatant attacker, Combatant target){
        Optional<Position> attackerPos = arena.getPosition(attacker);
        Optional<Position> targetPos = arena.getPosition(target);

        if (attackerPos.isEmpty() || targetPos.isEmpty()) {
            return false;
        }

        return attackerPos.get().distanceTo(targetPos.get()) <= 1;

    }

    public void checkBattleOver() {
        engine.checkBattleOver();
    }


}
