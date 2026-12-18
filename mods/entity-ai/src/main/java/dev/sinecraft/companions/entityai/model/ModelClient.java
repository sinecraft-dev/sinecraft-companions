package dev.sinecraft.companions.entityai.model;

/** Interface through which a model (local LLM prototype or later small model) returns one capability choice. */
@FunctionalInterface
public interface ModelClient {
	ModelChoice choose(ModelRequest request) throws ModelException;
}
