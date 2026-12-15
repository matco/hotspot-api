package name.matco.hotspot.api.resources;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;

import org.junit.jupiter.api.Test;

import com.auth0.jwt.JWT;

import name.matco.hotspot.api.AuthenticatedTest;
import name.matco.hotspot.api.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TokenIdentityTest extends AuthenticatedTest {

	@Test
	public void tokenRemainsBoundToAccountAfterEmailReuse() {
		createUser();
		getToken();
		assertNotNull(JWT.decode(token).getSubject());

		final var changed = new UserDto(user.handle(), "changed@example.com", null, USER_NAME);
		try(final var response = target("users").path(user.handle()).request().put(Entity.json(changed))) {
			assertEquals(200, response.getStatus());
		}
		final var replacement = new UserDto(USER_EMAIL, "another-password", "Another User");
		try(final var response = target("users").request().post(Entity.entity(replacement, MediaType.APPLICATION_JSON))) {
			assertEquals(200, response.getStatus());
		}
		try(final var response = target("me").request().get()) {
			assertEquals(200, response.getStatus());
			final var body = response.readEntity(com.fasterxml.jackson.databind.JsonNode.class);
			assertEquals(user.handle(), body.get("handle").asText());
			assertEquals("changed@example.com", body.get("email").asText());
		}
	}

	@Test
	public void deletedAccountTokenCannotAuthenticateReplacementAccount() {
		createUser();
		getToken();
		try(final var response = target("users").path(user.handle()).request().delete()) {
			assertEquals(204, response.getStatus());
		}
		createUser();
		try(final var response = target("me").request().get()) {
			assertEquals(401, response.getStatus());
		}
	}
}
