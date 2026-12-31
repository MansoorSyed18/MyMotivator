package com.lifegrid.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("application", "LifeGrid");
        body.put("timezone", KOLKATA_ZONE.getId());
        body.put("timestamp", ZonedDateTime.now(KOLKATA_ZONE).toString());
        return ResponseEntity.ok(body);
    }
}
