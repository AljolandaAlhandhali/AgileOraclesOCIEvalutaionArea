package com.agileoracles.leave_portal_app.model;

import java.util.List;

public class CategorizationResult {

    private final LeaveCategory category;
    private final List<String> matchedKeywords;
    private final String reason;

    public CategorizationResult(
            LeaveCategory category,
            List<String> matchedKeywords,
            String reason
    ) {
        this.category = category;
        this.matchedKeywords = matchedKeywords;
        this.reason = reason;
    }

    public LeaveCategory getCategory() {
        return category;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public String getReason() {
        return reason;
    }
}