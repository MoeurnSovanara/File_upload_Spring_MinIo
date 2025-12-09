package com.example.fileupload.service;

import com.example.fileupload.model.FileMetaData;
import io.minio.*;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.url}")
    private String minioUrl;

    public FileMetaData uploadFile(MultipartFile file)
            throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Create bucket if not exist
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
        );

        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
            );
        }

        // Generate unique filename to avoid conflicts
        String originalFileName = file.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + "_" + originalFileName;

        // Upload file
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .contentType(file.getContentType())
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .build()
        );

        return FileMetaData.builder()
                .fileName(fileName)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .fileUrl(minioUrl + "/" + bucketName + "/" + fileName)
                .build();
    }

    public Resource downloadFile(String fileName)
            throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {

        InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .build()
        );

        return new InputStreamResource(stream);
    }

    public Resource getFile(String fileName)
            throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {

        InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .build()
        );

        return new InputStreamResource(stream);
    }
}