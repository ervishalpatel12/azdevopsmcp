package com.mymcp.azdevopsmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Represents the response from Azure DevOps work items batch API.
 */
public class WorkItemBatchResponse {
    @JsonProperty("count")
    private int count;
    
    @JsonProperty("value")
    private List<WorkItem> value;

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<WorkItem> getValue() {
        return value;
    }

    public void setValue(List<WorkItem> value) {
        this.value = value;
    }

    /**
     * Represents a work item in the batch response.
     */
    public static class WorkItem {
        @JsonProperty("id")
        private int id;
        
        @JsonProperty("rev")
        private int rev;
        
        @JsonProperty("fields")
        private WorkItemFields fields;
        
        @JsonProperty("url")
        private String url;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getRev() {
            return rev;
        }

        public void setRev(int rev) {
            this.rev = rev;
        }

        public WorkItemFields getFields() {
            return fields;
        }

        public void setFields(WorkItemFields fields) {
            this.fields = fields;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    /**
     * Represents the fields of a work item.
     */
    public static class WorkItemFields {
        @JsonProperty("System.Title")
        private String systemTitle;
        
        @JsonProperty("System.State")
        private String systemState;
        
        @JsonProperty("System.IterationPath")
        private String systemIterationPath;
        
        @JsonProperty("System.Description")
        private String systemDescription;
        
        @JsonProperty("System.AssignedTo")
        private String systemAssignedTo;
        
        @JsonProperty("System.Tags")
        private String systemTags;

        public String getSystemTitle() {
            return systemTitle;
        }

        public void setSystemTitle(String systemTitle) {
            this.systemTitle = systemTitle;
        }

        public String getSystemState() {
            return systemState;
        }

        public void setSystemState(String systemState) {
            this.systemState = systemState;
        }

        public String getSystemIterationPath() {
            return systemIterationPath;
        }

        public void setSystemIterationPath(String systemIterationPath) {
            this.systemIterationPath = systemIterationPath;
        }

        public String getSystemDescription() {
            return systemDescription;
        }

        public void setSystemDescription(String systemDescription) {
            this.systemDescription = systemDescription;
        }

        public String getSystemAssignedTo() {
            return systemAssignedTo;
        }

        public void setSystemAssignedTo(String systemAssignedTo) {
            this.systemAssignedTo = systemAssignedTo;
        }

        public String getSystemTags() {
            return systemTags;
        }

        public void setSystemTags(String systemTags) {
            this.systemTags = systemTags;
        }
    }
}
