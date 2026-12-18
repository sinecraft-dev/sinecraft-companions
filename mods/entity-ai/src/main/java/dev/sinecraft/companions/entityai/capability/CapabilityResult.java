package dev.sinecraft.companions.entityai.capability;

/** Result of executing one capability. STOP asks the loop to stop after this call. */
public record CapabilityResult(Status status, String detail) {
	public enum Status {
		OK,
		FAILED,
		REJECTED,
		STOP
	}

	public CapabilityResult {
		status = status == null ? Status.FAILED : status;
		detail = detail == null ? "" : detail;
	}

	public static CapabilityResult ok(String detail) {
		return new CapabilityResult(Status.OK, detail);
	}

	public static CapabilityResult failed(String detail) {
		return new CapabilityResult(Status.FAILED, detail);
	}

	public static CapabilityResult stop(String detail) {
		return new CapabilityResult(Status.STOP, detail);
	}
}
