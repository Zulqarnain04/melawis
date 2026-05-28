package com.systemdesign.melawis.houserule;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.houserule.dto.CreateHouseRuleRequest;
import com.systemdesign.melawis.houserule.dto.HouseRuleResponse;
import com.systemdesign.melawis.houserule.dto.UpdateHouseRuleRequest;
import com.systemdesign.melawis.houserule.mapper.HouseRuleMapper;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for house rules management.
 */
@Service
public class HouseRuleService {

    private final HouseRuleRepository houseRuleRepository;
    private final NotificationService notificationService;

    public HouseRuleService(
            HouseRuleRepository houseRuleRepository,
            NotificationService notificationService
    ) {
        this.houseRuleRepository = houseRuleRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<HouseRuleResponse> getAllHouseRules(int page, int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return houseRuleRepository.findByDeletedFalse(pageable)
                .map(HouseRuleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public HouseRuleResponse getHouseRuleById(Long houseRuleId) {
        HouseRule houseRule = getHouseRuleEntityById(houseRuleId);

        return HouseRuleMapper.toResponse(houseRule);
    }

    @Transactional
    public HouseRuleResponse createHouseRule(
            CreateHouseRuleRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        User admin = currentUser.getUser();

        HouseRule houseRule = new HouseRule(
                trimValue(request.getTitle()),
                trimValue(request.getContent()),
                admin
        );

        HouseRule savedHouseRule = houseRuleRepository.save(houseRule);

        notificationService.createNotificationForAllActiveUsersExcept(
                admin.getId(),
                "New house rule posted: " + savedHouseRule.getTitle(),
                NotificationType.HOUSE_RULE,
                savedHouseRule.getId(),
                NotificationReferenceType.HOUSE_RULE
        );

        return HouseRuleMapper.toResponse(savedHouseRule);
    }

    @Transactional
    public HouseRuleResponse updateHouseRule(
            Long houseRuleId,
            UpdateHouseRuleRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        HouseRule houseRule = getHouseRuleEntityById(houseRuleId);

        houseRule.setTitle(trimValue(request.getTitle()));
        houseRule.setContent(trimValue(request.getContent()));

        HouseRule updatedHouseRule = houseRuleRepository.save(houseRule);

        notificationService.createNotificationForAllActiveUsersExcept(
                currentUser.getId(),
                "House rule updated: " + updatedHouseRule.getTitle(),
                NotificationType.HOUSE_RULE,
                updatedHouseRule.getId(),
                NotificationReferenceType.HOUSE_RULE
        );

        return HouseRuleMapper.toResponse(updatedHouseRule);
    }

    @Transactional
    public void deleteHouseRule(
            Long houseRuleId,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        HouseRule houseRule = getHouseRuleEntityById(houseRuleId);
        houseRule.setDeleted(true);

        houseRuleRepository.save(houseRule);
    }

    private HouseRule getHouseRuleEntityById(Long houseRuleId) {
        return houseRuleRepository.findByIdAndDeletedFalse(houseRuleId)
                .orElseThrow(() -> new ResourceNotFoundException("House rule not found."));
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private String trimValue(String value) {
        if (value == null) {
            return null;
        }

        return value.trim();
    }
}