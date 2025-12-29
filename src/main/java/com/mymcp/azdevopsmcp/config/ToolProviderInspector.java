package com.mymcp.azdevopsmcp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ToolProviderInspector {

    private static final Logger log = LoggerFactory.getLogger(ToolProviderInspector.class);

    private final ApplicationContext ctx;

    public ToolProviderInspector(ApplicationContext ctx) {
        this.ctx = ctx;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void onContextRefresh() {
        Map<String, ToolCallbackProvider> beans = ctx.getBeansOfType(ToolCallbackProvider.class);
        if (beans.isEmpty()) {
            log.warn("No ToolCallbackProvider beans found - MCP tools will not be exposed to the inspector");
        } else {
            beans.forEach((name, bean) -> log.info("ToolCallbackProvider bean found: name='{}' class='{}'", name, bean.getClass().getName()));
        }
    }
}
