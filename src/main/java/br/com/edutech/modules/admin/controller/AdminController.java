// AdminController.java
package br.com.edutech.modules.admin.controller;

import br.com.edutech.modules.admin.service.DashboardService;
import br.com.edutech.modules.admin.service.IngestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final IngestService ingestService;
    private final DashboardService dashboardService;

    public AdminController(IngestService ingestService,
                           DashboardService dashboardService) {
        this.ingestService    = ingestService;
        this.dashboardService = dashboardService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingest(@RequestParam("file") MultipartFile file)
            throws Exception {
        String json = new String(file.getBytes(), StandardCharsets.UTF_8);
        var result  = ingestService.ingestJson(json);
        return ResponseEntity.ok(Map.of(
            "saved",  result.saved(),
            "errors", result.errors(),
            "messages", result.messages()
        ));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }
}