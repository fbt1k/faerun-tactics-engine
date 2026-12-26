package io.github.fbt1k.faeruntactics.domain.grid;

public record Position(int x, int y) {

    
    public int distanceTo(Position other){
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        return Math.max(dx, dy);
    }

    public Direction directionTo(Position other) {
        int dx = other.x - this.x;
        int dy = other.y - this.y;
        return Direction.fromDelta(dx, dy);
    }

}
