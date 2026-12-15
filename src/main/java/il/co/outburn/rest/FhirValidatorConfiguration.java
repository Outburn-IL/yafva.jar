package il.co.outburn.rest;

import java.util.ArrayList;
import java.util.List;

import org.hl7.fhir.r5.Constants;
import org.hl7.fhir.utilities.VersionUtilities;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties("validator")
public class FhirValidatorConfiguration {

    /**
     * The FHIR version to use for validation. This is a mandatory field.
     */
    @Setter
    String sv;
    public String getSv() {
        if (sv == null || sv.isBlank())
            return "4.0.1";
        return sv;
    }

    public boolean isR4Ver() {
        return VersionUtilities.isR4Ver(sv);
    }
    public boolean isR5Ver() {
        return VersionUtilities.isR5Ver(sv);
    }

    /**
     * The IGs to load for validation. This is an optional field.
     */
    @Getter
    List<String> ig = new ArrayList<>();
    public void setIg(List<String> value) {
        ig = value;
    }

    /**
     * Value of {@link #thoVersion} and {@link #extensionsVersion} that selects the version
     * the official validator CLI uses. Same effect as no value.
     */
    public static final String DEFAULT_PACKAGE_VERSION = "default";

    /**
     * Value of {@link #thoVersion} and {@link #extensionsVersion} that stops the package from loading.
     */
    public static final String NO_PACKAGE_VERSION = "none";

    /**
     * Version of the HL7 Terminology package (hl7.terminology.r3/r4/r5, as the FHIR version needs)
     * to load. No value or "default": the version that the validator CLI uses. "none": not loaded.
     */
    @Setter
    String thoVersion;
    public String getThoVersion() {
        return resolvePackageVersion(thoVersion, Constants.THO_WORKING_VERSION);
    }

    /**
     * Version of the FHIR Extensions package (hl7.fhir.uv.extensions.r3/r4/r5, as the FHIR version needs)
     * to load. No value or "default": the version that the validator CLI uses. "none": not loaded.
     */
    @Setter
    String extensionsVersion;
    public String getExtensionsVersion() {
        return resolvePackageVersion(extensionsVersion, Constants.EXTENSIONS_WORKING_VERSION);
    }

    static String resolvePackageVersion(String value, String defaultVersion) {
        if (value == null || value.isBlank() || DEFAULT_PACKAGE_VERSION.equalsIgnoreCase(value.trim()))
            return defaultVersion;
        if (NO_PACKAGE_VERSION.equalsIgnoreCase(value.trim()))
            return null;
        return value.trim();
    }

    /**
     * The terminology server URL to use for validation. This is an optional field.
     */
    @Setter
    String txServer;
    public String getTxServer() {
        if (txServer == null || txServer.isBlank())
            return null;
        return txServer;
    }

    /**
     * The terminology server log file to use for validation. This is an optional field.
     */
    @Setter
    String txLog;
    public String getTxLog() {
        if (txLog == null || txLog.isBlank())
            return null;
        return txLog;
    }

    /**
     * The path to the settings file for FHIR settings. This is an optional field.
     */
    @Setter
    String settingsFilePath;
    public String getSettingsFilePath() {
        if (settingsFilePath == null || settingsFilePath.isBlank())
            return null;
        return settingsFilePath;
    }

    /**
     * Removes OperationOutcome text from the validation result. This is an optional field.
     */
    @Getter
    @Setter
    Boolean removeText = false;

    /**
     * Allow all unknown extensions. By default, unknown extensions are prohibited.
     */
    @Getter
    @Setter
    Boolean anyExtensionsAllowed = false;

    /**
     * Extension domains to allow. This allows extensions from specified domains.
     * Extensions from specified domains are allowed by matching the URL for the extension.
     */
    @Getter
    @Setter
    List<String> extensionDomains = new ArrayList<>();

    /**
     * When an unknown code system is encountered, determines whether this causes an error or warning.
     * By default, unknown code systems cause warnings.
     */
    @Getter
    @Setter
    Boolean unknownCodeSystemsCauseErrors = false;

    /**
     * Allow URLs from example.org. By default, references to example.org are marked as errors.
     */
    @Getter
    @Setter
    Boolean allowExampleUrls = false;

    /**
     * When the validator encounters a coding or CodeableConcept where the display
     * value isn't consistent with the display(s) defined by the code systems, this controls
     * whether it's treated as an error or warning. By default, wrong display names are errors.
     */
    @Getter
    @Setter
    Boolean displayWarnings = false;

    /**
     * Control whether the FHIRPath for invariants is included in the message.
     * By default, FHIR Path is omitted for easier end-user consumption.
     */
    @Getter
    @Setter
    Boolean wantInvariantInMessage = false;

    /**
     * Set the minimum level for validation messages. Valid values: hints, warnings, errors.
     * Default is hints (report all hints, warnings and errors).
     */
    @Getter
    @Setter
    String level = "warnings";

    /**
     * When verbose is set, the validator will create hints against the resources
     * to explain which profiles it has validated the resource against, and why.
     */
    @Getter
    @Setter
    Boolean verbose = false;

    /**
     * When show-times is set, the validator will produce a line in the output
     * summarizing how long some internal processes took.
     */
    @Getter
    @Setter
    Boolean showTimes = false;

    /**
     * Controls how best practice rules are handled. Best practice rules are constraints
     * in the specification that are warnings but marked as 'best practice'. These are 
     * typically rules that the committees believe should be followed, but cannot be due 
     * to legacy data constraints.
     * Valid values: hint, warning, error, ignore. Default is warning.
     */
    @Getter
    @Setter
    String bestPracticeLevel = "warning";

    /**
     * Returns the core package for the specified FHIR version.
     */
    public String getCorePackage() {
        var fhirVersion = sv;
        if (fhirVersion == null || fhirVersion.isBlank())
            fhirVersion = "4.0.1";
        var corePackage = VersionUtilities.packageForVersion(fhirVersion) + "#" + VersionUtilities.getCurrentVersion(fhirVersion);

        return corePackage;
    }

    /**
     * Returns all properties of the configuration.
     */
    public List<String> getAllProperties() {
        return List.of(
            "FHIR Version: " + getSv(),
            "Implementation Guides: " + ig,
            "HL7 Terminology (THO) Version: " + getThoVersion(),
            "FHIR Extensions Package Version: " + getExtensionsVersion(),
            "Terminology Server URL: " + getTxServer(),
            "Terminology Server Log: " + getTxLog(),
            "Settings File Path: " + getSettingsFilePath(),
            "Remove OperationOutcome Text: " + removeText,
            "Allow Any Extensions: " + anyExtensionsAllowed,
            "Allowed Extension Domains: " + extensionDomains,
            "Unknown Code Systems Cause Errors: " + unknownCodeSystemsCauseErrors,
            "Allow Example URLs: " + allowExampleUrls,
            "Display Warnings Instead of Errors: " + displayWarnings,
            "Include FHIRPath in Invariant Messages: " + wantInvariantInMessage,
            "Validation Level: " + level,
            "Best Practice Level: " + bestPracticeLevel,
            "Verbose Output: " + verbose,
            "Show Processing Times: " + showTimes
        );
    }
}
