package name.matco.hotspot.api.security.tokens;

import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.glassfish.jersey.server.spi.Container;
import org.glassfish.jersey.server.spi.ContainerLifecycleListener;

@Singleton
public class RevokedTokenCleaner implements ContainerLifecycleListener {

	private static final Logger LOGGER = Logger.getLogger(RevokedTokenCleaner.class.getName());
	private static final int TOKEN_CHECK_INTERVAL = 60; //in seconds

	private final RevokedTokenRepository repository;
	private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
	private boolean started;

	@Inject
	public RevokedTokenCleaner(final RevokedTokenRepository repository) {
		this.repository = repository;
	}

	void clean() {
		try {
			final int result = repository.deleteExpired(Instant.now());
			if(result > 0) {
				LOGGER.log(Level.INFO, "Cleaner removed {0} revoked token(s).", result);
			}
		}
		catch(final RuntimeException e) {
			LOGGER.log(Level.WARNING, "Revoked token cleanup failed; the next scheduled run will retry.", e);
		}
	}

	@Override
	public synchronized void onStartup(final Container container) {
		if(!started && !scheduler.isShutdown()) {
			scheduler.scheduleAtFixedRate(this::clean, 0, TOKEN_CHECK_INTERVAL, TimeUnit.SECONDS);
			started = true;
			LOGGER.info("Revoked token cleaner started.");
		}
	}

	@Override
	public void onReload(final Container container) {
		//The existing schedule remains active during a container reload.
	}

	@Override
	public void onShutdown(final Container container) {
		stop();
	}

	public synchronized void stop() {
		scheduler.shutdownNow();
		LOGGER.info("Revoked token cleaner stopped.");
	}
}
