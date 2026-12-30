package io.github.fbt1k.faeruntactics.presentation.console;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;

public final class UIState {
    public enum Mode { PORTRAIT_MODE, MAP_MODE }

    Mode mode = Mode.PORTRAIT_MODE;
    int target;

    static final class Camera {
        int x, y;

        void follow(int px, int py, int viewW, int viewH, int mapW, int mapH) {
            x = axis(x, px, viewW, mapW);
            y = axis(y, py, viewH, mapH);
        }

        private static int axis(int cam, int p, int view, int size) {
            int margin = 2;
            cam = Math.max(p - view + 1 + margin, Math.min(cam, p - margin));
            return Math.max(0, Math.min(cam, size - view));
        }
    }

    final Camera mini = new Camera(), big = new Camera();

    public Mode mode() { return mode; }

    
    public int target() { return target; }

    public boolean handle(KeyStroke key) {
        if (key.getKeyType() == KeyType.Tab) {
            target++;
            return true;
        }
        if (key.getKeyType() == KeyType.Character
                && "mь".indexOf(Character.toLowerCase(key.getCharacter())) >= 0) {
            mode = mode == Mode.PORTRAIT_MODE ? Mode.MAP_MODE : Mode.PORTRAIT_MODE;
            return true;
        }
        return false;
    }
}
