package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.model.CategorizationResult;
import com.agileoracles.leave_portal_app.model.LeaveCategory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import java.util.regex.Pattern;

@Service
public class LeaveCategorizationService {

    private static final List<String> EMERGENCY_KEYWORDS =
            List.of("emergency", "urgent");

    private static final List<String> MATERNITY_KEYWORDS =
            List.of("maternity", "childbirth");

    private static final List<String> SICK_KEYWORDS =
            List.of("doctor", "hospital", "fever", "surgery");

    private static final List<String> UNPAID_KEYWORDS =
            List.of("unpaid");

    private static final List<String> ANNUAL_KEYWORDS =
            List.of("vacation", "holiday", "family");

    public CategorizationResult categorize(String content) {

        String normalizedContent =
                content.toLowerCase(Locale.ROOT);

        CategorizationResult result;

        result = matchCategory(
                normalizedContent,
                EMERGENCY_KEYWORDS,
                LeaveCategory.EMERGENCY_LEAVE
        );

        if (result != null) {
            return result;
        }

        result = matchCategory(
                normalizedContent,
                MATERNITY_KEYWORDS,
                LeaveCategory.MATERNITY_LEAVE
        );

        if (result != null) {
            return result;
        }

        result = matchCategory(
                normalizedContent,
                SICK_KEYWORDS,
                LeaveCategory.SICK_LEAVE
        );

        if (result != null) {
            return result;
        }

        result = matchCategory(
                normalizedContent,
                UNPAID_KEYWORDS,
                LeaveCategory.UNPAID_LEAVE
        );

        if (result != null) {
            return result;
        }

        result = matchCategory(
                normalizedContent,
                ANNUAL_KEYWORDS,
                LeaveCategory.ANNUAL_LEAVE
        );

        if (result != null) {
            return result;
        }

        return new CategorizationResult(
                LeaveCategory.OTHER,
                List.of(),
                "No configured leave keywords were found."
        );
    }

    private CategorizationResult matchCategory(
            String normalizedContent,
            List<String> keywords,
            LeaveCategory category
    ) {

        List<String> matchedKeywords = new ArrayList<>();

        for (String keyword : keywords) {
            if (containsWholeWord(normalizedContent, keyword)) {
                matchedKeywords.add(keyword);
            }
        }

        if (matchedKeywords.isEmpty()) {
            return null;
        }

        return new CategorizationResult(
                category,
                List.copyOf(matchedKeywords),
                "Matched " + category.getDisplayName() + " keywords."
        );
    }

    private boolean containsWholeWord(
            String content,
            String keyword
    ) {

        Pattern pattern = Pattern.compile(
                "\\b" + Pattern.quote(keyword) + "\\b",
                Pattern.CASE_INSENSITIVE
        );

        return pattern.matcher(content).find();
    }
}