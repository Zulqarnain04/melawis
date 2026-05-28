package com.systemdesign.melawis.houserule.mapper;

import com.systemdesign.melawis.houserule.HouseRule;
import com.systemdesign.melawis.houserule.dto.HouseRuleResponse;

/**
 * Converts HouseRule entity to HouseRuleResponse DTO.
 */
public class HouseRuleMapper {

    private HouseRuleMapper() {
        // Utility class. No object creation needed.
    }

    public static HouseRuleResponse toResponse(HouseRule houseRule) {
        if (houseRule == null) {
            return null;
        }

        Long postedById = houseRule.getPostedBy() == null
                ? null
                : houseRule.getPostedBy().getId();

        String postedByName = houseRule.getPostedBy() == null
                ? null
                : houseRule.getPostedBy().getName();

        return new HouseRuleResponse(
                houseRule.getId(),
                houseRule.getTitle(),
                houseRule.getContent(),
                postedById,
                postedByName,
                houseRule.getCreatedAt(),
                houseRule.getUpdatedAt()
        );
    }
}