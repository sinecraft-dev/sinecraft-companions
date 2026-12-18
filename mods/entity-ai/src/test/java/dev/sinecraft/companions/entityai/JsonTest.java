package dev.sinecraft.companions.entityai;

import dev.sinecraft.companions.entityai.json.Json;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonTest {
	@Test
	void parsesAndStringifiesNestedValues() {
		String text = "{\"a\":[1,2.5,true,null,\"x\\n\\u4e2d\"],\"b\":{\"c\":-3}}";
		Map<String, Object> parsed = Json.asObject(Json.parse(text));
		List<Object> list = Json.asList(parsed.get("a"));
		assertEquals(1L, list.get(0));
		assertEquals(2.5, list.get(1));
		assertEquals(Boolean.TRUE, list.get(2));
		assertEquals(null, list.get(3));
		assertEquals("x\n中", list.get(4));

		Object roundTrip = Json.parse(Json.stringify(parsed));
		assertEquals(parsed, roundTrip);
	}

	@Test
	void rejectsMalformedJson() {
		assertThrows(Json.JsonException.class, () -> Json.parse("{\"a\":}"));
		assertThrows(Json.JsonException.class, () -> Json.parse("[1,2"));
		assertThrows(Json.JsonException.class, () -> Json.parse("{\"a\":1} trailing"));
	}
}
