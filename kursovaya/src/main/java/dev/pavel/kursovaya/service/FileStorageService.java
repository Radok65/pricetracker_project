package dev.pavel.kursovaya.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path fileStorageLocation;

    public FileStorageService(@Value("${upload.path}") String uploadPath) {
        this.fileStorageLocation = Paths.get(uploadPath).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Не удалось создать каталог для хранения загруженных файлов.", ex);
        }
    }
    public String storeFile(MultipartFile file) {

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = "";
        try {
            if(originalFileName.contains("..")) {
                throw new RuntimeException("Извините! Имя файла содержит недопустимую последовательность пути " + originalFileName);
            }
            int dotIndex = originalFileName.lastIndexOf('.');
            if (dotIndex > 0) {
                fileExtension = originalFileName.substring(dotIndex);
            }
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + uniqueFileName;

        } catch (IOException ex) {
            throw new RuntimeException("Не удалось сохранить файл " + originalFileName + ". Пожалуйста, попробуйте еще раз!", ex);
        }
    }

    public void deleteFile(String filePath) {
        if (filePath == null || !filePath.startsWith("/uploads/")) {
            System.err.println("Недопустимый путь к файлу для удаления: " + filePath);
            return;
        }
        try {
            String filename = filePath.substring("/uploads/".length());
            Path targetLocation = this.fileStorageLocation.resolve(filename).normalize();

            if (!targetLocation.startsWith(this.fileStorageLocation)) {
                throw new SecurityException("Попытка удаления файла за пределами каталога хранения: " + filePath);
            }

            Files.deleteIfExists(targetLocation);
        } catch (IOException ex) {
            System.err.println("Не удалось удалить файл: " + filePath + " " + ex.getMessage());

        } catch (SecurityException ex) {
            System.err.println("Нарушение безопасности при удалении файла: " + ex.getMessage());
        }
    }
}