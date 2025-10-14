package in.getepay.dto;

/**
 * Simple health-check response DTO used by health endpoints.
 *
 * <p>
 * This class is a lightweight data transfer object that represents the service
 * health status and the time at which the status was produced. It is used by
 * HTTP health endpoints or internal monitoring components to return a compact
 * JSON/XML representation of service health.
 * </p>
 *
 * <p><strong>Fields:</strong></p>
 * <ul>
 *   <li>{@code status} — human-readable service status (common values: "UP", "DOWN", "DEGRADED").</li>
 *   <li>{@code timestamp} — the moment the health snapshot was taken. Prefer ISO-8601 format
 *       (example: {@code 2025-09-24T14:30:00Z} or {@code 2025-09-24T14:30:00+05:30}).</li>
 * </ul>
 *
 * <p><strong>Usage:</strong> Returned by controller methods mapped to health endpoints,
 * such as {@code GET /actuator/health} or a custom endpoint like {@code GET /_health/pulse}.</p>
 *
 * @author
 * @since 1.0
 */
public class HealthCheck {

    /**
     * Service status string (e.g., "UP", "DOWN", "DEGRADED").
     */
    private String status;

    /**
     * Timestamp when the health snapshot was taken, preferably in ISO-8601 format.
     */
    private String timestamp;

    /**
     * Gets the current service status.
     *
     * @return service status (e.g., "UP", "DOWN", "DEGRADED")
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the service status.
     *
     * @param status human-readable service status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the timestamp at which the health snapshot was produced.
     *
     * @return timestamp string in ISO-8601 format
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp at which the health snapshot was produced.
     *
     * @param timestamp timestamp string in ISO-8601 format
     */
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Returns a string representation of the health response.
     *
     * @return formatted string with status and timestamp
     */
    @Override
    public String toString() {
        return "HealthResponse {" +
                "status='" + status + '\'' +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}
