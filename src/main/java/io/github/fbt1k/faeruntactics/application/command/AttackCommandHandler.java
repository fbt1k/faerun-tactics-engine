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

    if (engine.getState() != BattleState.AWATING_INPUT
            || !Objects.equals(engine.getCurrentCombatant(), attacker)
            || attacker.equals(target)
            || !attacker.isAlive()
            || !target.isAlive()
            || !isInRange(attacker, target)
            || !attacker.getActionEconomy().hasMainAction()) {
        eventPublisher.publish(new ActionRejectedEvent(attacker, "Cannot attack"));
        return Optional.empty();
    }

        
        attacker.getActionEconomy().consumeMainAction();
        AttackResult result = attackResolver.resolveAttack(attacker, target, Combatant.Stats.STRENGTH, RollMode.NORMAL, 1, 6);
        eventPublisher.publish(new AttackResolverEvent(attacker, target, result, false));

        return Optional.of(result);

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
