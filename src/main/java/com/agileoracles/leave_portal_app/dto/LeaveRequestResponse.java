package com.agileoracles.leave_portal_app.dto;

public class LeaveRequestResponse {

    private String fileName;
    private long fileSize;
    private String contentType;
    private String content;

    public LeaveRequestResponse() {
    }

    public LeaveRequestResponse(
            String fileName,
            long fileSize,
            String contentType,
            String content
    ) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.content = content;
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
}