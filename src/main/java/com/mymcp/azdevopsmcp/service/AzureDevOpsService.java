package com.mymcp.azdevopsmcp.service;

import com.mymcp.azdevopsmcp.config.AzureDevOpsConfig;
import com.mymcp.azdevopsmcp.exception.ValidationException;
import com.mymcp.azdevopsmcp.model.UserStory;
import com.mymcp.azdevopsmcp.model.WiqlResponse;
import com.mymcp.azdevopsmcp.model.WorkItemBatchResponse;
import com.mymcp.azdevopsmcp.util.WebClientUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for handling Azure DevOps operations related to User Stories.
 * Provides methods for CRUD operations, querying, and managing user stories.
 */
@Service
public class AzureDevOpsService {
    private static final String WORK_ITEM_TYPE = "User Story";
    private static final String API_VERSION = "7.1-preview.3";
    private static final String API_VERSION_WIQL = "7.1-preview.2";
    
    private final WebClient webClient;
    private final AzureDevOpsConfig config;

    @Autowired
    public AzureDevOpsService(AzureDevOpsConfig config) {
        this(config, WebClientUtil.createWebClient(
            String.format("https://dev.azure.com/%s", config.getOrganization()),
            config.getPat()
        ));
        validateConfig();
    }

    private void validateConfig() {
        List<String> errors = new ArrayList<>();
        if (StringUtils.isBlank(config.getOrganization())) {
            errors.add("Azure DevOps organization is not configured");
        }
        if (StringUtils.isBlank(config.getProject())) {
            errors.add("Azure DevOps project is not configured");
        }
        if (StringUtils.isBlank(config.getPat())) {
            errors.add("Personal Access Token (PAT) is not configured");
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Invalid configuration: " + String.join(", ", errors));
        }
    }

    /**
     * Package-private constructor for testing purposes.
     */
    AzureDevOpsService(AzureDevOpsConfig config, WebClient webClient) {
        this.config = Objects.requireNonNull(config, "AzureDevOpsConfig cannot be null");
        this.webClient = Objects.requireNonNull(webClient, "WebClient cannot be null");
    }

    /**
     * Get user stories for the next iteration
     * @return Flux of UserStory objects for the next iteration
     */
    public Flux<UserStory> getNextIterationUserStories() {
        String wiqlQuery = String.format("""
            {
                "query": "SELECT [System.Id], [System.Title], [System.State], [System.IterationPath], [System.Description] \n                         FROM WorkItems \n                         WHERE [System.WorkItemType] = '%s' \n                         AND [System.IterationPath] = @CurrentIteration \n                         ORDER BY [System.Id]"
            }
            """, WORK_ITEM_TYPE);

        return executeWiqlQuery(wiqlQuery);
    }

    /**
     * Get user stories for a specific iteration
     * @param iterationId The iteration ID or path
     * @return Flux of UserStory objects
     */
    public Flux<UserStory> getUserStoriesByIteration(String iterationId) {
        validateIterationId(iterationId);
        
        String wiqlQuery = String.format("""
            {
                "query": "SELECT [System.Id], [System.Title], [System.State], [System.IterationPath], [System.Description] \n                         FROM WorkItems \n                         WHERE [System.WorkItemType] = '%s' \n                         AND [System.IterationPath] = '%s' \n                         ORDER BY [System.Id]"
            }
            """, WORK_ITEM_TYPE, escapeJson(iterationId));

        return executeWiqlQuery(wiqlQuery);
    }

    /**
     * Get a specific user story by ID
     * @param userStoryId The ID of the user story
     * @return Mono containing the UserStory, or empty if not found
     */
    public Mono<UserStory> getUserStoryById(String userStoryId) {
        validateUserStoryId(userStoryId);
        
        return webClient.get()
            .uri("/{project}/_apis/wit/workitems/{id}?$expand=all&api-version={version}", 
                config.getProject(), userStoryId, API_VERSION)
            .retrieve()
            .bodyToMono(WorkItemBatchResponse.WorkItem.class)
            .map(workItem -> {
                UserStory userStory = new UserStory();
                userStory.setId(workItem.getId());
                WorkItemBatchResponse.WorkItemFields fields = workItem.getFields();
                if (fields != null) {
                    userStory.setTitle(fields.getSystemTitle());
                    userStory.setState(fields.getSystemState());
                    userStory.setIterationPath(fields.getSystemIterationPath());
                    userStory.setDescription(fields.getSystemDescription());
                }
                return userStory;
            });
    }

    /**
     * Create a new user story
     * @param userStory The user story to create
     * @return Mono containing the created UserStory
     */
    public Mono<UserStory> createUserStory(UserStory userStory) {
        validateUserStory(userStory);
        
        List<Map<String, Object>> patchDocument = new ArrayList<>();
        patchDocument.add(createFieldOperation("add", "/fields/System.Title", userStory.getTitle()));
        patchDocument.add(createFieldOperation("add", "/fields/System.Description", userStory.getDescription()));
        
        if (StringUtils.isNotBlank(userStory.getState())) {
            patchDocument.add(createFieldOperation("add", "/fields/System.State", userStory.getState()));
        }
        
        if (StringUtils.isNotBlank(userStory.getIterationPath())) {
            patchDocument.add(createFieldOperation("add", "/fields/System.IterationPath", userStory.getIterationPath()));
        }
        
        return webClient.post()
            .uri("/{project}/_apis/wit/workitems/$User%20Story?api-version={version}",
                config.getProject(), API_VERSION)
            .bodyValue(patchDocument)
            .retrieve()
            .bodyToMono(WorkItemBatchResponse.WorkItem.class)
            .map(workItem -> {
                UserStory createdUserStory = new UserStory();
                createdUserStory.setId(workItem.getId());
                WorkItemBatchResponse.WorkItemFields fields = workItem.getFields();
                if (fields != null) {
                    createdUserStory.setTitle(fields.getSystemTitle());
                    createdUserStory.setState(fields.getSystemState());
                    createdUserStory.setIterationPath(fields.getSystemIterationPath());
                    createdUserStory.setDescription(fields.getSystemDescription());
                }
                return createdUserStory;
            });
    }

    /**
     * Create a user story from a template
     * @param templateId The ID of the template to use
     * @param templateParameters Parameters for the template
     * @return Mono containing the created UserStory
     */
    public Mono<UserStory> createUserStoryFromTemplate(String templateId, Map<String, Object> templateParameters) {
        if (StringUtils.isBlank(templateId)) {
            return Mono.error(new ValidationException("Template ID cannot be empty"));
        }
        
        // First get the template
        return webClient.get()
            .uri("/{project}/_apis/work/processes/{processId}/workitemtypes/User%20Story/layout/pages?expand=all&api-version={version}",
                config.getProject(), templateId, API_VERSION)
            .retrieve()
            .bodyToMono(Map.class)
            .flatMap(template -> {
                // Apply template parameters and create user story
                UserStory userStory = new UserStory();
                userStory.setTitle((String) templateParameters.getOrDefault("title", ""));
                userStory.setDescription((String) templateParameters.getOrDefault("description", ""));
                // Apply other template-specific mappings
                
                return createUserStory(userStory);
            });
    }

    /**
     * Update an existing user story
     * @param userStoryId The ID of the user story to update
     * @param updates Map of fields to update
     * @return Mono containing the updated UserStory
     */
    public Mono<UserStory> updateUserStory(String userStoryId, Map<String, Object> updates) {
        validateUserStoryId(userStoryId);
        if (updates == null || updates.isEmpty()) {
            return Mono.error(new ValidationException("No updates provided"));
        }

        List<Map<String, Object>> patchDocument = updates.entrySet().stream()
            .filter(entry -> entry.getValue() != null)
            .map(entry -> createFieldOperation("replace",
                "/fields/" + entry.getKey(),
                String.valueOf(entry.getValue())))
            .collect(Collectors.toList());

        if (patchDocument.isEmpty()) {
            return Mono.error(new ValidationException("No valid updates provided"));
        }

        return webClient.patch()
            .uri("/{project}/_apis/wit/workitems/{id}?api-version={version}",
                config.getProject(), userStoryId, API_VERSION)
            .bodyValue(patchDocument)
            .retrieve()
            .bodyToMono(WorkItemBatchResponse.WorkItem.class)
            .map(workItem -> {
                UserStory updatedUserStory = new UserStory();
                updatedUserStory.setId(workItem.getId());
                WorkItemBatchResponse.WorkItemFields fields = workItem.getFields();
                if (fields != null) {
                    updatedUserStory.setTitle(fields.getSystemTitle());
                    updatedUserStory.setState(fields.getSystemState());
                    updatedUserStory.setIterationPath(fields.getSystemIterationPath());
                    updatedUserStory.setDescription(fields.getSystemDescription());
                }
                return updatedUserStory;
            });
    }

    /**
     * Reorder user stories in the backlog
     * @param userStoryIds List of user story IDs in the new order
     * @return Mono<Void> that completes when the operation is done
     */
    public Mono<Void> reorderUserStories(List<String> userStoryIds) {
        if (CollectionUtils.isEmpty(userStoryIds)) {
            return Mono.error(new ValidationException("User story IDs cannot be empty"));
        }
        
        // Convert string IDs to integers for the API
        List<Map<String, Object>> patchDocument = new ArrayList<>();
        for (int i = 0; i < userStoryIds.size(); i++) {
            patchDocument.add(Map.of(
                "op", "add",
                "path", "/fields/Microsoft.VSTS.Common.BacklogPriority",
                "value", i + 1
            ));
        }
        
        // Execute updates in sequence
        return Flux.fromIterable(userStoryIds)
            .flatMap(id -> webClient.patch()
                .uri("/{project}/_apis/wit/workitems/{id}?api-version={version}",
                    config.getProject(), id, API_VERSION)
                .bodyValue(patchDocument)
                .retrieve()
                .bodyToMono(Void.class))
            .then();
    }

    /**
     * Get user stories by state
     * @param state The state to filter by
     * @return Flux of UserStory objects
     */
    public Flux<UserStory> getUserStoriesByState(String state) {
        if (StringUtils.isBlank(state)) {
            return Flux.error(new ValidationException("State cannot be empty"));
        }
        
        String wiqlQuery = String.format("""
            {
                "query": "SELECT [System.Id], [System.Title], [System.State], [System.IterationPath], [System.Description] \n                         FROM WorkItems \n                         WHERE [System.WorkItemType] = '%s' \n                         AND [System.State] = '%s' \n                         ORDER BY [System.Id]"
            }
            """, WORK_ITEM_TYPE, escapeJson(state));

        return executeWiqlQuery(wiqlQuery);
    }

    /**
     * Get user stories assigned to a specific team member
     * @param assignee The team member's email or display name
     * @return Flux of UserStory objects
     */
    public Flux<UserStory> getUserStoriesByAssignee(String assignee) {
        if (StringUtils.isBlank(assignee)) {
            return Flux.error(new ValidationException("Assignee cannot be empty"));
        }
        
        String wiqlQuery = String.format("""
            {
                "query": "SELECT [System.Id], [System.Title], [System.State], [System.IterationPath], [System.Description] \n                         FROM WorkItems \n                         WHERE [System.WorkItemType] = '%s' \n                         AND [System.AssignedTo] = '%s' \n                         ORDER BY [System.Id]"
            }
            """, WORK_ITEM_TYPE, escapeJson(assignee));

        return executeWiqlQuery(wiqlQuery);
    }

    /**
     * Get user stories with a specific tag
     * @param tag The tag to filter by
     * @return Flux of UserStory objects
     */
    public Flux<UserStory> getUserStoriesByTag(String tag) {
        if (StringUtils.isBlank(tag)) {
            return Flux.error(new ValidationException("Tag cannot be empty"));
        }
        
        String wiqlQuery = String.format("""
            {
                "query": "SELECT [System.Id], [System.Title], [System.State], [System.IterationPath], [System.Description] \n                         FROM WorkItems \n                         WHERE [System.WorkItemType] = '%s' \n                         AND [System.Tags] CONTAINS '%s' \n                         ORDER BY [System.Id]"
            }
            """, WORK_ITEM_TYPE, escapeJson(tag));

        return executeWiqlQuery(wiqlQuery);
    }

    // Helper method to execute WIQL queries
    private Flux<UserStory> executeWiqlQuery(String wiqlQuery) {
        return webClient.post()
            .uri("/{project}/_apis/wit/wiql?api-version={version}", 
                config.getProject(), API_VERSION_WIQL)
            .bodyValue(wiqlQuery)
            .retrieve()
            .bodyToMono(WiqlResponse.class)
            .flatMapMany(response -> {
                if (response.getWorkItems() == null || response.getWorkItems().isEmpty()) {
                    return Flux.empty();
                }
                
                // Get work item details in batches of 200 (Azure DevOps limit)
                return Flux.fromIterable(response.getWorkItems())
                    .map(workItem -> String.valueOf(workItem.getId()))
                    .buffer(200)
                    .flatMap(this::getWorkItemsBatch);
            });
    }

    // Helper method to get work items in batches
    private Flux<UserStory> getWorkItemsBatch(List<String> workItemIds) {
        if (workItemIds.isEmpty()) {
            return Flux.empty();
        }
        
        String ids = String.join(",", workItemIds);
        return webClient.get()
            .uri("/{project}/_apis/wit/workitems?ids={ids}&$expand=all&api-version={version}",
                config.getProject(), ids, API_VERSION)
            .retrieve()
            .bodyToMono(WorkItemBatchResponse.class)
            .flatMapMany(response -> {
                if (response.getValue() == null) {
                    return Flux.empty();
                }
                return Flux.fromIterable(response.getValue())
                    .map(this::mapToUserStory);
            });
    }

    // Helper method to map Azure DevOps response to UserStory
    private UserStory mapToUserStory(WorkItemBatchResponse.WorkItem workItem) {
        if (workItem == null || workItem.getFields() == null) {
            return null;
        }
        
        WorkItemBatchResponse.WorkItemFields fields = workItem.getFields();
        UserStory userStory = new UserStory();
        userStory.setId(workItem.getId());
        userStory.setTitle(fields.getSystemTitle());
        userStory.setState(fields.getSystemState());
        userStory.setIterationPath(fields.getSystemIterationPath());
        userStory.setDescription(fields.getSystemDescription());
        
        return userStory;
    }

    // Helper method to create field operations for PATCH requests
    private Map<String, Object> createFieldOperation(String op, String path, Object value) {
        return Map.of(
            "op", op,
            "path", path,
            "value", value != null ? value : ""
        );
    }

    // Validation methods
    private void validateUserStory(UserStory userStory) {
        if (userStory == null) {
            throw new ValidationException("User story cannot be null");
        }
        if (StringUtils.isBlank(userStory.getTitle())) {
            throw new ValidationException("User story title cannot be empty");
        }
    }

    private void validateUserStoryId(String userStoryId) {
        if (StringUtils.isBlank(userStoryId)) {
            throw new ValidationException("User story ID cannot be empty");
        }
        try {
            Integer.parseInt(userStoryId);
        } catch (NumberFormatException e) {
            throw new ValidationException("User story ID must be a number");
        }
    }

    private void validateIterationId(String iterationId) {
        if (StringUtils.isBlank(iterationId)) {
            throw new ValidationException("Iteration ID cannot be empty");
        }
    }

    // Helper method to escape JSON strings
    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\b", "\\b")
                   .replace("\f", "\\f")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
