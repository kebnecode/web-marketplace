package com.marketplace.web3.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileUploadUtil {
    
    public static String uploadFile(MultipartFile file, String uploadDir) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName != null ? originalFileName.substring(originalFileName.lastIndexOf('.')) : ".jpg";
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        
        // Define file path
        Path filePath = uploadPath.resolve(uniqueFileName);
        
        // Save file
        file.transferTo(filePath.toFile());
        
        return uniqueFileName;
    }
    
    public static boolean deleteFile(String fileName, String uploadDir) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName);
            File file = new File(filePath.toString());
            return file.delete();
        } catch (Exception e) {
            return false;
        }
    }
}