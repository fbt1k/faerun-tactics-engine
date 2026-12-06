package io.github.fbt1k.faeruntactics.domain.grid;

import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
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
    private final TerrarianType[][] terrainGrid;
    private final Map<Combatant, Position> combatantPositions = new HashMap<>();

    private BattleArena(int width, int height) {
        if (width < 1 || height < 1 ){
            throw new IllegalArgumentException("Arena dimensions must be positive");
        }

        this.width = width;
        this.height = height;
        this.terrainGrid = new TerrarianType[height][width];

    
    
        for (int y = 0; y < height; y++){
            for (int x = 0; x < width; x++){
                terrainGrid[y][x]=TerrarianType.FLOOR;
            }
        }
    }

    public boolean isWithinBounds(Position pos){
        return pos.x() >= 0 && pos.x() < width && pos.y() >= 0 && pos.y() < height;
    }

    public void setTerrarian(Position pos, TerrarianType type) {
        checkBounds(pos);
        terrainGrid[pos.y()][pos.x()] = type;
    }
    
}
