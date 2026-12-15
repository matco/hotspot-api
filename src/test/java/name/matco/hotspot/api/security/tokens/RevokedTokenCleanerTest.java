package name.matco.hotspot.api.security.tokens;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

import name.matco.hotspot.repositories.mocks.RevokedTokenRepositoryMock;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class RevokedTokenCleanerTest {

	@Test
	public void removesExpiredRevocationsAndPreservesActiveOnes() {
		final var repository = new RevokedTokenRepositoryMock();
		repository.save(new RevokedToken("expired", ZonedDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1));
		repository.save(new RevokedToken("active", ZonedDateTime.of(9999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1));
		final var cleaner = new RevokedTokenCleaner(repository);
		try {
			cleaner.clean();
			assertTrue(repository.getByToken("expired").isEmpty());
			assertTrue(repository.getByToken("active").isPresent());
		}
		finally {
			cleaner.stop();
		}
	}

	@Test
	public void failedCleanupDoesNotPreventNextRun() {
		final var repository = new RevokedTokenRepositoryMock() {
			private boolean fail = true;

			@Override
			public int deleteExpired(final Instant cutoff) {
				if(fail) {
					fail = false;
					throw new IllegalStateException("Temporary database failure");
				}
				return super.deleteExpired(cutoff);
			}
		};
		repository.save(new RevokedToken("expired", ZonedDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1));
		final var cleaner = new RevokedTokenCleaner(repository);
		try {
			cleaner.clean();
			assertTrue(repository.getByToken("expired").isPresent());
			cleaner.clean();
			assertTrue(repository.getByToken("expired").isEmpty());
		}
		finally {
			cleaner.stop();
		}
	}
}
