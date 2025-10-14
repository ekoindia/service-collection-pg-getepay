package in.getepay.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Central configuration holder bound to application.yml
 * under "getepay:" prefix.
 *
 * Use this instead of DB-based MasterConfiguration.
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "getepay")
public class ConfigService {

    private String mid;
    private String terminalId;
    private String aesKey;
    private String aesIv;
    private String refundUrl;
    private String callbackUrl;
    private String connectionTimeout;
    private String generateInvoiceUrl;
    private String generateInvoiceUrlV2;
    private String requeryUrl;
    private String returnUrl;

    private int paymentRetryEnabled;
    private int refundReconEnabled;
    private int webhookRetryEnabled;
}
