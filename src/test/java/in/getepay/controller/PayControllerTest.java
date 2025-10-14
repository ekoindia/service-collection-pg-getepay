package in.getepay.controller;

import org.junit.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit test class for {@code PayController}.
 * <p>
 * This class tests the REST endpoints of the PayController using Spring's {@link MockMvc}
 * to simulate HTTP requests and validate responses without starting the full server.
 * </p>
 * <p>
 * Annotations used:
 * <ul>
 *     <li>{@link RunWith} - Specifies {@link SpringRunner} to provide Spring test context support.</li>
 *     <li>{@link SpringBootTest} - Boots the full application context for integration testing.</li>
 *     <li>{@link AutoConfigureMockMvc} - Auto-configures MockMvc for testing REST endpoints.</li>
 *     <li>{@link ActiveProfiles}("test") - Uses the "test" Spring profile.</li>
 *     <li>{@link Transactional} - Wraps each test in a transaction that will be rolled back.</li>
 *     <li>{@link Rollback}(true) - Ensures database changes are rolled back after each test.</li>
 * </ul>
 * </p>
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Rollback(true)
public class PayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testPayEndpoint() throws Exception {
        String requestJson = "{ \"amount\": \"101.0\", \"ekoTrxnid\": \"12345\", \"userCode\": \"TEST123\" }";

        mockMvc.perform(post("/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").exists());
    }
}
