package com.systemdesign.melawis.visitor;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.visitor.dto.CreateVisitorPassRequest;
import com.systemdesign.melawis.visitor.dto.ReviewVisitorPassRequest;
import com.systemdesign.melawis.visitor.dto.VisitorPassResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/visitor-passes")
public class VisitorPassController {

    private final VisitorPassService visitorPassService;

    public VisitorPassController(VisitorPassService visitorPassService) {
        this.visitorPassService = visitorPassService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<VisitorPassResponse>>> getAllPasses(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater.") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1.") @Max(value = 100, message = "Size must not exceed 100.") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<VisitorPassResponse> response = visitorPassService.getAllPasses(page, size, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor passes retrieved successfully.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VisitorPassResponse>> getPassById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.getPassById(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor pass retrieved successfully.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VisitorPassResponse>> createPass(
            @Valid @RequestBody CreateVisitorPassRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.createPass(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Visitor pass created successfully.", response)
        );
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<VisitorPassResponse>> approvePass(
            @PathVariable Long id,
            @Valid @RequestBody ReviewVisitorPassRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.approvePass(id, request, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor pass approved successfully.", response));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<VisitorPassResponse>> rejectPass(
            @PathVariable Long id,
            @Valid @RequestBody ReviewVisitorPassRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.rejectPass(id, request, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor pass rejected successfully.", response));
    }

    @PatchMapping("/{id}/arrive")
    public ResponseEntity<ApiResponse<VisitorPassResponse>> markArrived(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.markArrived(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor marked as arrived successfully.", response));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<VisitorPassResponse>> cancelPass(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        VisitorPassResponse response = visitorPassService.cancelPass(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Visitor pass cancelled successfully.", response));
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}
