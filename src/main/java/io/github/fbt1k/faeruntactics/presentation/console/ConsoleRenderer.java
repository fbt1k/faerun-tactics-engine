package io.github.fbt1k.faeruntactics.presentation.console;

import java.io.IOException;
import java.util.List;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.TextColor.ANSI;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import io.github.fbt1k.faeruntactics.application.port.BattleViewDTO;
import io.github.fbt1k.faeruntactics.application.port.BattleViewDTO.Cost;
import io.github.fbt1k.faeruntactics.application.port.BattleViewDTO.Fighter;

public final class ConsoleRenderer {
    public static final int WIDTH = 100, HEIGHT = 35;
    private static final String[] SOON = {
        " ████   ████    ████   █   █",
        "█      █    █  █    █  ██  █",
        " ███   █    █  █    █  █ █ █",
        "    █  █    █  █    █  █  ██",
        "████    ████    ████   █   █"};
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V"};
    private TextGraphics g;

    public void render(Screen screen, BattleViewDTO v, UIState ui) throws IOException {
        screen.doResizeIfNecessary();
        screen.clear();
        g = screen.newTextGraphics();

        List<Fighter> enemies = v.fighters().stream().filter(f -> f.enemy() && f.hp() > 0).toList();
        if (!enemies.isEmpty()) ui.target = Math.floorMod(ui.target, enemies.size());
        Fighter target = enemies.isEmpty() ? null : enemies.get(ui.target);
        Fighter active = v.fighters().get(v.activeIndex());
        
        Fighter player = !active.enemy() ? active
                : v.fighters().stream().filter(f -> !f.enemy()).findFirst().orElse(active);

        header(v);
        if (ui.mode == UIState.Mode.PORTRAIT_MODE) {
            box(0, 3, 64, 18, "Target [Tab]");
            for (int i = 0; i < SOON.length; i++) put(4, 9 + i, SOON[i], ANSI.YELLOW_BRIGHT);
            for (int y = 4; y < 20; y++) put(37, y, "│", ANSI.BLACK_BRIGHT);
            stats(target, 40);
            box(64, 3, 36, 18, "Minimap [M]");
            map(v, ui.mini, player, target, 66, 4, 8, 8);
            put(67, 19, "▲ You  ☠ Enemy  # Wall  . Floor", ANSI.WHITE);
        } else {
            box(0, 3, 64, 18, "Map [M]");
            map(v, ui.big, player, target, 1, 4, 19, 14);
            box(64, 3, 36, 18, "Target [Tab]");
            stats(target, 67);
        }
        log(v.log());
        hud(v, player);
        screen.refresh();
    }

    private void put(int x, int y, String s, TextColor color) {
        g.setForegroundColor(color);
        g.putString(x, y, s);
    }

    private void box(int x, int y, int w, int h, String title) {
        String line = "─".repeat(w - 2);
        put(x, y, "┌" + line + "┐", ANSI.BLACK_BRIGHT);
        for (int i = 1; i < h - 1; i++) {
            put(x, y + i, "│", ANSI.BLACK_BRIGHT);
            put(x + w - 1, y + i, "│", ANSI.BLACK_BRIGHT);
        }
        put(x, y + h - 1, "└" + line + "┘", ANSI.BLACK_BRIGHT);
        if (!title.isEmpty()) put(x + 2, y, " " + title + " ", ANSI.WHITE);
    }

    private void header(BattleViewDTO v) {
        box(0, 0, WIDTH, 3, "");
        put(2, 1, "[ Fight ]", ANSI.GREEN_BRIGHT);
        put(13, 1, "[ Map ]  [ Character ]  [ Journal ]", ANSI.BLACK_BRIGHT);
        int x = 50;
        for (int i = 0; i < v.fighters().size() && x < 80; i++) {
            Fighter f = v.fighters().get(i);
            String icon = f.enemy() ? "☠" : "@";
            String s = i == v.activeIndex() ? ">[" + icon + "]" : " " + icon + " ";
            put(x, 1, s, f.hp() == 0 ? ANSI.BLACK_BRIGHT : f.enemy() ? ANSI.RED_BRIGHT : ANSI.GREEN_BRIGHT);
            x += s.length() + 1;
        }
        put(86, 1, "Round: " + v.round(), ANSI.WHITE);
    }

    private void stats(Fighter t, int x) {
        if (t == null) {
            put(x, 6, "No enemies", ANSI.BLACK_BRIGHT);
            return;
        }
        put(x, 6, t.name(), ANSI.WHITE);
        put(x, 8, "HP: " + t.hp() + " / " + t.maxHp(), ANSI.WHITE);
        put(x, 9, bar(t.hp(), t.maxHp()), ANSI.GREEN_BRIGHT);
        put(x, 10, "AC: " + t.ac(), ANSI.WHITE);
        put(x, 12, "Threat: " + t.threat(), ANSI.YELLOW_BRIGHT);
        put(x, 13, "Coords: (" + t.x() + ", " + t.y() + ")", ANSI.WHITE);
        put(x, 14, "Dist: " + t.distance(), ANSI.WHITE);
        put(x, 16, "Conditions: " + (t.conditions().isEmpty() ? "None" : ""), ANSI.WHITE);
        for (int i = 0; i < Math.min(3, t.conditions().size()); i++)
            put(x + 2, 17 + i, t.conditions().get(i), ANSI.WHITE);
    }

    private static String bar(int value, int max) {
        int n = max <= 0 ? 0 : (Math.max(0, Math.min(value, max)) * 10 + max - 1) / max;
        return "█".repeat(n) + "░".repeat(10 - n);
    }

    private void map(BattleViewDTO v, UIState.Camera cam, Fighter player, Fighter target,
                     int left, int top, int viewW, int viewH) {
        int mapH = v.map().size();
        int mapW = v.map().stream().mapToInt(String::length).max().orElse(0);
        cam.follow(player.x(), player.y(), viewW, viewH, mapW, mapH);
        for (int col = 0; col < Math.min(viewW, mapW); col++)
            put(left + 4 + col * 3, top, String.format("%3d", cam.x + col), ANSI.CYAN_BRIGHT);
        for (int row = 0; row < Math.min(viewH, mapH); row++) {
            int y = cam.y + row;
            put(left, top + 1 + row, String.format("%3d│", y), ANSI.CYAN_BRIGHT);
            String line = v.map().get(y);
            for (int col = 0; col < viewW && cam.x + col < line.length(); col++) {
                char t = line.charAt(cam.x + col);
                put(left + 6 + col * 3, top + 1 + row, String.valueOf(t),
                        t == '#' ? ANSI.WHITE : ANSI.BLACK_BRIGHT);
            }
        }
        for (Fighter f : v.fighters()) {
            int col = f.x() - cam.x, row = f.y() - cam.y;
            if (f.hp() == 0 || col < 0 || col >= viewW || row < 0 || row >= viewH) continue;
            if (f.enemy() && v.map().get(f.y()).charAt(f.x()) == ' ') continue;
            String icon = f.enemy() ? "☠" : f == player ? "▲" : "@";
            if (f == target) g.enableModifiers(SGR.REVERSE);
            put(left + 6 + col * 3, top + 1 + row, icon, f.enemy() ? ANSI.RED_BRIGHT : ANSI.GREEN_BRIGHT);
            g.disableModifiers(SGR.REVERSE);
        }
    }

    private void log(List<String> log) {
        box(0, 21, WIDTH, 7, "Combat Log");
        List<String> last = log.subList(Math.max(0, log.size() - 5), log.size());
        for (int i = 0; i < last.size(); i++) {
            String s = last.get(i);
            put(2, 22 + i, s.substring(0, Math.min(s.length(), WIDTH - 4)), ANSI.WHITE);
        }
    }

    private void hud(BattleViewDTO v, Fighter p) {
        box(0, 28, WIDTH, 7, "");
        put(0, 31, "├" + "─".repeat(WIDTH - 2) + "┤", ANSI.BLACK_BRIGHT);
        put(3, 29, "HP: " + p.hp() + "/" + p.maxHp(), ANSI.GREEN_BRIGHT);
        put(15, 29, "MA: " + icon(Cost.MAIN, p.mainAction()), ANSI.GREEN_BRIGHT);
        put(23, 29, "BA: " + icon(Cost.BONUS, p.bonusAction()), ANSI.YELLOW_BRIGHT);
        put(31, 29, "Move: " + p.movement(), ANSI.WHITE);
        int x = 43;
        for (int i = 0; i < Math.min(ROMAN.length, p.slots().size()); i++) {
            var s = p.slots().get(i);
            String text = ROMAN[i] + ": " + "■".repeat(s.free()) + "□".repeat(s.total() - s.free());
            put(x, 29, text, ANSI.CYAN_BRIGHT);
            x += text.length() + 3;
        }
        x = 3;
        for (var a : v.actions()) {
            String text = "[" + a.key() + "] " + a.label() + " " + icon(a.cost(), a.available());
            put(x, 32, text, a.available() ? ANSI.WHITE : ANSI.BLACK_BRIGHT);
            x += text.length() + 4;
        }
        put(3, 33, "M: map / portrait    Tab: next target", ANSI.BLACK_BRIGHT);
    }


    private static String icon(Cost cost, boolean available) {
        return switch (cost) {
            case MAIN -> available ? "●" : "○";
            case BONUS -> available ? "▲" : "△";
            case FREE -> available ? "■" : "□";
        };
    }
}
