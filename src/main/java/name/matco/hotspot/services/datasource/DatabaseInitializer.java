package name.matco.hotspot.services.datasource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class DatabaseInitializer {

	private static final Logger LOGGER = LogManager.getLogger(DatabaseInitializer.class);

	private DatabaseInitializer() {
	}

	static void initialize(final Connection connection) throws SQLException, IOException {
		try(final var tables = connection.getMetaData().getTables(
			connection.getCatalog(),
			connection.getSchema(),
			"%", new String[] {"TABLE"}
		)) {
			if(tables.next()) {
				return;
			}
		}

		LOGGER.info("Initializing empty database");
		try(final var script = DatabaseInitializer.class.getResourceAsStream("/create_tables.sql")) {
			if(script == null) {
				throw new IOException("Database schema resource create_tables.sql was not found");
			}
			final String sql = new String(script.readAllBytes(), StandardCharsets.UTF_8);
			try(final var statement = connection.createStatement()) {
				statement.execute(sql);
			}
		}
		LOGGER.info("Database initialized");
	}
}
