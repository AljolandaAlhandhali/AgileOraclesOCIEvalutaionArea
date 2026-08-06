package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.config.OciProperties;
import com.agileoracles.leave_portal_app.dto.OciUploadResult;
import com.agileoracles.leave_portal_app.exception.InvalidFileException;
import com.oracle.bmc.model.BmcException;
import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;
import com.oracle.bmc.objectstorage.responses.PutObjectResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
public class OciObjectStorageService {

    private final ObjectStorage objectStorage;
    private final OciProperties ociProperties;

    public OciObjectStorageService(
            ObjectStorage objectStorage,
            OciProperties ociProperties
    ) {
        this.objectStorage = objectStorage;
        this.ociProperties = ociProperties;
    }

    public OciUploadResult upload(MultipartFile file) {

        String objectName = generateObjectName(
                file.getOriginalFilename()
        );

        try (InputStream inputStream = file.getInputStream()) {

            PutObjectRequest request =
                    PutObjectRequest.builder()
                            .namespaceName(
                                    ociProperties.getNamespace()
                            )
                            .bucketName(
                                    ociProperties.getBucketName()
                            )
                            .objectName(objectName)
                            .contentLength(file.getSize())
                            .contentType(file.getContentType())
                            .putObjectBody(inputStream)
                            .build();

            PutObjectResponse response =
                    objectStorage.putObject(request);

            String objectId = resolveObjectId(response);

            return new OciUploadResult(
                    objectName,
                    objectId
            );

        } catch (IOException exception) {

            throw new InvalidFileException(
                    "Failed to read the file for OCI upload."
            );

        } catch (BmcException exception) {

            throw new IllegalStateException(
                    "Failed to upload the file to OCI Object Storage. "
                            + "OCI status code: "
                            + exception.getStatusCode(),
                    exception
            );
        }
    }

    private String generateObjectName(
            String originalFileName
    ) {

        String safeFileName =
                originalFileName == null
                        ? "leave-request.txt"
                        : originalFileName
                        .replace("\\", "_")
                        .replace("/", "_")
                        .replace("..", "_")
                        .replaceAll(
                                "[^a-zA-Z0-9._-]",
                                "_"
                        );

        return "leave-requests/"
                + UUID.randomUUID()
                + "-"
                + safeFileName;
    }

    private String resolveObjectId(
            PutObjectResponse response
    ) {

        if (response.getVersionId() != null
                && !response.getVersionId().isBlank()) {

            return response.getVersionId();
        }

        return response.getETag();
    }
}