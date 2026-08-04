package dev.matswuuu.sprukkit.wada.board.configuration;

import dev.matswuuu.sprukkit.wada.board.*;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@AutoConfiguration
public class BoardConfiguration {

    @Bean
    @ConditionalOnMissingBean(BoardContentProvider.class)
    public BoardContentProvider defaultContentProvider() {
        return _ -> CompletableFuture.completedFuture(List.of());
    }

    @Bean
    @ConditionalOnMissingBean(BoardSelfContentProvider.class)
    public BoardSelfContentProvider defaultSelfContentProvider() {
        return (_, _) -> CompletableFuture.completedFuture(null);
    }

}
