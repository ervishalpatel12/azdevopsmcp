package com.mymcp.azdevopsmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Represents the response from Azure DevOps WIQL (Work Item Query Language) API.
 */
public class WiqlResponse {
    @JsonProperty("queryType")
    private String queryType;
    
    @JsonProperty("queryResultType")
    private String queryResultType;
    
    @JsonProperty("asOf")
    private String asOf;
    
    @JsonProperty("workItems")
    private List<WorkItemReference> workItems;

    // Getters and setters
    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(String queryType) {
        this.queryType = queryType;
    }

    public String getQueryResultType() {
        return queryResultType;
    }

    public void setQueryResultType(String queryResultType) {
        this.queryResultType = queryResultType;
    }

    public String getAsOf() {
        return asOf;
    }

    public void setAsOf(String asOf) {
        this.asOf = asOf;
    }

    public List<WorkItemReference> getWorkItems() {
        return workItems;
    }

    public void setWorkItems(List<WorkItemReference> workItems) {
        this.workItems = workItems;
    }

    /**
     * Represents a work item reference in the WIQL response.
     */
    public static class WorkItemReference {
        @JsonProperty("id")
        private int id;
        
        @JsonProperty("url")
        private String url;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}
