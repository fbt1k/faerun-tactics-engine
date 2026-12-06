package io.github.fbt1k.faeruntactics.domain.grid;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import io.github.fbt1k.faeruntactics.domain.model.Combatant;

/**
 * 
 * BattleArena 
 * 10x10 matrix of grid squares
 * 
 */
public final class BattleArena {

    private final int width;
    private final int height;
    private final TerrainType[][] terrainGrid;
    private final Map<Combatant, Position> combatantPositions = new HashMap<>();

    private BattleArena(int width, int height) {
        if (width < 1 || height < 1 ){
            throw new IllegalArgumentException("Arena dimensions must be positive");
        }

        this.width = width;
        this.height = height;
        this.terrainGrid = new TerrainType[height][width];

    
    
        for (int y = 0; y < height; y++){
            for (int x = 0; x < width; x++){
                terrainGrid[y][x]=TerrainType.FLOOR;
            }
        }
    }

    public boolean isWithinBounds(Position pos){
        return pos.x() >= 0 && pos.x() < width && pos.y() >= 0 && pos.y() < height;
    }

    public void setTerrain(Position pos, TerrainType type) {
        checkBounds(pos);
        terrainGrid[pos.y()][pos.x()] = type;
    }
    

    public TerrainType getTerrain(Position pos){
        checkBounds(pos);
        return terrainGrid[pos.y()][pos.x()];
    }

    public boolean isWalkable(Position pos){
        if (!isWithinBounds(pos)) return false;
        if (!getTerrain(pos).isPassable()) return false;
        return getCombatantAt(pos).isEmpty();
    }
    
    public void placeCombatant(Combatant combatant, Position pos){
        if (!isWalkable(pos)){
            throw new IllegalStateException("Cannot place " + combatant.getName() + " at" + pos);
        }
        combatantPositions.put(combatant, pos);

    }

    public void  removeCombatant(Combatant combatant){
        combatantPositions.remove(combatant);
    }

    public Optional<Position> getPosition(Combatant combatant){
        return Optional.ofNullable(combatantPositions.get(combatant));
    }

    public Optional<Combatant> getCombatantAt(Position pos){
        for (Map.Entry<Combatant, Position> entry : combatantPositions.entrySet()){
            if (entry.getValue().equals(pos)){
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    public Map<Combatant, Position> getAllPosition(){
        return Collections.unmodifiableMap(combatantPositions);

    }
    public int getWidth(){return width;}
    public int getheight(){return height;}

    private void checkBounds(Position pos){
        if (!isWithinBounds(pos)){
            throw new IndexOutOfBoundsException("Position " + pos + " is outside arena " + width + "x" + height);
        }
    }
}
