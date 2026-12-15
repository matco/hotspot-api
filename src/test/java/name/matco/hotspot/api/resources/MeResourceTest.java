package name.matco.hotspot.api.resources;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import name.matco.hotspot.api.AuthenticatedTest;
import name.matco.hotspot.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MeResourceTest extends AuthenticatedTest {

	@Test
	public void currentUserDoesNotExposePasswordHash() {
		createUser();
		getToken();
		try(final var response = target("me").request().get()) {
			assertEquals(200, response.getStatus());
			final var body = response.readEntity(JsonNode.class);
			assertEquals(user.handle(), body.get("handle").asText());
			assertEquals(USER_EMAIL, body.get("email").asText());
			assertEquals(USER_NAME, body.get("name").asText());
			assertFalse(body.has("password"));
		}
	}

	@Test
	public void userSerializationNeverExposesPasswordHash() {
		final var account = new User();
		account.setPlainTextPassword("secret");
		final JsonNode body = new ObjectMapper().valueToTree(account);
		assertFalse(body.has("password"));
		assertTrue(account.checkPassword("secret"));
	}
}
