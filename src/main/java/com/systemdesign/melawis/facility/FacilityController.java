package com.systemdesign.melawis.facility;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.facility.dto.*;
import com.systemdesign.melawis.security.CustomUserDetails;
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
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FacilityResponse>>> getAllFacilities(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater.") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1.") @Max(value = 100, message = "Size must not exceed 100.") int size,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        Page<FacilityResponse> response = facilityService.getAllFacilities(page, size);

        return ResponseEntity.ok(ApiResponse.success("Facilities retrieved successfully.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FacilityResponse>> getFacilityById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        FacilityResponse response = facilityService.getFacilityById(id);

        return ResponseEntity.ok(ApiResponse.success("Facility retrieved successfully.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FacilityResponse>> createFacility(
            @Valid @RequestBody CreateFacilityRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityResponse response = facilityService.createFacility(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Facility created successfully.", response)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FacilityResponse>> updateFacility(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFacilityRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityResponse response = facilityService.updateFacility(id, request, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Facility updated successfully.", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFacility(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        facilityService.deleteFacility(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Facility deleted successfully."));
    }

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<Page<FacilityBookingResponse>>> getAllBookings(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater.") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1.") @Max(value = 100, message = "Size must not exceed 100.") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<FacilityBookingResponse> response = facilityService.getAllBookings(page, size, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully.", response));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<ApiResponse<FacilityBookingResponse>> getBookingById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityBookingResponse response = facilityService.getBookingById(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully.", response));
    }

    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<FacilityBookingResponse>> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityBookingResponse response = facilityService.createBooking(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Booking created successfully.", response)
        );
    }

    @PatchMapping("/bookings/{id}/approve")
    public ResponseEntity<ApiResponse<FacilityBookingResponse>> approveBooking(
            @PathVariable Long id,
            @Valid @RequestBody ReviewBookingRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityBookingResponse response = facilityService.approveBooking(id, request, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Booking approved successfully.", response));
    }

    @PatchMapping("/bookings/{id}/reject")
    public ResponseEntity<ApiResponse<FacilityBookingResponse>> rejectBooking(
            @PathVariable Long id,
            @Valid @RequestBody ReviewBookingRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        FacilityBookingResponse response = facilityService.rejectBooking(id, request, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Booking rejected successfully.", response));
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}
