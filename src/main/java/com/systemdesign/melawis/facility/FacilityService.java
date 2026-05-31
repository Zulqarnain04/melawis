package com.systemdesign.melawis.facility;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ConflictException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.facility.dto.*;
import com.systemdesign.melawis.facility.mapper.FacilityMapper;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class FacilityService {

    private static final Logger log = LoggerFactory.getLogger(FacilityService.class);

    private final FacilityRepository facilityRepository;
    private final FacilityBookingRepository facilityBookingRepository;
    private final NotificationService notificationService;

    public FacilityService(
            FacilityRepository facilityRepository,
            FacilityBookingRepository facilityBookingRepository,
            NotificationService notificationService
    ) {
        this.facilityRepository = facilityRepository;
        this.facilityBookingRepository = facilityBookingRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<FacilityResponse> getAllFacilities(int page, int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));
        return facilityRepository.findByDeletedFalseOrderByNameAsc(pageable)
                .map(FacilityMapper::toFacilityResponse);
    }

    @Transactional(readOnly = true)
    public FacilityResponse getFacilityById(Long id) {
        return FacilityMapper.toFacilityResponse(getFacilityEntityById(id));
    }

    @Transactional
    public FacilityResponse createFacility(CreateFacilityRequest request, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        String name = request.getName().trim();
        if (facilityRepository.existsByNameAndDeletedFalse(name)) {
            throw new ConflictException("A facility with this name already exists.");
        }

        Facility facility = new Facility(
                name,
                request.getIcon(),
                request.getDescription(),
                request.getMaxGuests(),
                request.getOperatingHours().trim(),
                request.getFeePerHour()
        );

        return FacilityMapper.toFacilityResponse(facilityRepository.save(facility));
    }

    @Transactional
    public FacilityResponse updateFacility(Long id, UpdateFacilityRequest request, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        Facility facility = getFacilityEntityById(id);

        String newName = request.getName().trim();
        if (!newName.equalsIgnoreCase(facility.getName()) && facilityRepository.existsByNameAndDeletedFalse(newName)) {
            throw new ConflictException("A facility with this name already exists.");
        }

        facility.setName(newName);
        facility.setIcon(request.getIcon());
        facility.setDescription(request.getDescription());
        facility.setMaxGuests(request.getMaxGuests());
        facility.setOperatingHours(request.getOperatingHours().trim());
        facility.setFeePerHour(request.getFeePerHour());

        return FacilityMapper.toFacilityResponse(facilityRepository.save(facility));
    }

    @Transactional
    public void deleteFacility(Long id, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        Facility facility = getFacilityEntityById(id);
        facility.setDeleted(true);
        facilityRepository.save(facility);
    }

    @Transactional(readOnly = true)
    public Page<FacilityBookingResponse> getAllBookings(int page, int size, CustomUserDetails currentUser) {
        UserRole role = currentUser.getUser().getRole();

        if (role == UserRole.MAINTENANCE) {
            throw new ForbiddenException("Facility booking is not available for maintenance staff.");
        }

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));

        if (role == UserRole.ADMIN) {
            return facilityBookingRepository.findByDeletedFalseOrderByCreatedAtDesc(pageable)
                    .map(FacilityMapper::toBookingResponse);
        }

        return facilityBookingRepository
                .findByResidentIdAndDeletedFalseOrderByCreatedAtDesc(currentUser.getId(), pageable)
                .map(FacilityMapper::toBookingResponse);
    }

    @Transactional(readOnly = true)
    public FacilityBookingResponse getBookingById(Long id, CustomUserDetails currentUser) {
        UserRole role = currentUser.getUser().getRole();

        if (role == UserRole.MAINTENANCE) {
            throw new ForbiddenException("Facility booking is not available for maintenance staff.");
        }

        FacilityBooking booking = getBookingEntityById(id);

        if (role == UserRole.RESIDENT && !booking.getResident().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to view this booking.");
        }

        return FacilityMapper.toBookingResponse(booking);
    }

    @Transactional
    public FacilityBookingResponse createBooking(CreateBookingRequest request, CustomUserDetails currentUser) {
        ensureResident(currentUser);

        if (request.getBookingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date must not be in the past.");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time.");
        }

        Facility facility = getFacilityEntityById(request.getFacilityId());

        if (request.getGuests() > facility.getMaxGuests()) {
            throw new BadRequestException("Number of guests exceeds the maximum allowed for this facility.");
        }

        User resident = currentUser.getUser();

        FacilityBooking booking = new FacilityBooking(
                facility,
                resident,
                request.getBookingDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getGuests(),
                request.getPurpose().trim()
        );

        FacilityBooking savedBooking = facilityBookingRepository.save(booking);

        log.warn("[SECURITY] Booking submitted. bookingId={} residentId={}", savedBooking.getId(), resident.getId());

        return FacilityMapper.toBookingResponse(savedBooking);
    }

    @Transactional
    public FacilityBookingResponse approveBooking(Long id, ReviewBookingRequest request, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        FacilityBooking booking = getBookingEntityById(id);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only pending bookings can be approved.");
        }
        User admin = currentUser.getUser();

        booking.setStatus(BookingStatus.APPROVED);
        booking.setReviewedBy(admin);
        booking.setReviewedAt(LocalDateTime.now());
        booking.setAdminNote(request.getAdminNote());

        FacilityBooking savedBooking = facilityBookingRepository.save(booking);

        notificationService.createNotificationForUser(
                savedBooking.getResident().getId(),
                "Facility Booking Approved: Your booking for " + savedBooking.getFacility().getName()
                        + " on " + savedBooking.getBookingDate() + " has been approved.",
                NotificationType.FACILITY,
                savedBooking.getId(),
                NotificationReferenceType.FACILITY_BOOKING
        );

        log.warn("[SECURITY] Booking approved. bookingId={} adminId={}", savedBooking.getId(), admin.getId());

        return FacilityMapper.toBookingResponse(savedBooking);
    }

    @Transactional
    public FacilityBookingResponse rejectBooking(Long id, ReviewBookingRequest request, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        FacilityBooking booking = getBookingEntityById(id);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only pending bookings can be rejected.");
        }
        User admin = currentUser.getUser();

        booking.setStatus(BookingStatus.REJECTED);
        booking.setReviewedBy(admin);
        booking.setReviewedAt(LocalDateTime.now());
        booking.setAdminNote(request.getAdminNote());

        FacilityBooking savedBooking = facilityBookingRepository.save(booking);

        String adminNote = request.getAdminNote() != null ? request.getAdminNote() : "";
        notificationService.createNotificationForUser(
                savedBooking.getResident().getId(),
                "Facility Booking Rejected: Your booking for " + savedBooking.getFacility().getName()
                        + " on " + savedBooking.getBookingDate() + " has been rejected. Note: " + adminNote,
                NotificationType.FACILITY,
                savedBooking.getId(),
                NotificationReferenceType.FACILITY_BOOKING
        );

        log.warn("[SECURITY] Booking rejected. bookingId={} adminId={}", savedBooking.getId(), admin.getId());

        return FacilityMapper.toBookingResponse(savedBooking);
    }

    private Facility getFacilityEntityById(Long id) {
        return facilityRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found."));
    }

    private FacilityBooking getBookingEntityById(Long id) {
        return facilityBookingRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility booking not found."));
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private void ensureResident(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.RESIDENT) {
            throw new ForbiddenException("Only resident users can perform this action.");
        }
    }
}
