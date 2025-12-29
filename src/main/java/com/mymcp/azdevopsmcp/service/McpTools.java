package com.mymcp.azdevopsmcp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class McpTools {

    private static final Logger log = LoggerFactory.getLogger(McpTools.class);

    private final AzureDevOpsService azureDevOpsService;

    public McpTools(AzureDevOpsService azureDevOpsService) {
        this.azureDevOpsService = azureDevOpsService;
    }

    @Tool(name = "listNextIterationUserStories", description = "Return the user stories for the next iteration as plain text")
    public String listNextIterationUserStories() {
        log.debug("Tool invoked: listNextIterationUserStories");

        List<?> stories;
        try {
            stories = azureDevOpsService.getNextIterationUserStories()
                    .collectList()
                    .block(Duration.ofSeconds(5));
        } catch (Exception e) {
            log.error("Error while retrieving next iteration user stories", e);
            return "Error retrieving user stories: " + e.getMessage();
        }

        if (stories == null || stories.isEmpty()) {
            log.debug("No user stories found for next iteration");
            return "No user stories found for the next iteration.";
        }

        StringBuilder sb = new StringBuilder();
        for (Object o : stories) {
            try {
                var s = (com.mymcp.azdevopsmcp.model.UserStory) o;
                sb.append("ID: ").append(s.getId())
                  .append(", Title: ").append(s.getTitle())
                  .append(", State: ").append(s.getState())
                  .append("\n");
            } catch (Exception e) {
                log.warn("Failed to cast story object, appending toString", e);
                sb.append(o.toString()).append("\n");
            }
        }

        String result = sb.toString();
        log.debug("Tool result length={}", result.length());
        return result;
    }
}
