package dev.taariqghansar.recordingmanagementservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityConfigTest.ProbeController.class)
@Import({SecurityConfig.class, SecurityConfigTest.ProbeController.class})
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analystCanAccessOnlyTheRecordingDownloadEndpoint() throws Exception {
        mockMvc.perform(get("/recording-sessions/device/device-1")
                        .with(httpBasic("analyst", "analystpassword")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/device-locations")
                        .with(httpBasic("analyst", "analystpassword")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/recording-sessions/device/device-1")
                        .with(httpBasic("analyst", "analystpassword")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/v3/api-docs/admin")
                        .with(httpBasic("analyst", "analystpassword")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessOtherEndpoints() throws Exception {
        mockMvc.perform(get("/device-locations")
                        .with(httpBasic("admin", "adminpassword")))
                .andExpect(status().isOk());
    }

    @RestController
    public static class ProbeController {

        @GetMapping("/recording-sessions/device/{deviceId}")
        String recording(@PathVariable String deviceId) {
            return deviceId;
        }

        @GetMapping("/device-locations")
        String locations() {
            return "locations";
        }
    }
}
