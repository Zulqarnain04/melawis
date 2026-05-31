package com.systemdesign.melawis.visitor;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import com.systemdesign.melawis.visitor.dto.CreateVisitorPassRequest;
import com.systemdesign.melawis.visitor.dto.ReviewVisitorPassRequest;
import com.systemdesign.melawis.visitor.dto.VisitorPassResponse;
import com.systemdesign.melawis.visitor.mapper.VisitorPassMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class VisitorPassService {

    private static final Logger log = LoggerFactory.getLogger(VisitorPassService.class);

    private final VisitorPassRepository visitorPassRepository;
    private final NotificationService notificationService;

    public VisitorPassService(
            VisitorPassRepository visitorPassRepository,
            NotificationService notificationService
    ) {
        this.visitorPassRepository = visitorPassRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<VisitorPassResponse> getAllPasses(int page, int size, CustomUserDetails currentUser) {
        UserRole role = currentUser.getUser().getRole();
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));

        log.warn("[SECURITY] Visitor passes retrieved. userId={} role={}", currentUser.getId(), role);

        if (role == UserRole.ADMIN || role == UserRole.MAINTENANCE) {
            return visitorPassRepository.findByDeletedFalseOrderByCreatedAtDesc(pageable)
                    .map(VisitorPassMapper::toResponse);
        }

        return visitorPassRepository
                .findByResidentIdAndDeletedFalseOrderByVisitDateDescCreatedAtDesc(currentUser.getId(), pageable)
                .map(VisitorPassMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public VisitorPassResponse getPassById(Long id, CustomUserDetails currentUser) {
        VisitorPass pass = getPassEntityById(id);
        UserRole role = currentUser.getUser().getRole();

        if (role == UserRole.RESIDENT) {
            if (!pass.getResident().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("You are not allowed to view this visitor pass.");
            }
        }

        return VisitorPassMapper.toResponse(pass);
    }

    @Transactional
    public VisitorPassResponse createPass(CreateVisitorPassRequest request, CustomUserDetails currentUser) {
        ensureResident(currentUser);

        if (request.getVisitDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Visit date must not be in the past.");
        }

        User resident = currentUser.getUser();

        VisitorPass pass = new VisitorPass(
                resident,
                request.getVisitorName().trim(),
                request.getVisitorIc(),
                request.getVisitorVehicle(),
                request.getVisitDate(),
                request.getVisitTime(),
                request.getPurpose().trim()
        );

        VisitorPass savedPass = visitorPassRepository.save(pass);

        log.warn("[SECURITY] Visitor pass created. passId={} residentId={}", savedPass.getId(), resident.getId());

        return VisitorPassMapper.toResponse(savedPass);
    }

    @Transactional
    public VisitorPassResponse approvePass(Long id, ReviewVisitorPassRequest request, CustomUserDetails currentUser) {
        ensureAdminOrMaintenance(currentUser);

        VisitorPass pass = getPassEntityById(id);

        if (pass.getStatus() != VisitorStatus.PENDING) {
            throw new BadRequestException("Only pending visitor passes can be approved.");
        }
        User reviewer = currentUser.getUser();

        pass.setStatus(VisitorStatus.APPROVED);
        pass.setReviewedBy(reviewer);
        pass.setReviewedAt(LocalDateTime.now());
        pass.setAdminNote(request.getAdminNote());

        VisitorPass savedPass = visitorPassRepository.save(pass);

        notificationService.createNotificationForUser(
                savedPass.getResident().getId(),
                "Visitor Pass Approved: Your visitor pass for " + savedPass.getVisitorName()
                        + " on " + savedPass.getVisitDate() + " has been approved.",
                NotificationType.VISITOR,
                savedPass.getId(),
                NotificationReferenceType.VISITOR_PASS
        );

        log.warn("[SECURITY] Visitor pass approved. passId={} reviewerId={}", savedPass.getId(), reviewer.getId());

        return VisitorPassMapper.toResponse(savedPass);
    }

    @Transactional
    public VisitorPassResponse rejectPass(Long id, ReviewVisitorPassRequest request, CustomUserDetails currentUser) {
        ensureAdminOrMaintenance(currentUser);

        VisitorPass pass = getPassEntityById(id);

        if (pass.getStatus() != VisitorStatus.PENDING) {
            throw new BadRequestException("Only pending visitor passes can be rejected.");
        }
        User reviewer = currentUser.getUser();

        pass.setStatus(VisitorStatus.REJECTED);
        pass.setReviewedBy(reviewer);
        pass.setReviewedAt(LocalDateTime.now());
        pass.setAdminNote(request.getAdminNote());

        VisitorPass savedPass = visitorPassRepository.save(pass);

        String adminNote = request.getAdminNote() != null ? request.getAdminNote() : "";
        notificationService.createNotificationForUser(
                savedPass.getResident().getId(),
                "Visitor Pass Rejected: Your visitor pass for " + savedPass.getVisitorName()
                        + " on " + savedPass.getVisitDate() + " has been rejected. Note: " + adminNote,
                NotificationType.VISITOR,
                savedPass.getId(),
                NotificationReferenceType.VISITOR_PASS
        );

        log.warn("[SECURITY] Visitor pass rejected. passId={} reviewerId={}", savedPass.getId(), reviewer.getId());

        return VisitorPassMapper.toResponse(savedPass);
    }

    @Transactional
    public VisitorPassResponse markArrived(Long id, CustomUserDetails currentUser) {
        ensureAdminOrMaintenance(currentUser);

        VisitorPass pass = getPassEntityById(id);

        if (pass.getStatus() != VisitorStatus.APPROVED) {
            throw new BadRequestException("Only approved visitor passes can be marked as arrived.");
        }

        pass.setStatus(VisitorStatus.ARRIVED);

        VisitorPass savedPass = visitorPassRepository.save(pass);

        notificationService.createNotificationForUser(
                savedPass.getResident().getId(),
                savedPass.getVisitorName() + " has arrived at the guardhouse.",
                NotificationType.VISITOR,
                savedPass.getId(),
                NotificationReferenceType.VISITOR_PASS
        );

        log.warn("[SECURITY] Visitor marked arrived. passId={} staffId={}", savedPass.getId(), currentUser.getId());

        return VisitorPassMapper.toResponse(savedPass);
    }

    @Transactional
    public VisitorPassResponse cancelPass(Long id, CustomUserDetails currentUser) {
        ensureResident(currentUser);

        VisitorPass pass = getPassEntityById(id);

        if (!pass.getResident().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to cancel this visitor pass.");
        }

        if (pass.getStatus() != VisitorStatus.PENDING && pass.getStatus() != VisitorStatus.APPROVED) {
            throw new BadRequestException("Only pending or approved visitor passes can be cancelled.");
        }

        pass.setStatus(VisitorStatus.CANCELLED);

        return VisitorPassMapper.toResponse(visitorPassRepository.save(pass));
    }

    private VisitorPass getPassEntityById(Long id) {
        return visitorPassRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor pass not found."));
    }

    private void ensureResident(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.RESIDENT) {
            throw new ForbiddenException("Only resident users can perform this action.");
        }
    }

    private void ensureAdminOrMaintenance(CustomUserDetails currentUser) {
        if (currentUser == null) {
            throw new ForbiddenException("Authentication is required.");
        }
        UserRole role = currentUser.getUser().getRole();
        if (role != UserRole.ADMIN && role != UserRole.MAINTENANCE) {
            throw new ForbiddenException("Only admin or maintenance staff can perform this action.");
        }
    }
}
