
package io.github.fbt1k.faeruntactics.domain.grid;

public enum Direction {
    NORTH(0, -1, false),
    SOUTH(0, 1, false),
    EAST(1, 0, false),
    WEST(-1, 0, false),

    NORTH_EAST(1, -1, true),
    NORTH_WEST(-1, -1, true),
    SOUTH_EAST(1, 1, true),
    SOUTH_WEST(-1, 1, true);

    private final int dx;
    private final int dy;
    private final boolean diagonal;

    Direction(int dx, int dy, boolean diagonal) {
        this.dx = dx;
        this.dy = dy;
        this.diagonal = diagonal;
    }

    // Получение направления по разнице координат
    public static Direction fromDelta(int dx, int dy) {
        if (dx == 0 && dy == 0) {
            throw new IllegalArgumentException("Delta cannot be zero");
        }

        int signX = Integer.compare(dx, 0);
        int signY = Integer.compare(dy, 0);

        for (Direction direction : values()) {
            if (direction.dx == signX && direction.dy == signY) {
                return direction;
            }
        }

        throw new IllegalArgumentException("Unknown direction");
    }

    // Поворот влево на 45 градусов
    public Direction rotateLeft() {
        return switch (this) {
            case NORTH -> NORTH_WEST;
            case NORTH_WEST -> WEST;
            case WEST -> SOUTH_WEST;
            case SOUTH_WEST -> SOUTH;
            case SOUTH -> SOUTH_EAST;
            case SOUTH_EAST -> EAST;
            case EAST -> NORTH_EAST;
            case NORTH_EAST -> NORTH;
        };
    }

    // Поворот вправо на 45 градусов
    public Direction rotateRight() {
        return switch (this) {
            case NORTH -> NORTH_EAST;
            case NORTH_EAST -> EAST;
            case EAST -> SOUTH_EAST;
            case SOUTH_EAST -> SOUTH;
            case SOUTH -> SOUTH_WEST;
            case SOUTH_WEST -> WEST;
            case WEST -> NORTH_WEST;
            case NORTH_WEST -> NORTH;
        };
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public boolean isDiagonal() {
        return diagonal;
    }
}
