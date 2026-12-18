package dev.sinecraft.companions.entityai.model;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiCompatibleModelClientTest {
	@Test
	void parsesToolCallWithStringArguments() throws Exception {
		String body = """
				{"choices":[{"message":{"role":"assistant","content":null,"tool_calls":[
				{"type":"function","function":{"name":"move_to","arguments":"{\\"x\\":4,\\"z\\":-2}"}}]}}]}
				""";
		ModelChoice choice = OpenAiCompatibleModelClient.parseChoice(body);
		assertEquals("move_to", choice.capabilityId());
		assertEquals(Map.of("x", 4L, "z", -2L), choice.arguments());
	}

	@Test
	void parsesToolCallWithObjectArguments() throws Exception {
		String body = """
				{"choices":[{"message":{"tool_calls":[{"function":{"name":"wait","arguments":{"ticks":2}}}]}}]}
				""";
		ModelChoice choice = OpenAiCompatibleModelClient.parseChoice(body);
		assertEquals("wait", choice.capabilityId());
		assertEquals(Map.of("ticks", 2L), choice.arguments());
	}

	@Test
	void fallsBackToJsonContent() throws Exception {
		String body = """
				{"choices":[{"message":{"content":"{\\"name\\":\\"look_at\\",\\"arguments\\":{\\"x\\":1}}"}}]}
				""";
		ModelChoice choice = OpenAiCompatibleModelClient.parseChoice(body);
		assertEquals("look_at", choice.capabilityId());
		assertEquals(Map.of("x", 1L), choice.arguments());
	}

	@Test
	void rejectsPlainProse() {
		String body = "{\"choices\":[{\"message\":{\"content\":\"I will walk to the goal.\"}}]}";
		ModelException error = assertThrows(ModelException.class, () -> OpenAiCompatibleModelClient.parseChoice(body));
		assertTrue(error.getMessage().contains("plain text"));
	}
}
