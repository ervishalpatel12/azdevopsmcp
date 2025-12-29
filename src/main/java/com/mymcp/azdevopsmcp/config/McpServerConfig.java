package com.mymcp.azdevopsmcp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.ApplicationContext;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;


@Configuration
public class McpServerConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // apply CORS to endpoints used by MCP and SSE
        source.registerCorsConfiguration("/api/**", config);
        source.registerCorsConfiguration("/mcp/**", config);
        source.registerCorsConfiguration("/sse", config);

        return new CorsFilter(source);
    }

    @Bean
    public ToolCallbackProvider reflectiveMethodToolCallbackProvider(ApplicationContext applicationContext) {
        Logger log = LoggerFactory.getLogger(McpServerConfig.class);
        try {
            Class<?> clazz = Class.forName("org.springframework.ai.tool.method.MethodToolCallbackProvider");
            // look for a constructor that accepts ApplicationContext or common BeanFactory types
            for (Constructor<?> ctor : clazz.getConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 1) {
                    Class<?> p = params[0];
                    Object arg = null;
                    if (p.isAssignableFrom(applicationContext.getClass()) || p.isAssignableFrom(ApplicationContext.class)) {
                        arg = applicationContext;
                    } else if (p.isAssignableFrom(ConfigurableListableBeanFactory.class)) {
                        arg = applicationContext.getAutowireCapableBeanFactory();
                    } else if (p.isAssignableFrom(ListableBeanFactory.class) || p.isAssignableFrom(BeanFactory.class)) {
                        arg = applicationContext.getAutowireCapableBeanFactory();
                    }

                    if (arg != null) {
                        log.debug("Instantiating MethodToolCallbackProvider via constructor {} with arg {}", ctor, arg.getClass().getName());
                        Object instance = ctor.newInstance(arg);
                        return (ToolCallbackProvider) instance;
                    }
                }
            }

            // try no-arg constructor
            try {
                Constructor<?> noArg = clazz.getConstructor();
                Object instance = noArg.newInstance();
                // try to set ApplicationContext or BeanFactory if available
                try {
                    Method m = clazz.getMethod("setApplicationContext", ApplicationContext.class);
                    m.invoke(instance, applicationContext);
                } catch (NoSuchMethodException ignore) {
                    try {
                        Method m2 = clazz.getMethod("setBeanFactory", BeanFactory.class);
                        m2.invoke(instance, applicationContext.getAutowireCapableBeanFactory());
                    } catch (NoSuchMethodException ignore2) {
                    }
                }
                return (ToolCallbackProvider) instance;
            } catch (NoSuchMethodException ignore) {
            }

            log.warn("Could not find suitable constructor for MethodToolCallbackProvider; tools may not be available in MCP inspector");
        } catch (ClassNotFoundException e) {
            log.debug("MethodToolCallbackProvider class not found on classpath; skipping reflective instantiation");
        } catch (Exception ex) {
            log.warn("Failed to instantiate MethodToolCallbackProvider reflectively", ex);
        }

        return null;
    }
}
