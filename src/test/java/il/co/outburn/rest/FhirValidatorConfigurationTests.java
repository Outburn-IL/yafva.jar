package il.co.outburn.rest;

import static org.junit.jupiter.api.Assertions.*;

import org.hl7.fhir.r5.Constants;
import org.junit.jupiter.api.Test;

class FhirValidatorConfigurationTests {

    @Test
    void thoAndExtensionsVersion_notSet_returnValidatorWorkingVersions() {
        var configuration = new FhirValidatorConfiguration();

        assertEquals(Constants.THO_WORKING_VERSION, configuration.getThoVersion());
        assertEquals(Constants.EXTENSIONS_WORKING_VERSION, configuration.getExtensionsVersion());
    }

    @Test
    void thoAndExtensionsVersion_blank_returnValidatorWorkingVersions() {
        var configuration = new FhirValidatorConfiguration();
        configuration.setThoVersion("  ");
        configuration.setExtensionsVersion("");

        assertEquals(Constants.THO_WORKING_VERSION, configuration.getThoVersion());
        assertEquals(Constants.EXTENSIONS_WORKING_VERSION, configuration.getExtensionsVersion());
    }

    @Test
    void thoAndExtensionsVersion_default_returnValidatorWorkingVersions() {
        var configuration = new FhirValidatorConfiguration();
        configuration.setThoVersion("default");
        configuration.setExtensionsVersion("DEFAULT");

        assertEquals(Constants.THO_WORKING_VERSION, configuration.getThoVersion());
        assertEquals(Constants.EXTENSIONS_WORKING_VERSION, configuration.getExtensionsVersion());
    }

    @Test
    void thoAndExtensionsVersion_none_returnNull() {
        var configuration = new FhirValidatorConfiguration();
        configuration.setThoVersion("none");
        configuration.setExtensionsVersion(" NONE ");

        assertNull(configuration.getThoVersion());
        assertNull(configuration.getExtensionsVersion());
    }

    @Test
    void thoAndExtensionsVersion_explicit_returnTrimmedValue() {
        var configuration = new FhirValidatorConfiguration();
        configuration.setThoVersion(" 6.1.0 ");
        configuration.setExtensionsVersion("5.1.0");

        assertEquals("6.1.0", configuration.getThoVersion());
        assertEquals("5.1.0", configuration.getExtensionsVersion());
    }
}
