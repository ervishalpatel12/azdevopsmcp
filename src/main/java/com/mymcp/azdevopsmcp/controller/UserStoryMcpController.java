package com.mymcp.azdevopsmcp.controller;

import com.mymcp.azdevopsmcp.model.*;
import com.mymcp.azdevopsmcp.service.AzureDevOpsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-stories")
public class UserStoryMcpController {

    private final AzureDevOpsService azureDevOpsService;

    public UserStoryMcpController(AzureDevOpsService azureDevOpsService) {
        this.azureDevOpsService = azureDevOpsService;
    }

    // Get all user stories for a specific iteration
    @GetMapping("/iteration/{iterationId}")
    public Mono<ResponseEntity<List<UserStory>>> getUserStoriesByIteration(
            @PathVariable String iterationId) {
        return azureDevOpsService.getUserStoriesByIteration(iterationId)
                .collectList()
                .map(ResponseEntity::ok);
    }

    // Get a specific user story by ID
    @GetMapping("/{userStoryId}")
    public Mono<ResponseEntity<UserStory>> getUserStoryById(
            @PathVariable String userStoryId) {
        return azureDevOpsService.getUserStoryById(userStoryId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Create a new user story
    @PostMapping
    public Mono<ResponseEntity<UserStory>> createUserStory(
            @RequestBody UserStory userStory) {
        return azureDevOpsService.createUserStory(userStory)
                .map(ResponseEntity::ok);
    }

    // Create a user story from a template
    @PostMapping("/from-template")
    public Mono<ResponseEntity<UserStory>> createUserStoryFromTemplate(
            @RequestParam String templateId,
            @RequestBody Map<String, Object> templateParameters) {
        return azureDevOpsService.createUserStoryFromTemplate(templateId, templateParameters)
                .map(ResponseEntity::ok);
    }

    // Update a user story
    @PutMapping("/{userStoryId}")
    public Mono<ResponseEntity<UserStory>> updateUserStory(
            @PathVariable String userStoryId,
            @RequestBody Map<String, Object> updates) {
        return azureDevOpsService.updateUserStory(userStoryId, updates)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Update the order of user stories in the backlog
    @PostMapping("/reorder")
    public Mono<ResponseEntity<Void>> reorderUserStories(
            @RequestBody List<String> userStoryIds) {
        return azureDevOpsService.reorderUserStories(userStoryIds)
                .then(Mono.just(ResponseEntity.ok().build()));
    }

    // Get user stories by state
    @GetMapping("/state/{state}")
    public Mono<ResponseEntity<List<UserStory>>> getUserStoriesByState(
            @PathVariable String state) {
        return azureDevOpsService.getUserStoriesByState(state)
                .collectList()
                .map(ResponseEntity::ok);
    }

    // Get user stories assigned to a specific team member
    @GetMapping("/assigned-to/{assignee}")
    public Mono<ResponseEntity<List<UserStory>>> getUserStoriesByAssignee(
            @PathVariable String assignee) {
        return azureDevOpsService.getUserStoriesByAssignee(assignee)
                .collectList()
                .map(ResponseEntity::ok);
    }

    // Get user stories with specific tags
    @GetMapping("/tagged/{tag}")
    public Mono<ResponseEntity<List<UserStory>>> getUserStoriesByTag(
            @PathVariable String tag) {
        return azureDevOpsService.getUserStoriesByTag(tag)
                .collectList()
                .map(ResponseEntity::ok);
    }
}
