package com.mymcp.azdevopsmcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.mymcp.azdevopsmcp.service.McpTools;
@SpringBootApplication
public class AzdevopsmcpApplication {

	public static void main(String[] args) {
		SpringApplication.run(AzdevopsmcpApplication.class, args);
	}

	@Bean
	public ToolCallbackProvider userStoryTools(McpTools mcpTools){
		return MethodToolCallbackProvider.builder().toolObjects(mcpTools).build();
	}

}
