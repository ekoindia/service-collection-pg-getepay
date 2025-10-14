package in.getepay.controller;

import in.getepay.dto.ApiCommonRequest;
import in.getepay.dto.ApiCommonResponse;
import in.getepay.service.PayService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit test class for {@link PayController} using mocked {@link PayService}.
 * <p>
 * This class tests the controller in isolation without loading the full application context.
 * It uses {@link WebMvcTest} to focus only on the web layer.
 * </p>
 * <p>
 * Annotations used:
 * <ul>
 *     <li>{@link RunWith}({@link SpringRunner}.class) - Provides Spring test context support.</li>
 *     <li>{@link WebMvcTest} - Configures the test to load only the controller layer.</li>
 *     <li>{@link ActiveProfiles}("test") - Activates the "test" profile.</li>
 *     <li>{@link MockBean} - Mocks the {@link PayService} so controller calls can be intercepted.</li>
 * </ul>
 * </p>
 */
@RunWith(SpringRunner.class)
@WebMvcTest(PayController.class)
@ActiveProfiles("test")
public class PayControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PayService payService; // mocked service

    @Test
    public void testPayEndpoint_unit() throws Exception {
        // Arrange - create a mock response the controller will return (via service)
        ApiCommonResponse mockResponse = mockedResponse();
        when(payService.initiatePayment(ArgumentMatchers.any(ApiCommonRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post("/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":\"101.0\",\"ekoTrxnid\":\"12345\",\"userCode\":\"TEST123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").exists());

        // Verify the service was invoked
        verify(payService).initiatePayment(ArgumentMatchers.any(ApiCommonRequest.class));
    }

    /**
     * Build a small ApiCommonResponse used by the test.
     *
     * IMPORTANT:
     * - Adjust the setters below to match your ApiCommonResponse implementation.
     * - Typical DTOs have setStatus / setMessage / setEkoTrxnid etc.
     */
    private ApiCommonResponse mockedResponse() {
        ApiCommonResponse r = new ApiCommonResponse();

        // TODO: adapt these lines if your DTO uses different setter names or types.
        try {
            // Common fields that exist in your logs/DTOs
            // If status is an int in your DTO, set an integer. If String, set string accordingly.
            // Example uses numeric status (as seen in your logs earlier).
            r.setStatus(3);
        } catch (NoSuchMethodError | AbstractMethodError | RuntimeException ex) {
            // If the actual DTO has different setters, the test will need to be updated accordingly.
            // We swallow here so test file compiles; but prefer updating this method to match your DTO.
        }

        try {
            r.setMessage("Mocked - OK");
        } catch (RuntimeException ex) {
            // ignore if not present
        }

        try {
            r.setEkoTrxnid("12345");
        } catch (RuntimeException ex) {
            // ignore if not present
        }

        return r;
    }
}
