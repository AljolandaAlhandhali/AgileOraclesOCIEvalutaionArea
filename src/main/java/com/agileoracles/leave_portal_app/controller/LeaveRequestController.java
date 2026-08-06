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
    private final LeaveCategorizationService
            leaveCategorizationService;
    private final OciObjectStorageService
            ociObjectStorageService;

    public LeaveRequestController(
            FileValidationService fileValidationService,
            FileContentService fileContentService,
            LeaveCategorizationService leaveCategorizationService,
            OciObjectStorageService ociObjectStorageService
    ) {
        this.fileValidationService = fileValidationService;
        this.fileContentService = fileContentService;
        this.leaveCategorizationService =
                leaveCategorizationService;
        this.ociObjectStorageService =
                ociObjectStorageService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LeaveRequestResponse>
    uploadLeaveRequest(
            @RequestParam("file") MultipartFile file
    ) {

        fileValidationService.validate(file);

        String content =
                fileContentService.readContent(file);

        CategorizationResult categorizationResult =
                leaveCategorizationService.categorize(content);

        OciUploadResult ociUploadResult =
                ociObjectStorageService.upload(file);

        LeaveRequestResponse response =
                new LeaveRequestResponse(
                        file.getOriginalFilename(),
                        file.getSize(),
                        file.getContentType(),
                        content,
                        categorizationResult
                                .getCategory()
                                .getDisplayName(),
                        categorizationResult
                                .getMatchedKeywords(),
                        categorizationResult.getReason(),
                        OffsetDateTime.now(),
                        ociUploadResult.getObjectName(),
                        ociUploadResult.getObjectId()
                );

        return ResponseEntity.ok(response);
    }
}