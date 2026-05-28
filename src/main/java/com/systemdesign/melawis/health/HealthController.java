package com.systemdesign.melawis.health;

import com.systemdesign.melawis.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple test controller to confirm the backend is running.
 * This does not access the database and does not expose sensitive data.
 */
@RestController
public class HealthController {

    @GetMapping("/api/test")
    public ResponseEntity<ApiResponse<Void>> testBackend() {
        return ResponseEntity.ok(
                ApiResponse.success("Backend is running")
        );
    }
}