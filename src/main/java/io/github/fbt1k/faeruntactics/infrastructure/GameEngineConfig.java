package io.github.fbt1k.faeruntactics.infrastructure;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.fbt1k.faeruntactics.application.command.AttackCommandHandler;
import io.github.fbt1k.faeruntactics.application.engine.CombatEngine;
import io.github.fbt1k.faeruntactics.application.port.EventPublisher;
import io.github.fbt1k.faeruntactics.domain.grid.BattleArena;
import io.github.fbt1k.faeruntactics.domain.rules.AttackResolver;
import io.github.fbt1k.faeruntactics.domain.rules.dice.DiceRoller;
import io.github.fbt1k.faeruntactics.domain.rules.dice.RandomDiceRoller;
import io.github.fbt1k.faeruntactics.presentation.console.ConsoleRenderer;

@Configuration
public class GameEngineConfig {

    @Bean
    public DiceRoller diceRoller() {
        return new RandomDiceRoller();
    }

    @Bean
    public EventPublisher eventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        return applicationEventPublisher::publishEvent;
    }

    @Bean
    public AttackResolver attackResolver(DiceRoller diceRoller) {
        return new AttackResolver(diceRoller);
    }

    @Bean
    public BattleArena battleArena() {
        return new BattleArena(10, 8); // твои размеры арены
    }

    @Bean
    public CombatEngine combatEngine(DiceRoller diceRoller, BattleArena arena, EventPublisher eventPublisher) {
        return new CombatEngine(diceRoller, arena, eventPublisher);
    }

    @Bean
    public AttackCommandHandler attackCommandHandler(
            CombatEngine engine,
            BattleArena arena,
            AttackResolver attackResolver,
            EventPublisher eventPublisher) {
        return new AttackCommandHandler(engine, arena, attackResolver, eventPublisher);
    }

    @Bean
    public ConsoleRenderer consoleRenderer() {
        return new ConsoleRenderer();
    }
}
