package com.mymcp.azdevopsmcp.service;

import com.mymcp.azdevopsmcp.config.AzureDevOpsConfig;
import com.mymcp.azdevopsmcp.model.UserStory;
import com.mymcp.azdevopsmcp.model.WiqlResponse;
import com.mymcp.azdevopsmcp.model.WorkItemBatchResponse;
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AzureDevOpsServiceTest {

    private AzureDevOpsService azureDevOpsService;
    private WebClient webClient;
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    private WebClient.RequestBodySpec requestBodySpec;
    private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    private WebClient.ResponseSpec responseSpec;
    private AzureDevOpsConfig config;

    @BeforeEach
    @SuppressWarnings({"unchecked", "rawtypes"})
    void setUp() {
        // Create mock objects
        webClient = Mockito.mock(WebClient.class);
        requestBodyUriSpec = Mockito.mock(WebClient.RequestBodyUriSpec.class);
        requestHeadersUriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        requestBodySpec = Mockito.mock(WebClient.RequestBodySpec.class);
        requestHeadersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        // Initialize config with test values
        config = new AzureDevOpsConfig();
        config.setOrganization("test-org");
        config.setProject("test-project");
        config.setPat("test-pat");

        // Set up the mock WebClient with raw types to avoid type safety issues
        when(((WebClient) webClient).get())
            .thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
            
        when(((WebClient) webClient).post())
            .thenReturn((WebClient.RequestBodyUriSpec) requestBodyUriSpec);
        
        // Common mock configurations with raw types
        when(((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec)
            .uri(anyString(), anyString(), anyString(), anyString()))
            .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
            
        when(((WebClient.RequestBodyUriSpec) requestBodyUriSpec)
            .uri(anyString()))
            .thenReturn((WebClient.RequestBodySpec) requestBodySpec);
            
        when(((WebClient.RequestBodySpec) requestBodySpec)
            .header(anyString(), anyString()))
            .thenReturn((WebClient.RequestBodySpec) requestBodySpec);
            
        when(((WebClient.RequestBodySpec) requestBodySpec)
            .bodyValue(any()))
            .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
            
        when(((WebClient.RequestHeadersSpec) requestHeadersSpec)
            .retrieve())
            .thenReturn(responseSpec);

        // Create the service with the test config and mock WebClient
        azureDevOpsService = new AzureDevOpsService(config, webClient);
    }

    @Test
    void getUserStoryById_ShouldReturnUserStory_WhenIdExists() {
        // Arrange
        String storyId = "123";
        WorkItemBatchResponse.WorkItem mockWorkItem = createMockWorkItem();
        
        // Mock the response
        when(responseSpec.bodyToMono(WorkItemBatchResponse.WorkItem.class))
            .thenReturn(Mono.just(mockWorkItem));
            
        // Act
        Mono<UserStory> result = azureDevOpsService.getUserStoryById(storyId);
        
        // Assert
        StepVerifier.create(result)
            .expectNextMatches(userStory -> 
                userStory.getId() == 123 && 
                "Test User Story".equals(userStory.getTitle()) &&
                "New".equals(userStory.getState()) &&
                "Test Project\\Iteration 1".equals(userStory.getIterationPath()) &&
                "Test Description".equals(userStory.getDescription()))
            .verifyComplete();
            
        // Verify the WebClient was called with the expected parameters
        verify(webClient).get();
        verify(requestHeadersUriSpec).uri(
            "/{project}/_apis/wit/workitems/{id}?$expand=all&api-version={version}",
            "test-project",
            storyId,
            "7.1-preview.3"
        );
        verify(requestHeadersSpec).retrieve();
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void getUserStoriesByState_ShouldReturnFilteredStories() {
        // Arrange
        String state = "Active";
        
        // Mock WIQL response
        WiqlResponse mockWiqlResponse = new WiqlResponse();
        WiqlResponse.WorkItemReference workItemRef = new WiqlResponse.WorkItemReference();
        workItemRef.setId(123);
        workItemRef.setUrl("https://dev.azure.com/test-org/test-project/_apis/wit/workItems/123");
        mockWiqlResponse.setWorkItems(Arrays.asList(workItemRef));
        
        // Mock work item batch response
        WorkItemBatchResponse.WorkItem mockWorkItem = createMockWorkItem();
        mockWorkItem.getFields().setSystemState("Active"); // Set state to match our filter
        WorkItemBatchResponse mockBatchResponse = new WorkItemBatchResponse();
        mockBatchResponse.setValue(Arrays.asList(mockWorkItem));
        
        // Set up mock responses
        when(responseSpec.bodyToMono(WiqlResponse.class))
            .thenReturn(Mono.just(mockWiqlResponse));
        when(responseSpec.bodyToMono(WorkItemBatchResponse.class))
            .thenReturn(Mono.just(mockBatchResponse));
            
        // Act
        Flux<UserStory> result = azureDevOpsService.getUserStoriesByState(state);
        
        // Assert
        StepVerifier.create(result)
            .expectNextMatches(userStory -> 
                userStory.getId() == 123 && 
                "Test User Story".equals(userStory.getTitle()) &&
                "Active".equals(userStory.getState()))
            .verifyComplete();
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void createUserStory_ShouldReturnCreatedUserStory_WhenValidInput() {
        // Arrange
        UserStory newUserStory = new UserStory();
        newUserStory.setTitle("New Test Story");
        newUserStory.setDescription("Test Description");
        newUserStory.setState("New");
        newUserStory.setIterationPath("Test Project\\Iteration 1");
        
        // Mock response
        WorkItemBatchResponse.WorkItem mockResponse = new WorkItemBatchResponse.WorkItem();
        mockResponse.setId(124);
        mockResponse.setRev(1);
        WorkItemBatchResponse.WorkItemFields fields = new WorkItemBatchResponse.WorkItemFields();
        fields.setSystemTitle("New Test Story");
        fields.setSystemState("New");
        fields.setSystemIterationPath("Test Project\\Iteration 1");
        fields.setSystemDescription("Test Description");
        mockResponse.setFields(fields);
        
        when(responseSpec.bodyToMono(WorkItemBatchResponse.WorkItem.class))
            .thenReturn(Mono.just(mockResponse));
        
        // Act
        Mono<UserStory> result = azureDevOpsService.createUserStory(newUserStory);
        
        // Assert
        StepVerifier.create(result)
            .expectNextMatches(createdStory -> 
                createdStory.getId() == 124 &&
                "New Test Story".equals(createdStory.getTitle()) &&
                "New".equals(createdStory.getState()) &&
                "Test Project\\Iteration 1".equals(createdStory.getIterationPath()) &&
                "Test Description".equals(createdStory.getDescription()))
            .verifyComplete();
    }

    // Helper methods to create test data
    private WorkItemBatchResponse.WorkItem createMockWorkItem() {
        WorkItemBatchResponse.WorkItem workItem = new WorkItemBatchResponse.WorkItem();
        workItem.setId(123);
        workItem.setRev(1);
        
        WorkItemBatchResponse.WorkItemFields fields = new WorkItemBatchResponse.WorkItemFields();
        fields.setSystemTitle("Test User Story");
        fields.setSystemState("New");
        fields.setSystemIterationPath("Test Project\\Iteration 1");
        fields.setSystemDescription("Test Description");
        
        workItem.setFields(fields);
        workItem.setUrl("https://dev.azure.com/test-org/test-project/_apis/wit/workItems/123");
        
        return workItem;
    }
}
