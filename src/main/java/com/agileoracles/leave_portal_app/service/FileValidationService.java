package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.exception.InvalidFileException;
import com.agileoracles.leave_portal_app.exception.UnsupportedFileTypeException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

@Service
public class FileValidationService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public void validate(MultipartFile file) {

        validateFileExists(file);
        validateFileName(file);
        validateFileExtension(file);
        validateFileSize(file);
    }

    private void validateFileExists(MultipartFile file) {

        if (file == null) {
            throw new InvalidFileException(
                    "No file was uploaded."
            );
        }

        if (file.isEmpty()) {
            throw new InvalidFileException(
                    "Uploaded file is empty."
            );
        }
    }

    private void validateFileName(MultipartFile file) {

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new InvalidFileException(
                    "Uploaded file name is missing."
            );
        }
    }

    private void validateFileExtension(MultipartFile file) {

        String fileName = file.getOriginalFilename();

        if (fileName == null) {
            throw new InvalidFileException(
                    "Uploaded file name is missing."
            );
        }

        String normalizedFileName =
                fileName.toLowerCase(Locale.ROOT);

        if (!normalizedFileName.endsWith(".txt")) {
            throw new UnsupportedFileTypeException(
                    "Unsupported file type. Only .txt files are allowed."
            );
        }
    }

    private void validateFileSize(MultipartFile file) {

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException(
                    "File size must not exceed 5 MB."
            );
        }
    }
}