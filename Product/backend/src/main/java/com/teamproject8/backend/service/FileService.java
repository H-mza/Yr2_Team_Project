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

  private static String staticDir = "src/main/resources/static/";
  private static String imagesDir = staticDir + "/images/";
  private final String baseDir = "/app/images/";

  /**
   * Upload an image file.
   *
   * @param file The image file.
   * @param subDir The subdirectory to store the image in.
   * @return The uploaded image file path.
   */
  public String uploadImage(MultipartFile file, String subDir) throws IOException {
    String uploadDirPath = baseDir + subDir + "/";
    File uploadDir = new File(uploadDirPath);
    if (!uploadDir.exists()) {
      uploadDir.mkdirs();
    }
    File destination = new File(uploadDir, file.getOriginalFilename());
    file.transferTo(destination);
    return "/images/" + subDir + "/" + file.getOriginalFilename();
  }

  /**
   * Deletes a file.
   *
   * @param filePath The file's path.
   */
  public void deleteFile(String filePath) {
    if (filePath == null || filePath.isBlank()) {
      return;
    }
    String actualPath = baseDir + filePath.replaceFirst("^/images/", "");
    File file = new File(actualPath);
    if (file.exists()) {
      file.delete();
    }
  }
}
