package io.github.xiaomengzheng.emailorganizer.service;

import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailCategorizationService {

    public EmailCategory categorize(List<String> labelIds) {
        if (labelIds == null) return EmailCategory.PRIMARY;
        if (labelIds.contains("CATEGORY_PROMOTIONS")) return EmailCategory.PROMOTIONS;
        if (labelIds.contains("CATEGORY_SOCIAL")) return EmailCategory.SOCIAL;
        return EmailCategory.PRIMARY;
    }
}
