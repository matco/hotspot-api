package name.matco.hotspot.api.security.tokens;

import java.time.Instant;
import java.util.Optional;

public interface RevokedTokenRepository {

	Optional<RevokedToken> getByToken(String token);

	void save(RevokedToken revokedToken);

	int deleteExpired(Instant cutoff);
}
