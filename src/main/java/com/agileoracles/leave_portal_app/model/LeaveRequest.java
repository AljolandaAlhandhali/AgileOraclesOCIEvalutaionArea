package com.agileoracles.leave_portal_app.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "LEAVE_REQUESTS")
public class LeaveRequest {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    @Column(name = "UPLOAD_ID")
    private Long uploadId;

    @Column(
            name = "USER_EMAIL",
            nullable = false,
            length = 320
    )
    private String userEmail;

    @Column(
            name = "ATTACHED_FILENAME",
            nullable = false,
            length = 255
    )
    private String attachedFilename;

    @Lob
    @Column(name = "REASON_FOR_LEAVE")
    private String reasonForLeave;

    @Column(
            name = "LEAVE_CATEGORY",
            length = 50
    )
    private String leaveCategory;

    @Column(
            name = "CREATED_AT",
            nullable = false
    )
    private OffsetDateTime createdAt;

    @Column(
            name = "OCI_OBJECT_NAME",
            nullable = false,
            length = 1024
    )
    private String ociObjectName;

    @Column(
            name = "OCI_OBJECT_ID",
            nullable = false,
            length = 128
    )
    private String ociObjectId;

    @Column(
            name = "OCI_BUCKET_NAME",
            nullable = false,
            length = 255
    )
    private String ociBucketName;

    public LeaveRequest() {
    }

    public Long getUploadId() {
        return uploadId;
    }

    public void setUploadId(Long uploadId) {
        this.uploadId = uploadId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getAttachedFilename() {
        return attachedFilename;
    }

    public void setAttachedFilename(String attachedFilename) {
        this.attachedFilename = attachedFilename;
    }

    public String getReasonForLeave() {
        return reasonForLeave;
    }

    public void setReasonForLeave(String reasonForLeave) {
        this.reasonForLeave = reasonForLeave;
    }

    public String getLeaveCategory() {
        return leaveCategory;
    }

    public void setLeaveCategory(String leaveCategory) {
        this.leaveCategory = leaveCategory;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getOciObjectName() {
        return ociObjectName;
    }

    public void setOciObjectName(String ociObjectName) {
        this.ociObjectName = ociObjectName;
    }

    public String getOciObjectId() {
        return ociObjectId;
    }

    public void setOciObjectId(String ociObjectId) {
        this.ociObjectId = ociObjectId;
    }

    public String getOciBucketName() {
        return ociBucketName;
    }

    public void setOciBucketName(String ociBucketName) {
        this.ociBucketName = ociBucketName;
    }
}