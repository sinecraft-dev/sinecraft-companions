package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.model.ModelChoice;
import dev.sinecraft.companions.entityai.model.ModelClient;
import dev.sinecraft.companions.entityai.model.ModelException;
import dev.sinecraft.companions.entityai.model.ModelRequest;
import dev.sinecraft.companions.entityai.model.OpenAiCompatibleModelClient;
import java.net.URI;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Model service shared by every entity agent: one endpoint, one model name and one HTTP client.
 *
 * <p>Agents share this service and nothing else. Observation, memory, pending request and failure state stay
 * inside each agent, so a shared service never mixes the decision context of two entities.
 */
public final class ModelService {
	/** A local model serves one request at a time, so a request queued behind many agents must be allowed to wait. */
	private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(120);
	/** Time a request may wait for a permit before the shared service is treated as unavailable. */
	private static final Duration PERMIT_TIMEOUT = Duration.ofSeconds(120);
	/**
	 * Requests this server may send to the model server at the same time. Agents created by one command decide at
	 * nearly the same moment; one unbounded burst was seen to make the local model server reject every request
	 * because its context window was too small, so the service keeps the burst short. Override with the system
	 * property {@code sinecraft.entityai.model.parallel} or the variable {@code ENTITY_AI_MODEL_PARALLEL}.
	 */
	private static final int MAX_CONCURRENT_REQUESTS = Integer.getInteger("sinecraft.entityai.model.parallel",
			Integer.parseInt(System.getenv().getOrDefault("ENTITY_AI_MODEL_PARALLEL", "2")));
	/** Shared by every service, so the limit holds for the whole server-to-model link. */
	private static final Semaphore IN_FLIGHT = new Semaphore(MAX_CONCURRENT_REQUESTS, true);

	private final URI endpoint;
	private final String modelName;
	private final ModelClient client;
	private final ExecutorService executor;

	/**
	 * Creates a service for one model.
	 *
	 * @param endpoint OpenAI-compatible base URL, for example {@code http://127.0.0.1:11434/v1}
	 * @param modelName model name the endpoint serves, for example {@code qwen3.5:0.8b}
	 * @param executor worker pool shared by every service; runs the blocking HTTP call off the server thread
	 * @throws NullPointerException if any argument is null
	 */
	public ModelService(URI endpoint, String modelName, ExecutorService executor) {
		this.endpoint = Objects.requireNonNull(endpoint, "endpoint");
		this.modelName = Objects.requireNonNull(modelName, "modelName");
		this.executor = Objects.requireNonNull(executor, "executor");
		this.client = new OpenAiCompatibleModelClient(endpoint, modelName, null, REQUEST_TIMEOUT, 0.2);
	}

	/**
	 * Asks the model for one capability choice. The request carries only the calling agent's context; the service
	 * shares the model server and limits how many requests are in flight at once.
	 *
	 * @param request the observation, allowed capabilities and recent results of one agent
	 * @return a future that completes on a worker thread, never on the server thread
	 * @throws CompletionException on the future when no permit becomes free or the model call fails
	 */
	public CompletableFuture<ModelChoice> decide(ModelRequest request) {
		return CompletableFuture.supplyAsync(() -> {
			boolean acquired = false;
			try {
				acquired = IN_FLIGHT.tryAcquire(PERMIT_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
				if (!acquired) {
					throw new ModelException("model service stayed busy for " + PERMIT_TIMEOUT.toSeconds() + "s");
				}
				return client.choose(request);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new CompletionException(new ModelException("model request interrupted", e));
			} catch (ModelException e) {
				throw new CompletionException(e);
			} finally {
				if (acquired) {
					IN_FLIGHT.release();
				}
			}
		}, executor);
	}

	/** Returns the model name this service requests, for example {@code qwen3.5:0.8b}. */
	public String modelName() {
		return modelName;
	}

	/** Returns the OpenAI-compatible base URL this service calls. */
	public URI endpoint() {
		return endpoint;
	}
}
