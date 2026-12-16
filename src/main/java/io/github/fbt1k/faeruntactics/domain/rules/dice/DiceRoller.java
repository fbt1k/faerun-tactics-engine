package io.github.fbt1k.faeruntactics.domain.rules.dice;

public interface  DiceRoller {
    int roll(int sides);
    int roll(int count, int sides);
    int rollD20(RollMode mode);
}
