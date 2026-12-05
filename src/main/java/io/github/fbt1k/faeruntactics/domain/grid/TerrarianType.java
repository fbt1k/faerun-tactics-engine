package io.github.fbt1k.faeruntactics.domain.grid;

public enum  TerrarianType {
    FLOOR(1, '.', true),
    DIFFICULT(2, '~', true),
    WALL(Integer.MAX_VALUE, '#', false);
   
    private final int movementCost;
    private final char asciiSymbol;
    private final boolean passable;

    TerrarianType(int movementCost, char asciiSybol, boolean passable) {
        this.movementCost = movementCost;
        this.asciiSymbol = asciiSybol;
        this.passable = passable;
    }

    public int getMovementCost(){return movementCost;}
    public char getAsciiSymbol(){return asciiSymbol;}
    public boolean isPassavle(){return passable;}
   
}
