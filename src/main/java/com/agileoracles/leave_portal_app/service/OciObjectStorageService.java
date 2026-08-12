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

import com.oracle.bmc.objectstorage.model.ObjectSummary;
import com.oracle.bmc.objectstorage.requests.ListObjectsRequest;
import com.oracle.bmc.objectstorage.responses.ListObjectsResponse;

import java.util.List;

import com.oracle.bmc.objectstorage.requests.GetObjectRequest;
import com.oracle.bmc.objectstorage.responses.GetObjectResponse;
import java.io.ByteArrayOutputStream;

import com.oracle.bmc.objectstorage.requests.DeleteObjectRequest;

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

        String prefix = ociProperties.getObjectPrefix();

        if (prefix == null || prefix.isBlank()) {
            prefix = "";
        } else if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }

        return prefix
                + "leave-requests/"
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


    public List<String> listObjects() {

        String prefix = ociProperties.getObjectPrefix();

        if (prefix == null || prefix.isBlank()) {
            prefix = "";
        } else if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }

        String finalPrefix =
                prefix + "leave-requests/";

        try {

            ListObjectsRequest request =
                    ListObjectsRequest.builder()
                            .namespaceName(
                                    ociProperties.getNamespace()
                            )
                            .bucketName(
                                    ociProperties.getBucketName()
                            )
                            .prefix(finalPrefix)
                            .build();

            ListObjectsResponse response =
                    objectStorage.listObjects(request);

            return response
                    .getListObjects()
                    .getObjects()
                    .stream()
                    .map(ObjectSummary::getName)
                    .toList();

        } catch (BmcException exception) {

            throw new IllegalStateException(
                    "Failed to list files from OCI Object Storage. "
                            + "OCI status code: "
                            + exception.getStatusCode(),
                    exception
            );
        }
    }


    public byte[] downloadObject(String objectName) {

        String prefix = ociProperties.getObjectPrefix();

        if (prefix == null || prefix.isBlank()) {
            prefix = "";
        } else if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }

        String allowedPrefix =
                prefix + "leave-requests/";

        if (objectName == null
                || !objectName.startsWith(allowedPrefix)) {

            throw new IllegalArgumentException(
                    "Invalid object name."
            );
        }

        try {

            GetObjectRequest request =
                    GetObjectRequest.builder()
                            .namespaceName(
                                    ociProperties.getNamespace()
                            )
                            .bucketName(
                                    ociProperties.getBucketName()
                            )
                            .objectName(objectName)
                            .build();

            GetObjectResponse response =
                    objectStorage.getObject(request);

            try (
                    InputStream inputStream =
                            response.getInputStream();

                    ByteArrayOutputStream outputStream =
                            new ByteArrayOutputStream()
            ) {

                inputStream.transferTo(
                        outputStream
                );

                return outputStream.toByteArray();
            }

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Failed to read the downloaded OCI object.",
                    exception
            );

        } catch (BmcException exception) {

            throw new IllegalStateException(
                    "Failed to download the file from OCI Object Storage. "
                            + "OCI status code: "
                            + exception.getStatusCode(),
                    exception
            );
        }
    }

    public void deleteObject(String objectName) {

        String prefix = ociProperties.getObjectPrefix();

        if (prefix == null || prefix.isBlank()) {
            prefix = "";
        } else if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }

        String allowedPrefix =
                prefix + "leave-requests/";

        if (objectName == null
                || objectName.isBlank()
                || !objectName.startsWith(allowedPrefix)) {

            throw new IllegalArgumentException(
                    "Invalid object name."
            );
        }

        try {

            DeleteObjectRequest request =
                    DeleteObjectRequest.builder()
                            .namespaceName(
                                    ociProperties.getNamespace()
                            )
                            .bucketName(
                                    ociProperties.getBucketName()
                            )
                            .objectName(objectName)
                            .build();

            objectStorage.deleteObject(request);

        } catch (BmcException exception) {

            throw new IllegalStateException(
                    "Failed to delete the file from OCI Object Storage. "
                            + "OCI status code: "
                            + exception.getStatusCode(),
                    exception
            );
        }
    }

}