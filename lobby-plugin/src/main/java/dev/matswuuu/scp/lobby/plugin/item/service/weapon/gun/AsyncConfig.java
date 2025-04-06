
package dev.matswuuu.scp.lobby.plugin.item.service.weapon.gun;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return asyncUncaughtExceptionHandler();
    }

    @Bean
    public TestAsyncUncaughtExceptionHandler asyncUncaughtExceptionHandler() {
        return new TestAsyncUncaughtExceptionHandler();
    }
}
