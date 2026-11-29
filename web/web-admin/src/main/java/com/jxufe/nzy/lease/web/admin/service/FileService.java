package com.jxufe.nzy.lease.web.admin.service;

import io.minio.errors.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public interface FileService {

    /**
     * 上传文件到 minio
     * @param file 待上传的文件
     * @return 文件的 url
     */
    String upload(MultipartFile file) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException;

    /**
     * 上传文件到 minio
     * @param base64Image base64Image 待上传的图片（base64）
     * @param originalFilename 上传文件的原始文件名
     * @return 文件的 url
     */
    String upload(String base64Image, String originalFilename) throws ServerException,
            InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException;
}
