package in.getepay.controller;

import in.getepay.dto.HealthCheck;
import in.getepay.util.ConfigurationConstant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * REST controller exposing health-check endpoints for the application.
 *
 * <p>
 * The purpose of this controller is to provide a simple mechanism
 * to verify that the application is running and responsive.
 * It can be used by monitoring systems, load balancers, or external
 * health probes to determine the availability of the service.
 * </p>
 *
 * <p><strong>Endpoint:</strong></p>
 * <ul>
 *   <li>{@code GET /health-check} – Returns application status and timestamp.</li>
 * </ul>
 *
 * <p><strong>Response:</strong></p>
 * A JSON object representing the system's health:
 * <pre>{@code
 * {
 *   "status": "ok",
 *   "timestamp": "2025-09-24T12:34:56"
 * }
 * }</pre>
 *
 * <p><strong>Notes:</strong></p>
 * <ul>
 *   <li>{@code status} will always return {@code "ok"} if the application
 *       is running successfully.</li>
 *   <li>{@code timestamp} uses ISO-8601 format for easy parsing across systems.</li>
 * </ul>
 *
 * @see HealthCheck for the response DTO
 * @see ConfigurationConstant for configurable endpoint constants
 *
 * @author
 * @since 1.0
 */
@RestController
public class HealthController {

    @GetMapping(ConfigurationConstant.HEALTH_CHECK_BASE)
    public HealthCheck healthCheck() {
        HealthCheck healthCheck = new HealthCheck();
        healthCheck.setStatus("ok");
        healthCheck.setTimestamp(
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
        return healthCheck;
    }
}
