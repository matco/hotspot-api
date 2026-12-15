package name.matco.hotspot.repositories;

import org.junit.jupiter.api.Test;

import name.matco.hotspot.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserRepositoryTest extends RepositoryTest {

	@Test
	public void findsAccountByPrimaryKeyAfterEmailChange() throws EmailAlreadyExistsException {
		final var repository = LOCATOR.getService(UserRepository.class);
		final var user = new User();
		user.setName("Account Owner");
		user.setEmail("original@example.com");
		repository.save(user);
		user.setEmail("changed@example.com");
		repository.update(user);
		assertEquals("changed@example.com", repository.getByPk(user.getPk()).orElseThrow().getEmail());
		assertTrue(repository.getByPk(Integer.MAX_VALUE).isEmpty());
		repository.delete(user);
		assertTrue(repository.getByPk(user.getPk()).isEmpty());
	}
}
