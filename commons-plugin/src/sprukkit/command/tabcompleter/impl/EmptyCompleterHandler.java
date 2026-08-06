package dev.matswuuu.sprukkit.command.tabcompleter.impl;

import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import org.springframework.stereotype.Component;

import java.util.List;

@TabCompleter
@Component
public class EmptyCompleterHandler {

    /**
     * Используется, если не задан другой TabCompleter.
     * @return Пустой список.
     */
    @CompleterHandler
    public List<String> complete() {
        return List.of();
    }

}
