package dev.erizo.firewall.validator;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationControllerTest {

    private static final String VERSION = WaveSetVersion.of(new JsonContentSource().loadWaves("treehouse-grove"));

    @Autowired
    private MockMvc mvc;

    @Test
    void validate_towerOffABuildSpot_answersNotValid() throws Exception {
        String body = """
                {"mapId":"treehouse-grove","seed":0,"mode":"standard","waveSetVersion":"%s",
                 "scoreMultiplier":1.0,"clientScore":6100,
                 "commands":[{"tick":0,"type":"PLACE_TOWER","position":{"x":0,"y":0},"tower":"SPIKE_WALL"}]}
                """.formatted(VERSION);

        mvc.perform(post("/api/v1/validations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false));
    }
}
