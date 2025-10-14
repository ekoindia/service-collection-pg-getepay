package in.getepay.util;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Utility class for making HTTP requests using Spring's RestTemplate.
 * <p>
 * Currently provides a simple method to make HTTP POST requests with JSON body.
 * </p>
 */
public class HttpUtils {

    private static final RestTemplate restTemplate = new RestTemplate();

    /**
     * Sends an HTTP POST request to the specified URL with the provided JSON body.
     *
     * @param url  the target URL to which the POST request is sent
     * @param body a map containing the key-value pairs to be sent as JSON in the request body
     * @return the response body as a String
     * @throws org.springframework.web.client.RestClientException if an error occurs while making the request
     */
    public static String post(String url, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
        );
        return response.getBody();
    }
}
