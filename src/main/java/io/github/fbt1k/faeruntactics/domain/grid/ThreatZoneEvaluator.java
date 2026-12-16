package io.github.fbt1k.faeruntactics.domain.grid;
/**
 * 
 * ThreatZoneEvaluator 
 * Squares that are under the threat of a melee engagement. 
 * If a combatant leaves such a square without the "Withdrawal" status, 
 * a prompt for an attack of opportunity is generated.
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;

public final  class ThreatZoneEvaluator {
    
    public List<Combatant> getOpportinityAttackers(
        BattleArena arena,
        Combatant movingCombatant,
        Position from,
        Position to
    ){
        List<Combatant> attackers = new ArrayList<>();
        for (Map.Entry<Combatant, Position> entry : arena.getAllPosition().entrySet()){
            Combatant other = entry.getKey();
            Position otherPos = entry.getValue();

            if (other.equals(movingCombatant) || !other.isAlive()){
                continue;
            }

            if (!other.getActionEconomy().hasReaction()){
                continue;
            }

            boolean wasInReach = from.distanceTo(otherPos) <=1;
            boolean isOutOfReach = to.distanceTo(otherPos) > 1;

            if(wasInReach && isOutOfReach){
                attackers.add(other);
            }
        }
        return  attackers;
    }
}
