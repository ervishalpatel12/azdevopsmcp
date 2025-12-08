package com.mymcp.azdevopsmcp;

import com.mymcp.azdevopsmcp.config.AzureDevOpsConfig;
import com.mymcp.azdevopsmcp.controller.UserStoryMcpController;
import com.mymcp.azdevopsmcp.model.PromptRequest;
import com.mymcp.azdevopsmcp.model.UserStory;
import com.mymcp.azdevopsmcp.service.AzureDevOpsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

import java.util.Arrays;

@WebFluxTest(UserStoryMcpController.class)
@Import({AzureDevOpsConfig.class})
class AzdevopsmcpApplicationTests {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private AzureDevOpsService azureDevOpsService;

    private UserStory createMockUserStory(int id, String title, String state) {
        UserStory story = new UserStory();
        story.setId(id);
        story.setTitle(title);
        story.setState(state);
        story.setIterationPath("Project\\Sprint 1");
        story.setDescription("Test Description " + id);
        return story;
    }

    @BeforeEach
    void setup() {
        // Mock user stories data
        UserStory story1 = createMockUserStory(1, "Implement Login", "New");
        UserStory story2 = createMockUserStory(2, "Create Dashboard", "Active");

        // Setup mock service response
        Mockito.when(azureDevOpsService.getNextIterationUserStories())
                .thenReturn(Flux.fromIterable(Arrays.asList(story1, story2)));
    }

    @Test
    void testGetNextIterationUserStories() {
        PromptRequest request = new PromptRequest();
        request.setPrompt("Show me the user stories for the next iteration");

        webTestClient.post()
                .uri("/api/prompt")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.body.content").exists()
                .jsonPath("$.body.content").value(content -> {
                    assert content.toString().contains("ID: 1");
                    assert content.toString().contains("Title: Implement Login");
                    assert content.toString().contains("State: New");
                    assert content.toString().contains("ID: 2");
                    assert content.toString().contains("Title: Create Dashboard");
                    assert content.toString().contains("State: Active");
                });
    }

    @Test
    void testInvalidPrompt() {
        PromptRequest request = new PromptRequest();
        request.setPrompt("What is the weather today?");

        webTestClient.post()
                .uri("/api/prompt")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.body.content").exists()
                .jsonPath("$.body.content").value(content -> {
                    assert content.toString().contains("I can help you retrieve user stories");
                });
    }
}
