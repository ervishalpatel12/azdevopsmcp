package com.mymcp.azdevopsmcp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Component
public class ToolInspector {

    private static final Logger log = LoggerFactory.getLogger(ToolInspector.class);

    private final ApplicationContext ctx;

    public ToolInspector(ApplicationContext ctx) {
        this.ctx = ctx;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void onContextRefresh() {
        log.info("Inspecting beans for @Tool methods...");
        String[] names = ctx.getBeanDefinitionNames();
        int count = 0;
        for (String name : names) {
            Object bean = ctx.getBean(name);
            Class<?> clazz = AopUtils.getTargetClass(bean);
            for (Method m : clazz.getDeclaredMethods()) {
                if (m.isAnnotationPresent(org.springframework.ai.tool.annotation.Tool.class)) {
                    org.springframework.ai.tool.annotation.Tool ann = m.getAnnotation(org.springframework.ai.tool.annotation.Tool.class);
                    log.info("Found @Tool on bean='{}' class='{}' method='{}' toolName='{}' description='{}'", name, clazz.getName(), m.getName(), ann.name(), ann.description());
                    count++;
                }
            }
        }
        log.info("ToolInspector found {} @Tool methods.", count);
    }
}
