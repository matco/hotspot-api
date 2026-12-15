package name.matco.hotspot.api.security.tokens;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import jakarta.inject.Inject;

import org.jooq.DSLContext;

import name.matco.hotspot.model.jooq.tables.records.RevokedTokenRecord;

import static name.matco.hotspot.model.jooq.Tables.REVOKED_TOKEN;

public class RevokedTokenRepositoryDb implements RevokedTokenRepository {

	private final DSLContext dsl;

	@Inject
	public RevokedTokenRepositoryDb(final DSLContext dsl) {
		this.dsl = dsl;
	}

	@Override
	public int deleteExpired(final Instant cutoff) {
		return dsl.deleteFrom(REVOKED_TOKEN)
			.where(REVOKED_TOKEN.EXPIRATION_DATE.le(cutoff.atZone(ZoneOffset.UTC)))
			.execute();
	}

	@Override
	public Optional<RevokedToken> getByToken(final String token) {
		return dsl.selectFrom(REVOKED_TOKEN).where(REVOKED_TOKEN.TOKEN.eq(token)).fetchOptionalInto(RevokedToken.class);
	}

	@Override
	public void save(final RevokedToken revokedToken) {
		final var revokedTokenRecord = new RevokedTokenRecord();
		revokedTokenRecord.from(revokedToken);
		dsl.insertInto(REVOKED_TOKEN).set(revokedTokenRecord).execute();
	}
}
