package name.matco.hotspot.api.security.tokens;

import java.time.ZonedDateTime;

import jakarta.validation.constraints.NotNull;

public record RevokedToken(
	@NotNull String token,
	@NotNull ZonedDateTime expirationDate,
	@NotNull long userFk
) {
	//nothing to do here
}
