package io.github.fbt1k.faeruntactics.application.port;

import io.github.fbt1k.faeruntactics.domain.event.CombatEvent;


public interface EventPublisher {
    void publish(CombatEvent event);
}
