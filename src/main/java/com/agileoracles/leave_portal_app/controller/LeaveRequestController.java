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

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final FileValidationService fileValidationService;
    private final FileContentService fileContentService;
    private final LeaveCategorizationService leaveCategorizationService;
    private final OciObjectStorageService ociObjectStorageService;

    public LeaveRequestController(
            FileValidationService fileValidationService,
            FileContentService fileContentService,
            LeaveCategorizationService leaveCategorizationService,
            OciObjectStorageService ociObjectStorageService
    ) {
        this.fileValidationService = fileValidationService;
        this.fileContentService = fileContentService;
        this.leaveCategorizationService = leaveCategorizationService;
        this.ociObjectStorageService = ociObjectStorageService;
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
        String authenticatedUser =
                oauth2User.getAttribute("email");

        if (authenticatedUser == null || authenticatedUser.isBlank()) {
            authenticatedUser = oauth2User.getName();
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
                        OffsetDateTime.now(),
                        file.getOriginalFilename(),
                        ociUploadResult.getObjectId()
                );

        return ResponseEntity.ok(response);
    }
}