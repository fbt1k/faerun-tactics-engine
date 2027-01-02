package io.github.fbt1k.faeruntactics.presentation.console;

import java.io.IOException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

@Component
public class ConsoleGameRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws IOException {
        Screen screen = new DefaultTerminalFactory().createScreen();
        try {
            screen.startScreen();
            screen.setCursorPosition(null);
            screen.clear();
            screen.newTextGraphics().putString(
                    2,
                    2,
                    "Lanterna started. Press ESC to exit.");
            screen.refresh();

            while (screen.readInput().getKeyType() != KeyType.Escape) {
                // Keep the terminal screen active until the user exits.
            }
        } finally {
            screen.stopScreen();
        }
    }
}
