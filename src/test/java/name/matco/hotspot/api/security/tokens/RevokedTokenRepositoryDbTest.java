package name.matco.hotspot.api.security.tokens;

import java.time.ZonedDateTime;

import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

import name.matco.hotspot.model.User;
import name.matco.hotspot.repositories.EmailAlreadyExistsException;
import name.matco.hotspot.repositories.RepositoryTest;
import name.matco.hotspot.repositories.UserRepository;

import static name.matco.hotspot.model.jooq.Tables.REVOKED_TOKEN;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RevokedTokenRepositoryDbTest extends RepositoryTest {

	@Test
	public void deletesOnlyRevocationsAtOrBeforeCutoff() throws EmailAlreadyExistsException {
		final var user = new User();
		user.setPk(1);
		user.setName("Cleanup Owner");
		user.setEmail("cleanup@example.com");
		LOCATOR.getService(UserRepository.class).save(user);

		final var repository = LOCATOR.getService(RevokedTokenRepository.class);
		final var cutoff = ZonedDateTime.parse("2025-12-15T12:00:00Z");
		repository.save(new RevokedToken("expired", cutoff.minusSeconds(1), user.getPk()));
		repository.save(new RevokedToken("boundary", cutoff, user.getPk()));
		repository.save(new RevokedToken("active", cutoff.plusSeconds(1), user.getPk()));

		assertEquals(2, repository.deleteExpired(cutoff.toInstant()));
		assertTrue(repository.getByToken("expired").isEmpty());
		assertTrue(repository.getByToken("boundary").isEmpty());
		assertTrue(repository.getByToken("active").isPresent());
		assertEquals(0, repository.deleteExpired(cutoff.toInstant()));
	}

	@Test
	public void storesExpirationInUtcAndPreservesInstant() throws EmailAlreadyExistsException {
		final var user = new User();
		user.setName("Account Owner");
		user.setEmail("owner@example.com");
		LOCATOR.getService(UserRepository.class).save(user);

		final var repository = LOCATOR.getService(RevokedTokenRepository.class);
		final var expiration = ZonedDateTime.parse("2026-12-15T13:00:00+01:00[Europe/Paris]");
		repository.save(new RevokedToken("token", expiration, user.getPk()));

		final var storedExpiration = LOCATOR.getService(DSLContext.class)
			.select(REVOKED_TOKEN.EXPIRATION_DATE).from(REVOKED_TOKEN)
			.where(REVOKED_TOKEN.TOKEN.eq("token"))
			.fetchSingle(REVOKED_TOKEN.EXPIRATION_DATE);
		assertEquals(expiration.toInstant(), storedExpiration.toInstant());
		assertEquals(expiration.toInstant(), repository.getByToken("token").orElseThrow().expirationDate().toInstant());
	}
}
