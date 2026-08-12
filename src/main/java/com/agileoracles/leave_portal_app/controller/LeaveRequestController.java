package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.LeaveRequestResponse;
import com.agileoracles.leave_portal_app.dto.OciUploadResult;
import com.agileoracles.leave_portal_app.model.CategorizationResult;
import com.agileoracles.leave_portal_app.service.FileContentService;
import com.agileoracles.leave_portal_app.service.FileValidationService;
import com.agileoracles.leave_portal_app.service.LeaveCategorizationService;
import com.agileoracles.leave_portal_app.service.OciObjectStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;

import com.agileoracles.leave_portal_app.config.OciProperties;
import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final FileValidationService fileValidationService;
    private final FileContentService fileContentService;
    private final LeaveCategorizationService leaveCategorizationService;
    private final OciObjectStorageService ociObjectStorageService;
    private final LeaveRequestRepository leaveRequestRepository;
    private final OciProperties ociProperties;
    private final String adminEmail;

    public LeaveRequestController(
            FileValidationService fileValidationService,
            FileContentService fileContentService,
            LeaveCategorizationService leaveCategorizationService,
            OciObjectStorageService ociObjectStorageService,
            LeaveRequestRepository leaveRequestRepository,
            OciProperties ociProperties,
            @Value("${app.admin-email}") String adminEmail
    ) {
        this.fileValidationService = fileValidationService;
        this.fileContentService = fileContentService;
        this.leaveCategorizationService = leaveCategorizationService;
        this.ociObjectStorageService = ociObjectStorageService;
        this.leaveRequestRepository = leaveRequestRepository;
        this.ociProperties = ociProperties;
        this.adminEmail = adminEmail;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LeaveRequestResponse> uploadLeaveRequest(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal OAuth2User oauth2User
    ) {

        // Validate uploaded file
        fileValidationService.validate(file);

        // Read file content
        String content =
                fileContentService.readContent(file);

        // Categorize leave request
        CategorizationResult categorizationResult =
                leaveCategorizationService.categorize(content);

        // Upload original file to OCI Object Storage
        OciUploadResult ociUploadResult =
                ociObjectStorageService.upload(file);

        // Get authenticated user email
        if (oauth2User == null) {
            throw new IllegalStateException(
                    "Authenticated user is required."
            );
        }

        String authenticatedUser =
                oauth2User.getAttribute("email");

        if (authenticatedUser == null
                || authenticatedUser.isBlank()) {

            authenticatedUser =
                    oauth2User.getName();
        }

        // Resolve content type
        String contentType = file.getContentType();

        if (contentType == null
                || MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(contentType)) {

            String fileName = file.getOriginalFilename();

            if (fileName != null
                    && fileName.toLowerCase().endsWith(".txt")) {

                contentType = MediaType.TEXT_PLAIN_VALUE;
            }
        }

        // Save upload metadata to Oracle Database
        OffsetDateTime uploadTimestamp =
                OffsetDateTime.now();

        LeaveRequest leaveRequest =
                new LeaveRequest();

        leaveRequest.setUserEmail(
                authenticatedUser
        );

        leaveRequest.setAttachedFilename(
                file.getOriginalFilename()
        );

        leaveRequest.setReasonForLeave(
                content
        );

        leaveRequest.setLeaveCategory(
                categorizationResult
                        .getCategory()
                        .getDisplayName()
        );

        leaveRequest.setCreatedAt(
                uploadTimestamp
        );

        leaveRequest.setOciObjectName(
                ociUploadResult.getObjectName()
        );

        leaveRequest.setOciObjectId(
                ociUploadResult.getObjectId()
        );

        leaveRequest.setOciBucketName(
                ociProperties.getBucketName()
        );

        leaveRequestRepository.save(
                leaveRequest
        );

        // Build API response
        LeaveRequestResponse response =
                new LeaveRequestResponse(
                        authenticatedUser,
                        file.getOriginalFilename(),
                        file.getSize(),
                        contentType,
                        content,
                        categorizationResult
                                .getCategory()
                                .getDisplayName(),
                        categorizationResult
                                .getMatchedKeywords(),
                        categorizationResult.getReason(),
                        uploadTimestamp,
                        ociUploadResult.getObjectName(),
                        ociUploadResult.getObjectId()
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/files")
    public ResponseEntity<List<String>> listFiles(
            @AuthenticationPrincipal OAuth2User oauth2User
    ) {

        String userEmail =
                getAuthenticatedUserEmail(
                        oauth2User
                );

        List<LeaveRequest> requests;

        // Admin See all files
        if (isAdmin(userEmail)) {
            requests = leaveRequestRepository.findAll();
        }

        // Other users see your files
        else {
            requests = leaveRequestRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
        }

        List<String> files =
                requests.stream()
                        .map(
                                LeaveRequest::getOciObjectName
                        )
                        .toList();

        return ResponseEntity.ok(files);
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(
            @RequestParam("objectName") String objectName,
            @AuthenticationPrincipal OAuth2User oauth2User
    ) {

        String userEmail =
                getAuthenticatedUserEmail(
                        oauth2User
                );

        LeaveRequest leaveRequest;

        if (isAdmin(userEmail)) {

            leaveRequest =
                    leaveRequestRepository
                            .findByOciObjectName(objectName)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "File not found."
                                    )
                            );

        } else {

            leaveRequest =
                    leaveRequestRepository
                            .findByOciObjectNameAndUserEmail(
                                    objectName,
                                    userEmail
                            )
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "File not found or access denied."
                                    )
                            );
        }

        byte[] fileContent =
                ociObjectStorageService
                        .downloadObject(
                                leaveRequest.getOciObjectName()
                        );

        String fileName =
                leaveRequest.getAttachedFilename();

        ContentDisposition contentDisposition =
                ContentDisposition
                        .attachment()
                        .filename(fileName)
                        .build();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(fileContent);
    }

    @DeleteMapping("/files")
    public ResponseEntity<String> deleteFile(
            @RequestParam("objectName") String objectName,
            @AuthenticationPrincipal OAuth2User oauth2User
    ) {

        String userEmail =
                getAuthenticatedUserEmail(
                        oauth2User
                );

        LeaveRequest leaveRequest;

        if (isAdmin(userEmail)) {

            leaveRequest =
                    leaveRequestRepository
                            .findByOciObjectName(objectName)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "File not found."
                                    )
                            );

        } else {

            leaveRequest =
                    leaveRequestRepository
                            .findByOciObjectNameAndUserEmail(
                                    objectName,
                                    userEmail
                            )
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "File not found or access denied."
                                    )
                            );
        }

        ociObjectStorageService.deleteObject(
                objectName
        );

        leaveRequestRepository.delete(
                leaveRequest
        );

        return ResponseEntity.ok(
                "File deleted successfully."
        );
    }

    private String getAuthenticatedUserEmail(
            OAuth2User oauth2User
    ) {

        if (oauth2User == null) {
            throw new IllegalStateException(
                    "Authenticated user is required."
            );
        }

        String email =
                oauth2User.getAttribute("email");

        if (email == null || email.isBlank()) {
            email = oauth2User.getName();
        }

        return email;
    }

    private boolean isAdmin(
            String userEmail
    ) {

        return adminEmail.equalsIgnoreCase(
                userEmail
        );
    }

}