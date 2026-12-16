package name.matco.hotspot.api;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

final class AppConfiguration {

	private AppConfiguration() {
	}

	static Properties load(final Map<String, String> environment, final Properties systemProperties) {
		final Properties properties = new Properties();
		try(final var defaults = AppConfiguration.class.getResourceAsStream("/config.properties")) {
			if(defaults == null) {
				throw new IllegalStateException("Application configuration resource /config.properties was not found");
			}
			properties.load(defaults);
		}
		catch(final IOException e) {
			throw new IllegalStateException("Could not load application configuration", e);
		}

		properties.stringPropertyNames().forEach(property -> {
			final String variable = property.toUpperCase(Locale.ROOT).replace('.', '_');
			final String value = environment.get(variable);
			if(value != null) {
				properties.setProperty(property, value);
			}
		});
		properties.putAll(systemProperties);
		return properties;
	}
}
