package com.estemagnet.service;

import com.estemagnet.dto.UploadResponse;
import com.estemagnet.model.UploadedFile;
import com.estemagnet.repository.UploadedFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final UploadedFileRepository uploadedFileRepository;

    public FileStorageService(UploadedFileRepository uploadedFileRepository) {
        this.uploadedFileRepository = uploadedFileRepository;
    }

    @Transactional
    public UploadResponse store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл не выбран или пустой");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Поддерживаются только изображения JPEG, PNG или WebP");
        }

        String id = UUID.randomUUID().toString();
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : (id + ".jpg");

        UploadedFile entity = new UploadedFile();
        entity.setId(id);
        entity.setOriginalFilename(originalName);
        entity.setContentType(contentType.toLowerCase());
        entity.setFileSize(file.getSize());
        try {
            entity.setData(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать изображение", e);
        }

        uploadedFileRepository.save(entity);
        return new UploadResponse("/api/uploads/" + id, originalName, file.getSize());
    }

    @Transactional(readOnly = true)
    public UploadedFile getFile(String id) {
        return uploadedFileRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Файл не найден: " + id));
    }
}
