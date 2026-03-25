package com.teamproject8.backend.service;

import java.io.File;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service responsible for managing static resources e.g. image files.
 */
@Service
public class FileService {

  /**
   * Upload an image file.
   *
   * @param file The image file.
   * @param subDir The subdirectory to store the image in.
   * @return The uploaded image file path.
   */
  public String uploadImage(MultipartFile file, String subDir) throws IOException {
    String uploadDir = "/images/" + subDir + "/";
    File directory = new File(uploadDir);
    if (!directory.exists()) {
      directory.mkdirs();
    }
    String filePath = file.getOriginalFilename();
    File destination = new File(filePath);
    file.transferTo(destination);
    return uploadDir + file.getOriginalFilename();
  }
}
