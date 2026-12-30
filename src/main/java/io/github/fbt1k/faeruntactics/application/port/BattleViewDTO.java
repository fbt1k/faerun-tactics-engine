package io.github.fbt1k.faeruntactics.application.port;

import java.util.List;

/**
 * Снимок боя для UI. map: строки арены, '#' стена, '.' пол, ' ' не разведано.
 * Всё игровое (дистанция, угроза, доступность действий) считает движок.
 */
public record BattleViewDTO(
        List<String> map, List<Fighter> fighters, int activeIndex, int round,
        List<String> log, List<Action> actions) {

    public record Fighter(
            String name, boolean enemy, int x, int y, int hp, int maxHp, int ac,
            String threat, int distance, List<String> conditions,
            boolean mainAction, boolean bonusAction, int movement, List<Slots> slots) {}

    public record Slots(int free, int total) {}

    public enum Cost { MAIN, BONUS, FREE }

    public record Action(char key, String label, Cost cost, boolean available) {}
}
