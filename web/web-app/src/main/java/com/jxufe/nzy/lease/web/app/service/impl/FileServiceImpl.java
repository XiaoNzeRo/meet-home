package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.common.minio.MinioProperties;
import com.jxufe.nzy.lease.web.app.service.FileService;
import io.minio.*;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private MinioClient minioClient;

    private MinioProperties minioProperties;

    @Autowired
    public void setMinioClient(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Autowired
    public void setMinioProperties(MinioProperties minioProperties) {
        this.minioProperties = minioProperties;
    }

    @Override
    public String upload(MultipartFile file) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {
        // 若不存在则创建一个新 bucket
        createBucketIfAbsent();

        // 设置唯一的文件名
        String filename = new SimpleDateFormat("yyyyMMdd").format(new Date())
                + "/" + UUID.randomUUID() + "-" + file.getOriginalFilename();

        // 上传文件
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(filename)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType()).build());

        // 返回文件的 url
        return String.join("/", minioProperties.getEndpoint(),
                minioProperties.getBucketName(),
                filename);
    }

    @Override
    public String upload(String base64Image, String originalFilename) throws ServerException,
            InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException {
        // 若不存在则创建一个新 bucket
        createBucketIfAbsent();

        // 1. 提取纯 Base64 数据
        String base64Data = base64Image;
        if (base64Image != null && base64Image.contains(",")) {
            base64Data = base64Image.split(",", 2)[1];
        }

        // 2. 解码为字节数组
        byte[] imageBytes = Base64.getDecoder().decode(base64Data);

        // 3. 自动推断 Content-Type
        String contentType = inferContentType(base64Image);

        // 4. 设置唯一的文件名
        String filename = new SimpleDateFormat("yyyyMMdd").format(new Date())
                + "/" + UUID.randomUUID() + "-" + originalFilename;

        // 5. 上传文件
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(filename)
                .stream(new ByteArrayInputStream(imageBytes), imageBytes.length, -1)
                .contentType(contentType)
                .build());

        // 6. 返回文件的 url
        return String.join("/", minioProperties.getEndpoint(),
                minioProperties.getBucketName(),
                filename);
    }

    private void createBucketIfAbsent() throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(minioProperties.getBucketName())
                .build());
        if (!bucketExists) {
            // 创建一个新桶
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .build());

            // 设置权限
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .config(createBucketPolicyConfig(minioProperties.getBucketName()))
                    .build());
        }
    }

    /**
     * 推断文件类型
     * @param base64String base64字符串
     * @return 文件类型
     */
    private String inferContentType(String base64String) {
        if (base64String != null && base64String.startsWith("data:image/png")) {
            return "image/png";
        } else if (base64String != null && (base64String.startsWith("data:image/jpeg")
                || base64String.startsWith("data:image/jpg"))) {
            return "image/jpeg";
        } else if (base64String != null && base64String.startsWith("data:image/gif")) {
            return "image/gif";
        } else {
            return "application/octet-stream";
        }
    }

    private String createBucketPolicyConfig(String bucketName) {
        return """
                {
                  "Statement" : [ {
                    "Action" : "s3:GetObject",
                    "Effect" : "Allow",
                    "Principal" : "*",
                    "Resource" : "arn:aws:s3:::%s/*"
                  } ],
                  "Version" : "2012-10-17"
                }
                """.formatted(bucketName);
    }
}
