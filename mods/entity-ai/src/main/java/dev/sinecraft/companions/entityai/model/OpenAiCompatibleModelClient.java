package dev.sinecraft.companions.entityai.model;

import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.json.Json;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Local model adapter speaking the OpenAI-compatible chat completions protocol.
 * Works with Ollama ({@code http://127.0.0.1:11434/v1}) and llama.cpp server
 * ({@code http://127.0.0.1:8080/v1}). Capabilities are sent as function tools.
 */
public final class OpenAiCompatibleModelClient implements ModelClient {
	private static final String SYSTEM_PROMPT = """
			You are the decision component of a Minecraft entity AI.
			You cannot act directly. You may choose exactly one tool from the provided list.
			The tool arguments must satisfy the given JSON schema. Never invent tools or arguments.
			Execute the tool by calling it; do not answer with prose.
			Use the observation and recent execution results to make progress toward the goal.
			If nothing useful can be done, call the wait tool when it is available.
			""";

	private final URI endpoint;
	private final String model;
	private final String apiKey;
	private final HttpClient httpClient;
	private final Duration requestTimeout;
	private final double temperature;

	public OpenAiCompatibleModelClient(URI endpoint, String model) {
		this(endpoint, model, null, Duration.ofSeconds(60), 0.2);
	}

	public OpenAiCompatibleModelClient(URI endpoint, String model, String apiKey) {
		this(endpoint, model, apiKey, Duration.ofSeconds(60), 0.2);
	}

	public OpenAiCompatibleModelClient(URI endpoint, String model, String apiKey, Duration requestTimeout,
			double temperature) {
		this.endpoint = normalizeEndpoint(Objects.requireNonNull(endpoint, "endpoint"));
		this.model = Objects.requireNonNull(model, "model");
		this.apiKey = apiKey == null ? "" : apiKey;
		this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout");
		this.temperature = temperature;
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
	}

	public String model() {
		return model;
	}

	public URI endpoint() {
		return endpoint;
	}

	@Override
	public ModelChoice choose(ModelRequest request) throws ModelException {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("model", model);
		body.put("stream", false);
		body.put("temperature", temperature);

		List<Map<String, Object>> messages = new ArrayList<>();
		messages.add(message("system", SYSTEM_PROMPT));
		messages.add(message("user", request.userPrompt()));
		body.put("messages", messages);

		List<Map<String, Object>> tools = new ArrayList<>();
		for (CapabilityDescriptor capability : request.capabilities()) {
			tools.add(capability.toToolDefinition());
		}
		body.put("tools", tools);

		HttpRequest.Builder builder = HttpRequest.newBuilder(endpoint)
				.timeout(requestTimeout)
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(Json.stringify(body), StandardCharsets.UTF_8));
		if (!apiKey.isBlank()) {
			builder.header("Authorization", "Bearer " + apiKey);
		}

		HttpResponse<String> response;
		try {
			response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new ModelException("model request failed: " + e.getMessage(), e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ModelException("model request interrupted", e);
		}

		if (response.statusCode() < 200 || response.statusCode() >= 300) {
			throw new ModelException("model returned HTTP " + response.statusCode() + ": "
					+ truncate(response.body(), 300));
		}
		return parseChoice(response.body());
	}

	static ModelChoice parseChoice(String responseBody) throws ModelException {
		Object parsed;
		try {
			parsed = Json.parse(responseBody);
		} catch (Json.JsonException e) {
			throw new ModelException("model response is not JSON: " + truncate(responseBody, 200), e);
		}
		Object message = extractMessage(parsed);
		if (message instanceof Map<?, ?> map) {
			ModelChoice fromToolCall = parseToolCalls(map.get("tool_calls"));
			if (fromToolCall != null) {
				return fromToolCall;
			}
			Object content = map.get("content");
			if (content instanceof String text && !text.isBlank()) {
				ModelChoice fromContent = parseContentChoice(text);
				if (fromContent != null) {
					return fromContent;
				}
				throw new ModelException("model returned plain text instead of a tool call: " + truncate(text, 200));
			}
		}
		throw new ModelException("model response contained no tool call: " + truncate(responseBody, 200));
	}

	private static Object extractMessage(Object parsed) throws ModelException {
		try {
			Map<String, Object> root = Json.asObject(parsed);
			List<Object> choices = Json.asList(root.get("choices"));
			if (choices.isEmpty()) {
				throw new ModelException("model response has no choices");
			}
			Map<String, Object> first = Json.asObject(choices.get(0));
			return first.get("message");
		} catch (Json.JsonException | NullPointerException e) {
			throw new ModelException("unexpected model response shape: " + e.getMessage(), e);
		}
	}

	private static ModelChoice parseToolCalls(Object toolCalls) throws ModelException {
		if (!(toolCalls instanceof List<?> list) || list.isEmpty()) {
			return null;
		}
		if (!(list.get(0) instanceof Map<?, ?> call)) {
			throw new ModelException("tool call is not an object");
		}
		Object function = call.get("function");
		if (!(function instanceof Map<?, ?> fn)) {
			throw new ModelException("tool call has no function");
		}
		Object name = fn.get("name");
		if (!(name instanceof String id) || id.isBlank()) {
			throw new ModelException("tool call has no function name");
		}
		return new ModelChoice(id, parseArguments(fn.get("arguments")));
	}

	private static ModelChoice parseContentChoice(String content) {
		String text = content.trim();
		int start = text.indexOf('{');
		int end = text.lastIndexOf('}');
		if (start < 0 || end <= start) {
			return null;
		}
		try {
			Map<String, Object> map = Json.asObject(Json.parse(text.substring(start, end + 1)));
			String id = firstText(map, "name", "capability", "tool", "function");
			if (id == null) {
				return null;
			}
			Object args = map.containsKey("arguments") ? map.get("arguments")
					: map.containsKey("parameters") ? map.get("parameters") : Map.of();
			try {
				return new ModelChoice(id, parseArguments(args));
			} catch (ModelException e) {
				return null;
			}
		} catch (Json.JsonException e) {
			return null;
		}
	}

	private static String firstText(Map<String, Object> map, String... keys) {
		for (String key : keys) {
			if (map.get(key) instanceof String s && !s.isBlank()) {
				return s;
			}
		}
		return null;
	}

	private static Map<String, Object> parseArguments(Object args) throws ModelException {
		if (args == null) {
			return Map.of();
		}
		if (args instanceof Map<?, ?> map) {
			Map<String, Object> result = new LinkedHashMap<>();
			for (Map.Entry<?, ?> entry : map.entrySet()) {
				result.put(String.valueOf(entry.getKey()), entry.getValue());
			}
			return result;
		}
		if (args instanceof String text) {
			if (text.isBlank()) {
				return Map.of();
			}
			try {
				return Json.asObject(Json.parse(text));
			} catch (Json.JsonException e) {
				throw new ModelException("tool arguments are not a JSON object: " + truncate(text, 120), e);
			}
		}
		throw new ModelException("unsupported tool arguments type: " + args.getClass().getSimpleName());
	}

	private static Map<String, Object> message(String role, String content) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("role", role);
		map.put("content", content);
		return map;
	}

	private static URI normalizeEndpoint(URI endpoint) {
		String text = endpoint.toString();
		if (text.endsWith("/chat/completions")) {
			return endpoint;
		}
		while (text.endsWith("/")) {
			text = text.substring(0, text.length() - 1);
		}
		return URI.create(text + "/chat/completions");
	}

	private static String truncate(String text, int max) {
		if (text == null) {
			return "";
		}
		return text.length() <= max ? text : text.substring(0, max) + "...";
	}
}
