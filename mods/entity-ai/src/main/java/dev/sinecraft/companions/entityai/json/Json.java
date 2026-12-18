package dev.sinecraft.companions.entityai.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Minimal zero-dependency JSON codec for the model wire format. */
public final class Json {
	private Json() {
	}

	public static Object parse(String text) {
		if (text == null) {
			throw new JsonException("JSON text is null");
		}
		Parser parser = new Parser(text);
		Object value = parser.parseValue();
		parser.skipWhitespace();
		if (!parser.atEnd()) {
			throw new JsonException("Unexpected trailing content at position " + parser.position());
		}
		return value;
	}

	public static String stringify(Object value) {
		StringBuilder out = new StringBuilder();
		write(value, out);
		return out.toString();
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> asObject(Object value) {
		if (!(value instanceof Map<?, ?> map)) {
			throw new JsonException("Expected JSON object");
		}
		return (Map<String, Object>) map;
	}

	@SuppressWarnings("unchecked")
	public static List<Object> asList(Object value) {
		if (!(value instanceof List<?> list)) {
			throw new JsonException("Expected JSON array");
		}
		return (List<Object>) list;
	}

	private static void write(Object value, StringBuilder out) {
		if (value == null) {
			out.append("null");
		} else if (value instanceof String s) {
			writeString(s, out);
		} else if (value instanceof Number) {
			double d = ((Number) value).doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d)) {
				out.append("null");
			} else if (value instanceof Float || value instanceof Double) {
				out.append(value);
			} else {
				out.append(value);
			}
		} else if (value instanceof Boolean b) {
			out.append(b);
		} else if (value instanceof Map<?, ?> map) {
			out.append('{');
			boolean first = true;
			for (Map.Entry<?, ?> entry : map.entrySet()) {
				if (!first) {
					out.append(',');
				}
				first = false;
				writeString(String.valueOf(entry.getKey()), out);
				out.append(':');
				write(entry.getValue(), out);
			}
			out.append('}');
		} else if (value instanceof Iterable<?> iterable) {
			out.append('[');
			boolean first = true;
			for (Object item : iterable) {
				if (!first) {
					out.append(',');
				}
				first = false;
				write(item, out);
			}
			out.append(']');
		} else {
			writeString(value.toString(), out);
		}
	}

	private static void writeString(String s, StringBuilder out) {
		out.append('"');
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
				case '"' -> out.append("\\\"");
				case '\\' -> out.append("\\\\");
				case '\n' -> out.append("\\n");
				case '\r' -> out.append("\\r");
				case '\t' -> out.append("\\t");
				case '\b' -> out.append("\\b");
				case '\f' -> out.append("\\f");
				default -> {
					if (c < 0x20) {
						out.append(String.format("\\u%04x", (int) c));
					} else {
						out.append(c);
					}
				}
			}
		}
		out.append('"');
	}

	private static final class Parser {
		private final String text;
		private int pos;

		Parser(String text) {
			this.text = text;
		}

		int position() {
			return pos;
		}

		boolean atEnd() {
			return pos >= text.length();
		}

		void skipWhitespace() {
			while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
				pos++;
			}
		}

		Object parseValue() {
			skipWhitespace();
			if (atEnd()) {
				throw new JsonException("Unexpected end of JSON");
			}
			char c = text.charAt(pos);
			return switch (c) {
				case '{' -> parseObject();
				case '[' -> parseArray();
				case '"' -> parseString();
				case 't', 'f' -> parseBoolean();
				case 'n' -> parseNull();
				default -> parseNumber();
			};
		}

		private Map<String, Object> parseObject() {
			pos++;
			Map<String, Object> map = new LinkedHashMap<>();
			skipWhitespace();
			if (!atEnd() && text.charAt(pos) == '}') {
				pos++;
				return map;
			}
			while (true) {
				skipWhitespace();
				if (atEnd() || text.charAt(pos) != '"') {
					throw new JsonException("Expected string key at position " + pos);
				}
				String key = parseString();
				skipWhitespace();
				expect(':');
				Object value = parseValue();
				map.put(key, value);
				skipWhitespace();
				if (atEnd()) {
					throw new JsonException("Unterminated object");
				}
				char c = text.charAt(pos++);
				if (c == '}') {
					return map;
				}
				if (c != ',') {
					throw new JsonException("Expected ',' or '}' at position " + (pos - 1));
				}
			}
		}

		private List<Object> parseArray() {
			pos++;
			List<Object> list = new ArrayList<>();
			skipWhitespace();
			if (!atEnd() && text.charAt(pos) == ']') {
				pos++;
				return list;
			}
			while (true) {
				list.add(parseValue());
				skipWhitespace();
				if (atEnd()) {
					throw new JsonException("Unterminated array");
				}
				char c = text.charAt(pos++);
				if (c == ']') {
					return list;
				}
				if (c != ',') {
					throw new JsonException("Expected ',' or ']' at position " + (pos - 1));
				}
			}
		}

		private String parseString() {
			expect('"');
			StringBuilder sb = new StringBuilder();
			while (true) {
				if (atEnd()) {
					throw new JsonException("Unterminated string");
				}
				char c = text.charAt(pos++);
				if (c == '"') {
					return sb.toString();
				}
				if (c != '\\') {
					sb.append(c);
					continue;
				}
				if (atEnd()) {
					throw new JsonException("Unterminated escape");
				}
				char esc = text.charAt(pos++);
				switch (esc) {
					case '"', '\\', '/' -> sb.append(esc);
					case 'b' -> sb.append('\b');
					case 'f' -> sb.append('\f');
					case 'n' -> sb.append('\n');
					case 'r' -> sb.append('\r');
					case 't' -> sb.append('\t');
					case 'u' -> {
						if (pos + 4 > text.length()) {
							throw new JsonException("Invalid unicode escape");
						}
						try {
							sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
						} catch (NumberFormatException e) {
							throw new JsonException("Invalid unicode escape");
						}
						pos += 4;
					}
					default -> throw new JsonException("Invalid escape '\\" + esc + "'");
				}
			}
		}

		private Boolean parseBoolean() {
			if (text.startsWith("true", pos)) {
				pos += 4;
				return Boolean.TRUE;
			}
			if (text.startsWith("false", pos)) {
				pos += 5;
				return Boolean.FALSE;
			}
			throw new JsonException("Invalid literal at position " + pos);
		}

		private Object parseNull() {
			if (text.startsWith("null", pos)) {
				pos += 4;
				return null;
			}
			throw new JsonException("Invalid literal at position " + pos);
		}

		private Number parseNumber() {
			int start = pos;
			if (!atEnd() && (text.charAt(pos) == '-' || text.charAt(pos) == '+')) {
				pos++;
			}
			while (!atEnd()) {
				char c = text.charAt(pos);
				if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
					pos++;
				} else {
					break;
				}
			}
			if (pos == start) {
				throw new JsonException("Invalid number at position " + start);
			}
			String raw = text.substring(start, pos);
			try {
				if (raw.contains(".") || raw.contains("e") || raw.contains("E")) {
					return Double.parseDouble(raw);
				}
				return Long.parseLong(raw);
			} catch (NumberFormatException e) {
				try {
					return Double.parseDouble(raw);
				} catch (NumberFormatException ex) {
					throw new JsonException("Invalid number '" + raw + "'");
				}
			}
		}

		private void expect(char expected) {
			if (atEnd() || text.charAt(pos) != expected) {
				throw new JsonException("Expected '" + expected + "' at position " + pos);
			}
			pos++;
		}
	}

	public static final class JsonException extends RuntimeException {
		public JsonException(String message) {
			super(message);
		}
	}
}
