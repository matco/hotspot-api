package name.matco.hotspot.services.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseInitializerTest {

	private Connection openConnection() throws SQLException {
		return DriverManager.getConnection("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MYSQL;DATABASE_TO_UPPER=false");
	}

	@Test
	void initializesEmptyDatabase() throws Exception {
		try(final Connection connection = openConnection()) {
			DatabaseInitializer.initialize(connection);
			for(final String table : new String[] {"users", "revoked_token", "stash", "spot", "stash_spot"}) {
				try(final var tables = connection.getMetaData().getTables(connection.getCatalog(), null, table, new String[] {"TABLE"})) {
					assertTrue(tables.next(), "Missing table: " + table);
				}
			}
		}
	}

	@Test
	void repeatedInitializationPreservesData() throws Exception {
		try(final Connection connection = openConnection(); final var statement = connection.createStatement()) {
			DatabaseInitializer.initialize(connection);
			statement.executeUpdate("insert into users (handle, email) values ('test', 'test@example.com')");
			DatabaseInitializer.initialize(connection);
			try(final var result = statement.executeQuery("select handle from users")) {
				assertTrue(result.next());
				assertEquals("test", result.getString(1));
				assertFalse(result.next());
			}
		}
	}

	@Test
	void doesNotModifyNonEmptyDatabase() throws Exception {
		try(final Connection connection = openConnection(); final var statement = connection.createStatement()) {
			statement.execute("create table existing_table (id integer primary key)");
			DatabaseInitializer.initialize(connection);
			try(final var tables = connection.getMetaData().getTables(connection.getCatalog(), null, "users", new String[] {"TABLE"})) {
				assertFalse(tables.next());
			}
			statement.executeQuery("select * from existing_table").close();
		}
	}
}
