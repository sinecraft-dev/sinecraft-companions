package dev.sinecraft.companions.entityai.loop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Bounded short-term memory: oldest entries are dropped so a long-lived entity cannot grow without limit. */
public final class AgentMemory {
	private final int capacity;
	private final Deque<MemoryEntry> entries = new ArrayDeque<>();

	public AgentMemory(int capacity) {
		if (capacity < 1) {
			throw new IllegalArgumentException("capacity must be >= 1");
		}
		this.capacity = capacity;
	}

	public synchronized void record(MemoryEntry entry) {
		entries.addLast(entry);
		while (entries.size() > capacity) {
			entries.removeFirst();
		}
	}

	public synchronized List<MemoryEntry> recent() {
		return List.copyOf(entries);
	}

	public synchronized List<String> describeRecent() {
		List<String> lines = new ArrayList<>(entries.size());
		for (MemoryEntry entry : entries) {
			lines.add(entry.describe());
		}
		return lines;
	}

	public synchronized int size() {
		return entries.size();
	}

	public int capacity() {
		return capacity;
	}
}
