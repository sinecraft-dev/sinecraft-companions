package dev.sinecraft.companions.entityai.model;

public final class ModelException extends Exception {
	public ModelException(String message) {
		super(message);
	}

	public ModelException(String message, Throwable cause) {
		super(message, cause);
	}
}
