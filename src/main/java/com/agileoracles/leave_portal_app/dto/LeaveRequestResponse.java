package com.agileoracles.leave_portal_app.dto;

import java.time.OffsetDateTime;
import java.util.List;

public class LeaveRequestResponse {

    private String authenticatedUser;
    private String fileName;
    private long fileSize;
    private String contentType;
    private String content;
    private String leaveCategory;
    private List<String> matchedKeywords;
    private String reason;
    private OffsetDateTime uploadTimestamp;
    private String objectName;
    private String objectId;

    public LeaveRequestResponse() {
    }

    public LeaveRequestResponse(
            String authenticatedUser,
            String fileName,
            long fileSize,
            String contentType,
            String content,
            String leaveCategory,
            List<String> matchedKeywords,
            String reason,
            OffsetDateTime uploadTimestamp,
            String objectName,
            String objectId
    ) {
        this.authenticatedUser = authenticatedUser;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.content = content;
        this.leaveCategory = leaveCategory;
        this.matchedKeywords = matchedKeywords;
        this.reason = reason;
        this.uploadTimestamp = uploadTimestamp;
        this.objectName = objectName;
        this.objectId = objectId;
    }

    public String getAuthenticatedUser() {
        return authenticatedUser;
    }

    public void setAuthenticatedUser(String authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getLeaveCategory() {
        return leaveCategory;
    }

    public void setLeaveCategory(String leaveCategory) {
        this.leaveCategory = leaveCategory;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public OffsetDateTime getUploadTimestamp() {
        return uploadTimestamp;
    }

    public void setUploadTimestamp(OffsetDateTime uploadTimestamp) {
        this.uploadTimestamp = uploadTimestamp;
    }

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }
}