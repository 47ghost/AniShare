package com.anishare.util;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyun.oss.common.comm.SignVersion;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
public class ImageAliyunOSS {

    private static final String endpoint="https://oss-cn-beijing.aliyuncs.com";
    private static final String bucketName="anishare-image";
    private static final String region="cn-beijing";
    private static final long MAX_FILE_SIZE = 30 * 1024 * 1024; // 30MB


    public static String upload(byte[] content, String originalFilename) throws Exception {
        // 检查文件大小
        if (content.length > MAX_FILE_SIZE) {
            throw new RuntimeException("文件大小不能超过30MB");
        }

        // 从环境变量中获取访问凭证
        EnvironmentVariableCredentialsProvider credentialsProvider =
                CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();

        // 按照参考格式生成文件路径：uploads/yyyy/MM/yyyyMMddHHmmssSSS.ext
        LocalDateTime now = LocalDateTime.now();
        String yearMonth = now.format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = "uploads/" + yearMonth + "/" + timestamp + fileExtension;

        // 创建OSSClient实例
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(clientBuilderConfiguration)
                .region(region)
                .build();

        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(content));
        } finally {
            ossClient.shutdown();
        }

        return endpoint.split("//")[0] + "//" + bucketName + "." + endpoint.split("//")[1] + "/" + objectName;
    }

}
