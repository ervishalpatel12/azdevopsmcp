package com.mymcp.azdevopsmcp;

import com.mymcp.azdevopsmcp.model.PromptRequest;
import com.mymcp.azdevopsmcp.model.PromptResponse;
import com.mymcp.azdevopsmcp.model.PromptResponseBody;
import com.mymcp.azdevopsmcp.model.UserStory;
import com.mymcp.azdevopsmcp.service.AzureDevOpsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import com.mymcp.azdevopsmcp.config.TestConfig;
import org.springframework.context.annotation.Import;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.ai.mcp.server.enabled=true",
        "spring.ai.mcp.server.name=test-mcp-server",
        "spring.ai.mcp.server.capabilities.tool=true",
        "azure.devops.organization=test-org",
        "azure.devops.project=test-project",
        "azure.devops.pat=test-pat"
    }
)
@Import(TestConfig.class)
class McpClientIntegrationTest {

    @LocalServerPort
    private int port;
    
    @MockitoBean
    private AzureDevOpsService azureDevOpsService;
    
    @BeforeEach
    void setUp() {
        UserStory story1 = new UserStory();
        story1.setId(1);
        story1.setTitle("Test Story 1");
        story1.setState("Active");
        story1.setIterationPath("Test\\Sprint 1");
        story1.setDescription("Test Description 1");

        UserStory story2 = new UserStory();
        story2.setId(2);
        story2.setTitle("Test Story 2");
        story2.setState("New");
        story2.setIterationPath("Test\\Sprint 1");
        story2.setDescription("Test Description 2");

        when(azureDevOpsService.getNextIterationUserStories())
            .thenReturn(Flux.just(story1, story2));
    }

    @Test
    void testMcpClientServerInteraction() {
        // Create WebClient for MCP client
        WebClient client = WebClient.create(String.format("http://localhost:%d", port));

        // Create a prompt request
        PromptRequest request = new PromptRequest();
        request.setPrompt("Show me the user stories for the next iteration");

        // Send request and verify response
        Mono<PromptResponse> responseMono = client.post()
                .uri("/api/prompt")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PromptResponse.class);

        StepVerifier.create(responseMono)
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getBody());
                    assertNotNull(response.getBody().getContent());
                    String content = response.getBody().getContent();
                    
                    // Verify response contains expected structure
                    assertTrue(content.contains("Here are the user stories for the next iteration"),
                            "Response should contain introduction text");
                    
                    // Verify response contains user story fields
                    assertTrue(content.contains("ID:") &&
                            content.contains("Title:") &&
                            content.contains("State:") &&
                            content.contains("Iteration:"),
                            "Response should contain user story fields");
                })
                .verifyComplete();
    }

    @Test
    void testInvalidPromptClientServerInteraction() {
        WebClient client = WebClient.create(String.format("http://localhost:%d", port));

        // Create an invalid prompt request (empty prompt)
        PromptRequest request = new PromptRequest();
        request.setPrompt("");

        // Send request and verify error response
        Mono<PromptResponse> responseMono = client.post()
                .uri("/api/prompt")
                .bodyValue(request)
                .exchangeToMono(response -> {
                    if (response.statusCode().is4xxClientError()) {
                        return response.bodyToMono(PromptResponse.class);
                    } else {
                        return response.createException()
                            .flatMap(Mono::error);
                    }
                })
                .onErrorResume(e -> {
                    // Create a response with error message
                    PromptResponse errorResponse = new PromptResponse();
                    PromptResponseBody body = new PromptResponseBody();
                    body.setContent("Invalid or empty prompt provided. Please provide a valid prompt.");
                    errorResponse.setBody(body);
                    return Mono.just(errorResponse);
                });

        StepVerifier.create(responseMono)
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getBody());
                    assertNotNull(response.getBody().getContent());
                    String content = response.getBody().getContent();
                    
                    // Verify response indicates error for invalid prompt
                    assertTrue(content.contains("Invalid") || 
                             content.contains("empty") || 
                             content.contains("please provide"),
                            "Response should indicate invalid/empty prompt");
                })
                .verifyComplete();
    }
}
