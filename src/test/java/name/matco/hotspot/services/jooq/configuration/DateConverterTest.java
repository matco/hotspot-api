package name.matco.hotspot.services.jooq.configuration;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class DateConverterTest {

	private final DateConverter converter = new DateConverter();

	@Test
	public void storesUtcAndPreservesInstantAcrossTimezones() {
		for(final String timestamp : new String[] {
			"2026-07-01T12:00:00+02:00[Europe/Paris]",
			"2026-12-01T12:00:00+01:00[Europe/Paris]",
			"2026-07-01T12:00:00-04:00[America/New_York]",
			"2026-07-01T12:00:00+05:30[Asia/Kolkata]",
			"2026-07-01T12:00:00Z"
		}) {
			final var original = ZonedDateTime.parse(timestamp);
			final var stored = converter.to(original);
			assertEquals(LocalDateTime.ofInstant(original.toInstant(), ZoneOffset.UTC), stored);
			assertEquals(original.toInstant(), converter.from(stored).toInstant());
			assertEquals(ZoneOffset.UTC, converter.from(stored).getZone());
		}
	}

	@Test
	public void preservesNullValues() {
		assertNull(converter.to(null));
		assertNull(converter.from(null));
	}
}
