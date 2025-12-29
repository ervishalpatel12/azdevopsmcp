package com.mymcp.azdevopsmcp.controller;

import com.mymcp.azdevopsmcp.service.McpTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/debug")
public class DebugController {

    private static final Logger log = LoggerFactory.getLogger(DebugController.class);

    private final McpTools mcptools;

    public DebugController(McpTools mcptools) {
        this.mcptools = mcptools;
    }

    @GetMapping("/tool/listNext")
    public ResponseEntity<String> callToolDirectly() {
        log.debug("/debug/tool/listNext invoked");
        String result = mcptools.listNextIterationUserStories();
        log.debug("/debug/tool/listNext result length={}", result == null ? 0 : result.length());
        return ResponseEntity.ok(result);
    }
}
