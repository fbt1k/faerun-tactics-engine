package io.github.fbt1k.faeruntactics.application.engine;

import java.util.Comparator;
import java.util.List;

import io.github.fbt1k.faeruntactics.application.port.EventPublisher;
import io.github.fbt1k.faeruntactics.domain.event.TurnStartedEvent;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.model.Combatant;
import io.github.fbt1k.faeruntactics.domain.model.Combatant.Stats;
import io.github.fbt1k.faeruntactics.domain.model.Team;
import io.github.fbt1k.faeruntactics.domain.rules.dice.DiceRoller;

public class CombatEngine {
    
    private final BattleArena arena;
    private BattleState state;
    private final DiceRoller diceRoller;
    private List<InitiativeEntry> turnOrder;
    private int currentTurnIndex;
    private int round;
    private final EventPublisher eventPublisher;

    public CombatEngine(DiceRoller diceRoller, BattleArena arena, EventPublisher eventPublisher){
        this.arena = arena;
        this.diceRoller = diceRoller;
        this.state = BattleState.INITIATIVE_ROLL;
        this.currentTurnIndex = 0;
        this.round = 1;
        this.eventPublisher = eventPublisher;
    }

    public void startBattle(){
        this.turnOrder = arena.getAllPosition().keySet().stream()
            .map(combatant -> new InitiativeEntry(
            combatant,
            diceRoller.roll(8) + combatant.getModifier(Stats.DEXTERITY)
            ))
            .sorted(Comparator.comparingInt(InitiativeEntry::initiative).reversed())
            .toList();
        startTurn();
    }

    public void startTurn(){
       Combatant combatant = turnOrder.get(currentTurnIndex).combatant();
        if(!combatant.isAlive()){
            endTurn();
            return;
        }
        combatant.getActionEconomy().resetForNewTurn(combatant.getSpeed());
        state = BattleState.AWAITING_INPUT;
        eventPublisher.publish(new TurnStartedEvent(combatant, round));
    }

    public void endTurn(){
        currentTurnIndex++;
        if (currentTurnIndex >= turnOrder.size()){
            currentTurnIndex = 0;
            round++;
        }
        if (isBattleOver()) {
        this.state = BattleState.BATTLE_OVER;
        } else {
            startTurn();
        }
    }

    public void checkBattleOver() {
        this.state = isBattleOver() ? BattleState.BATTLE_OVER : this.state;
    }


    public Combatant getCurrentCombatant(){
        if (turnOrder == null || turnOrder.isEmpty()){
            return null;
        }
        return  turnOrder.get(currentTurnIndex).combatant();
    }

    public BattleState getState() {return state;}
    public int getRound() {return round;}
    public List<InitiativeEntry> getTurnOrder() { 
        return turnOrder == null ? List.of() : List.copyOf(turnOrder);
    }

    private boolean  isBattleOver(){
       return !hasAliveMembers(Team.PLAYER) || !hasAliveMembers(Team.ENEMY);
    }

    private Boolean hasAliveMembers(Team team){
        return turnOrder.stream()
            .anyMatch(entry -> entry.combatant().getTeam() == team && entry.combatant().isAlive());
    }
}
