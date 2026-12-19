package io.github.fbt1k.faeruntactics.application.command;

import java.util.Objects;

import io.github.fbt1k.faeruntactics.application.engine.BattleState;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;


public class EndTurnCommandHandler {
  
    private final CombatEngine engine;

    public EndTurnCommandHandler(CombatEngine engine) {
        this.engine = engine;
    }

    public boolean  handle(EndTurnCommand command){
        

        if (engine.getState() != BattleState.AWATING_INPUT 
            || !Objects.equals(engine.getCurrentCombatant(), command.actor())){
            return false;
        }
        
        engine.endTurn();
        return true;

    }

    
    
}
