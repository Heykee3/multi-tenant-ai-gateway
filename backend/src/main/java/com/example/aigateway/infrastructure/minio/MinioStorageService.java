package com.example.aigateway.infrastructure.minio;

import io.minio.StatObjectResponse;
import java.io.InputStream;

public interface MinioStorageService {

    void putObject(String objectKey, InputStream inputStream, long size, String contentType);

    StatObjectResponse stat(String objectKey);
}
