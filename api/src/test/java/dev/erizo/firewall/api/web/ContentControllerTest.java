package dev.erizo.firewall.api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.FakeContent;
import dev.erizo.firewall.application.GetContentUseCase;
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContentController.class)
@Import({SecurityConfig.class, JwtConfiguration.class, ContentControllerTest.Content.class})
class ContentControllerTest {

    @TestConfiguration
    static class Content {

        @Bean
        GetContentUseCase getContent() {
            FakeContent content = new FakeContent();
            return new GetContentUseCase(content, content);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void maps_listsTheEasiestLevelFirst() throws Exception {
        mvc.perform(get("/api/v1/maps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(FakeContent.EASY_MAP));
    }

    @Test
    void maps_writesTheDifficultyInLowercase() throws Exception {
        mvc.perform(get("/api/v1/maps")).andExpect(jsonPath("$.content[0].difficulty").value("easy"));
    }

    @Test
    void maps_defaultPage_holdsTwentyItemsAtMost() throws Exception {
        mvc.perform(get("/api/v1/maps"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void maps_pageOfOne_countsEveryLevel() throws Exception {
        mvc.perform(get("/api/v1/maps").param("page", "1").param("size", "1"))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(FakeContent.MEDIUM_MAP))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void map_returnsTheRowsWithBuildSpots() throws Exception {
        mvc.perform(get("/api/v1/maps/" + FakeContent.EASY_MAP))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[1]").value("BBBBBBBBBBBB"))
                .andExpect(jsonPath("$.startingBits").value(100));
    }

    @Test
    void waves_returnsThePageOfWaves() throws Exception {
        mvc.perform(get("/api/v1/maps/" + FakeContent.EASY_MAP + "/waves").param("size", "3"))
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].groups[0].enemyType").value("wormy"))
                .andExpect(jsonPath("$.totalElements").value(FakeContent.WAVES));
    }

    @Test
    void towers_namesEachTowerOnTheWire() throws Exception {
        mvc.perform(get("/api/v1/towers"))
                .andExpect(jsonPath("$.content[0].id").value("spike-wall"))
                .andExpect(jsonPath("$.content[0].name").value("Spike Wall"))
                .andExpect(jsonPath("$.content[0].cost").value(40));
    }

    @Test
    void towers_listTheUpgrades() throws Exception {
        mvc.perform(get("/api/v1/towers"))
                .andExpect(jsonPath("$.content[0].upgrades[1].id").value("double-shot"))
                .andExpect(jsonPath("$.content[0].upgrades[1].cost").value(50));
    }
}
