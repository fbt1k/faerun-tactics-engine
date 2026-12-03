package io.github.fbt1k.faeruntactics.domain.rules.dice;

import java.util.concurrent.ThreadLocalRandom;
public final class RandomDiceRoller implements DiceRoller {

    @Override
    public int roll(int sides) {
        if(sides < 1) {
            throw new IllegalArgumentException("dice must have at least 1 side");
        }
        return ThreadLocalRandom.current().nextInt(1, sides + 1);
    }

    @Override
    public int roll(int count, int sides) {
        if(count < 0) {
            throw new IllegalArgumentException("count must be a non-negative integer");
        }
        int total = 0;
        for(int i = 0; i < count; i++) {
            total += roll(sides);
        }
        return total;
    }

    @Override
    public int rollD20(RollMode mode) {
    int firstRoll = roll(20);
    if (mode == RollMode.NORMAL) {
        return firstRoll;
    }
    
    int secondRoll = roll(20);
    return mode == RollMode.ADVANTAGE 
        ? Math.max(firstRoll, secondRoll) 
        : Math.min(firstRoll, secondRoll);
    }
}