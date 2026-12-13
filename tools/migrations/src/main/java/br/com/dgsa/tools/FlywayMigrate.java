package br.com.dgsa.tools;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

public class FlywayMigrate {

	public static void main(String[] args) {
		String url = env("DATABASE_URL", "jdbc:postgresql://localhost:5432/portfolio");
		String user = env("DATABASE_USER", "postgres");
		String password = env("DATABASE_PASSWORD", "postgres");

		Flyway flyway = Flyway.configure()
				.dataSource(url, user, password)
				.locations("classpath:db/migration")
				.baselineOnMigrate(true)
				.baselineVersion("0")
				.load();

		MigrateResult result = flyway.migrate();
		System.out.println("Flyway: " + result.migrationsExecuted + " migration(s) applied.");
	}

	private static String env(String key, String defaultValue) {
		String value = System.getenv(key);
		return value != null && !value.isBlank() ? value : defaultValue;
	}
}
