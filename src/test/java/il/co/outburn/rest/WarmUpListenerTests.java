package il.co.outburn.rest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultBootstrapContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.mock.env.MockEnvironment;

class WarmUpListenerTests {

    @Test
    void apply_warmUpTrue_disablesWebServer() {
        var environment = new MockEnvironment().withProperty(WarmUpListener.WARM_UP_PROPERTY, "true");

        WarmUpListener.apply(environment);

        assertEquals("none", environment.getProperty("spring.main.web-application-type"));
    }

    @Test
    void apply_warmUpTrue_overridesExplicitWebApplicationType() {
        var environment = new MockEnvironment()
                .withProperty(WarmUpListener.WARM_UP_PROPERTY, "true")
                .withProperty("spring.main.web-application-type", "servlet");

        WarmUpListener.apply(environment);

        assertEquals("none", environment.getProperty("spring.main.web-application-type"));
    }

    @Test
    void apply_warmUpFalse_keepsEnvironmentUnchanged() {
        var environment = new MockEnvironment().withProperty(WarmUpListener.WARM_UP_PROPERTY, "false");

        WarmUpListener.apply(environment);

        assertNull(environment.getProperty("spring.main.web-application-type"));
        assertFalse(environment.getPropertySources().contains(WarmUpListener.PROPERTY_SOURCE_NAME));
    }

    @Test
    void onApplicationEvent_warmUpTrue_marksListenerActive() {
        var listener = new WarmUpListener();
        var environment = new MockEnvironment().withProperty(WarmUpListener.WARM_UP_PROPERTY, "true");

        listener.onApplicationEvent(environmentPreparedEvent(environment));

        assertTrue(listener.isActive());
        assertEquals("none", environment.getProperty("spring.main.web-application-type"));
    }

    @Test
    void onApplicationEvent_warmUpMissing_leavesListenerInactive() {
        var listener = new WarmUpListener();

        listener.onApplicationEvent(environmentPreparedEvent(new MockEnvironment()));

        assertFalse(listener.isActive());
    }

    private static ApplicationEnvironmentPreparedEvent environmentPreparedEvent(MockEnvironment environment) {
        return new ApplicationEnvironmentPreparedEvent(new DefaultBootstrapContext(),
                new SpringApplication(FhirValidatorApplication.class), new String[0], environment);
    }

    @Test
    void apply_warmUpMissing_keepsEnvironmentUnchanged() {
        var environment = new MockEnvironment();

        WarmUpListener.apply(environment);

        assertFalse(WarmUpListener.isWarmUp(environment));
        assertFalse(environment.getPropertySources().contains(WarmUpListener.PROPERTY_SOURCE_NAME));
    }
}
