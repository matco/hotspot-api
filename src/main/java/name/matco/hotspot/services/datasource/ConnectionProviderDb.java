package name.matco.hotspot.services.datasource;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import name.matco.hotspot.api.App;

public class ConnectionProviderDb implements ConnectionProvider {

	private final HikariDataSource ds;

	public ConnectionProviderDb() {
		final Properties properties = App.getAppProperties();
		ds = new HikariDataSource();
		ds.setJdbcUrl(
			String.format(
				"jdbc:mariadb://%s:%s/%s?createDatabaseIfNotExist=true&allowMultiQueries=true&characterEncoding=utf-8&useUnicode=true&useLegacyDatetimeCode=false&serverTimezone=GMT&useSSL=false",
				properties.getProperty("db.host"),
				properties.getProperty("db.port"),
				properties.getProperty("db.name")
			)
		);
		ds.setUsername(properties.getProperty("db.user"));
		ds.setPassword(properties.getProperty("db.password"));
		try(final Connection connection = ds.getConnection()) {
			DatabaseInitializer.initialize(connection);
		}
		catch(final SQLException | IOException | RuntimeException e) {
			ds.close();
			throw new IllegalStateException("Could not initialize the application database", e);
		}
	}

	@Override
	public DataSource getDataSource() {
		return ds;
	}

	@Override
	public Connection getConnection() throws SQLException {
		return ds.getConnection();
	}

}
