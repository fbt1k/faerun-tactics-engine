package io.github.fbt1k.faeruntactics.application.ai;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.application.command.AttackCommand;
import io.github.fbt1k.faeruntactics.application.command.AttackCommandHandler;
import io.github.fbt1k.faeruntactics.application.command.EndTurnCommand;
import io.github.fbt1k.faeruntactics.application.command.EndTurnCommandHandler;
import io.github.fbt1k.faeruntactics.application.command.MoveCommand;
import io.github.fbt1k.faeruntactics.application.command.MoveCommandHandler;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.grid.Position;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public final class EnemyAiController {

    private final BattleArena arena;
    private final MoveCommandHandler moveHandler;
    private final AttackCommandHandler attackHandler;
    private final EndTurnCommandHandler endTurnHandler;

    public EnemyAiController(
            BattleArena arena,
            MoveCommandHandler moveHandler,
            AttackCommandHandler attackHandler,
            EndTurnCommandHandler endTurnHandler
    ) {
        this.arena = arena;
        this.moveHandler = moveHandler;
        this.attackHandler = attackHandler;
        this.endTurnHandler = endTurnHandler;
    }

    public void executeTurn(Combatant aiActor) {
        Optional<Position> aiPosOpt = arena.getPosition(aiActor);
        if (aiPosOpt.isEmpty() || !aiActor.isAlive()) {
            endTurnHandler.handle(new EndTurnCommand(aiActor));
            return;
        }

        Position currentPos = aiPosOpt.get();

        Combatant target = findNearestEnemy(aiActor, currentPos);
        if (target == null) {
            endTurnHandler.handle(new EndTurnCommand(aiActor));
            return;
        }

        Optional<Position> targetPosOpt = arena.getPosition(target);
        if (targetPosOpt.isEmpty()) {
            endTurnHandler.handle(new EndTurnCommand(aiActor));
            return;
        }
        Position targetPos = targetPosOpt.get();

        while (aiActor.isAlive()
                && currentPos.distanceTo(targetPos) > 1
                && aiActor.getActionEconomy().getRemainingMovement() > 0) {

            Position nextStep = findBestStepTowards(currentPos, targetPos);
            if (nextStep == null) {
                break; // Зажаты, идти некуда
            }

            boolean moved = moveHandler.handle(new MoveCommand(aiActor, nextStep));
            if (!moved) {
                break; // Не хватило скорости на клетку (например, грязь)
            }

            currentPos = nextStep;
        }

        if (aiActor.isAlive()
                && target.isAlive()
                && currentPos.distanceTo(targetPos) <= 1
                && aiActor.getActionEconomy().hasMainAction()) {
            attackHandler.handle(new AttackCommand(aiActor, target));
        }

        endTurnHandler.handle(new EndTurnCommand(aiActor));
    }

    private Combatant findNearestEnemy(Combatant aiActor, Position aiPos) {
        return arena.getAllPosition().entrySet().stream()
                .filter(entry -> entry.getKey().isAlive() && entry.getKey().getTeam() != aiActor.getTeam())
                .min(Comparator.comparingInt(entry -> aiPos.distanceTo(entry.getValue())))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private Position findBestStepTowards(Position currentPos, Position targetPos) {
        Position bestStep = null;
        int minDistance = currentPos.distanceTo(targetPos);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }

                Position neighbor = new Position(currentPos.x() + dx, currentPos.y() + dy);
                if (!arena.isWalkable(neighbor)) {
                    continue;
                }

                int distance = neighbor.distanceTo(targetPos);
                if (distance < minDistance) {
                    minDistance = distance;
                    bestStep = neighbor;
                }
            }
        }

        return bestStep;
    }
}
