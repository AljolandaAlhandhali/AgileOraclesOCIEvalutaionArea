package com.agileoracles.leave_portal_app.dto;

public class LeaveRequestResponse {

    private String fileName;
    private long fileSize;
    private String contentType;

    public LeaveRequestResponse() {
    }

    public LeaveRequestResponse(
            String fileName,
            long fileSize,
            String contentType
    ) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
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
}