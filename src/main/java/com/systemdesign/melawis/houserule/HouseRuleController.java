package com.systemdesign.melawis.houserule;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.houserule.dto.CreateHouseRuleRequest;
import com.systemdesign.melawis.houserule.dto.HouseRuleResponse;
import com.systemdesign.melawis.houserule.dto.UpdateHouseRuleRequest;
import com.systemdesign.melawis.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * House Rules APIs.
 *
 * All logged-in users can view house rules.
 * Only ADMIN can create, update, and delete house rules.
 */
@RestController
@RequestMapping("/api/house-rules")
public class HouseRuleController {

    private final HouseRuleService houseRuleService;

    public HouseRuleController(HouseRuleService houseRuleService) {
        this.houseRuleService = houseRuleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<HouseRuleResponse>>> getAllHouseRules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        Page<HouseRuleResponse> response = houseRuleService.getAllHouseRules(page, size);

        return ResponseEntity.ok(
                ApiResponse.success("House rules retrieved successfully.", response)
        );
    }

    @GetMapping("/{houseRuleId}")
    public ResponseEntity<ApiResponse<HouseRuleResponse>> getHouseRuleById(
            @PathVariable Long houseRuleId,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        HouseRuleResponse response = houseRuleService.getHouseRuleById(houseRuleId);

        return ResponseEntity.ok(
                ApiResponse.success("House rule retrieved successfully.", response)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HouseRuleResponse>> createHouseRule(
            @Valid @RequestBody CreateHouseRuleRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        HouseRuleResponse response = houseRuleService.createHouseRule(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("House rule created successfully.", response)
        );
    }

    @PutMapping("/{houseRuleId}")
    public ResponseEntity<ApiResponse<HouseRuleResponse>> updateHouseRule(
            @PathVariable Long houseRuleId,
            @Valid @RequestBody UpdateHouseRuleRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        HouseRuleResponse response = houseRuleService.updateHouseRule(
                houseRuleId,
                request,
                currentUser
        );

        return ResponseEntity.ok(
                ApiResponse.success("House rule updated successfully.", response)
        );
    }

    @DeleteMapping("/{houseRuleId}")
    public ResponseEntity<ApiResponse<Void>> deleteHouseRule(
            @PathVariable Long houseRuleId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        houseRuleService.deleteHouseRule(houseRuleId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("House rule deleted successfully.")
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}