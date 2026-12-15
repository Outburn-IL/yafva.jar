package il.co.outburn.rest;

import java.util.Map;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Warm-up mode ({@code validator.warm-up=true}): start without a web server, so that a
 * warm-up run (for example in a Docker build) does not bind a port. The application exits
 * after the default ValidationEngine has loaded all packages into the local package cache.
 */
public class WarmUpListener implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    public static final String WARM_UP_PROPERTY = "validator.warm-up";
    static final String PROPERTY_SOURCE_NAME = "yafvaWarmUp";

    private volatile boolean active;

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        active = isWarmUp(event.getEnvironment());
        apply(event.getEnvironment());
    }

    /**
     * True when the environment that started the application has warm-up mode on.
     * Known before the application context is created, so it is valid also if startup fails.
     */
    public boolean isActive() {
        return active;
    }

    static void apply(ConfigurableEnvironment environment) {
        if (!isWarmUp(environment)) return;
        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME,
                Map.of("spring.main.web-application-type", "none")));
    }

    static boolean isWarmUp(ConfigurableEnvironment environment) {
        return environment.getProperty(WARM_UP_PROPERTY, Boolean.class, false);
    }
}
