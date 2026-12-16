package name.matco.hotspot.api;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AppConfigurationTest {

	private static final Map<String, String> ENVIRONMENT = Map.of(
		"DB_HOST", "database.example.com",
		"DB_PORT", "3307",
		"DB_NAME", "production",
		"DB_USER", "app",
		"DB_PASSWORD", "deployment-secret"
	);

	@Test
	void loadsBundledDefaults() {
		final Properties properties = AppConfiguration.load(Map.of(), new Properties());

		assertEquals("localhost", properties.getProperty("db.host"));
		assertEquals("3306", properties.getProperty("db.port"));
		assertEquals("hotspot", properties.getProperty("db.name"));
		assertEquals("root", properties.getProperty("db.user"));
		assertEquals("root", properties.getProperty("db.password"));
	}

	@Test
	void environmentOverridesEachDatabaseDefault() {
		final Properties properties = AppConfiguration.load(ENVIRONMENT, new Properties());

		assertEquals("database.example.com", properties.getProperty("db.host"));
		assertEquals("3307", properties.getProperty("db.port"));
		assertEquals("production", properties.getProperty("db.name"));
		assertEquals("app", properties.getProperty("db.user"));
		assertEquals("deployment-secret", properties.getProperty("db.password"));
	}

	@Test
	void derivesEnvironmentNamesForAllDeclaredProperties() {
		final Properties defaults = AppConfiguration.load(Map.of(), new Properties());
		final Map<String, String> environment = new HashMap<>();
		for(final String property : defaults.stringPropertyNames()) {
			environment.put(property.toUpperCase(Locale.ROOT).replace('.', '_'), "override-" + property);
		}

		final Properties properties = AppConfiguration.load(environment, new Properties());
		for(final String property : defaults.stringPropertyNames()) {
			assertEquals("override-" + property, properties.getProperty(property));
		}
	}

	@Test
	void absentEnvironmentVariablesRetainDefaults() {
		final Properties properties = AppConfiguration.load(Map.of("DB_HOST", "remote"), new Properties());

		assertEquals("remote", properties.getProperty("db.host"));
		assertEquals("3306", properties.getProperty("db.port"));
		assertEquals("root", properties.getProperty("db.password"));
	}

	@Test
	void systemPropertiesOverrideEnvironmentAndDefaults() {
		final Properties systemProperties = new Properties();
		for(final String property : new String[] {"db.host", "db.port", "db.name", "db.user", "db.password"}) {
			systemProperties.setProperty(property, "system-value");
		}
		systemProperties.setProperty("custom.property", "custom-value");

		final Properties properties = AppConfiguration.load(ENVIRONMENT, systemProperties);
		for(final String property : systemProperties.stringPropertyNames()) {
			assertEquals(systemProperties.getProperty(property), properties.getProperty(property));
		}
		assertEquals("system-value", AppConfiguration.load(Map.of(), systemProperties).getProperty("db.host"));
	}

	@Test
	void preservesExplicitlyEmptyValues() {
		assertEquals("", AppConfiguration.load(Map.of("DB_PASSWORD", ""), new Properties()).getProperty("db.password"));

		final Properties systemProperties = new Properties();
		systemProperties.setProperty("db.password", "");
		assertEquals("", AppConfiguration.load(ENVIRONMENT, systemProperties).getProperty("db.password"));
	}

	@Test
	void ignoresUnrelatedEnvironmentVariables() {
		final Properties properties = AppConfiguration.load(Map.of("PATH", "/bin", "DB_UNKNOWN", "value"), new Properties());

		assertFalse(properties.containsKey("PATH"));
		assertFalse(properties.containsKey("DB_UNKNOWN"));
		assertFalse(properties.containsKey("db.unknown"));
		assertFalse(properties.containsKey("path"));
		assertEquals("localhost", properties.getProperty("db.host"));
	}

	@Test
	void loadsIndependentConfigurationSnapshots() {
		final Properties systemProperties = new Properties();
		systemProperties.setProperty("db.user", "original");
		final Properties first = AppConfiguration.load(ENVIRONMENT, systemProperties);
		first.setProperty("db.user", "modified");

		assertEquals("original", systemProperties.getProperty("db.user"));
		assertEquals("root", AppConfiguration.load(Map.of(), new Properties()).getProperty("db.user"));
	}
}
