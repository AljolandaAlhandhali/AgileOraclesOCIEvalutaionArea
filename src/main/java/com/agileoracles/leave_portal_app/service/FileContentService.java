package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.exception.InvalidFileException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class FileContentService {

    public String readContent(MultipartFile file) {

        try {
            return new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );
        } catch (IOException exception) {
            throw new InvalidFileException(
                    "Failed to read the uploaded file."
            );
        }
    }
}