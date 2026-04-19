package com.yzy.hitch.account.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yzy.hitch.commons.enums.BusinessErrors;
import com.yzy.hitch.commons.exception.BusinessRuntimeException;
import com.yzy.hitch.modules.po.VehiclePO;
import okhttp3.*;
import org.apache.commons.io.FileUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;
@Component
public class AiHelper {
    @Value("${baidu.ai.api-key}")
    private String API_KEY;
    @Value("${baidu.ai.secret-key}")
    private String SECRET_KEY;

    private final static Logger logger = LoggerFactory.getLogger(AiHelper.class);

    final OkHttpClient HTTP_CLIENT = new OkHttpClient().newBuilder().build();


    public static void main(String []args) throws IOException {
        String code = new AiHelper().getLicense(null);
        System.out.println(code);
    }

    /*

    图像识别，获取车牌信息
    文档（行驶证识别）：https://cloud.baidu.com/doc/OCR/s/yk3h7y3ks
    文档（车牌识别）：https://cloud.baidu.com/doc/OCR/s/ck3h7y191
    获取车辆照片url
    将url下载到某个临时文件夹
    将文件编码为base64
    调百度AI接口，返回对应信息
    对比：行驶证车牌 和 车辆车牌是否一致
    如果一致，设置车牌信息，认证通过，身份变更为车主

    简化版业务流程（至少完成）：识别车辆车牌号即可

    * */
    public String getLicense(VehiclePO vehiclePO) throws IOException {
        //TODO:任务2.1-车辆信息验证代码编写-2day
        // 1. 从VehiclePO获取车辆前部照片URL
        String imageUrl = vehiclePO.getCarFrontPhoto();

        // 2. 验证URL是否有效
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            logger.error("车辆认证失败: carFrontPhoto为空，用户未上传车辆前部照片");
            return "识别失败：请先上传车辆前部照片";
        }

        logger.info("开始处理车辆认证，用户手机: {}, 图片URL: {}", vehiclePO.getPhone(), imageUrl);

        File tempImageFile = null;
        try {
            // 3. 下载图片到临时文件
            tempImageFile = downloadImage(imageUrl);

            // 4. 将图片转换为Base64
            byte[] fileBytes = Files.readAllBytes(tempImageFile.toPath());
            String base64Image = Base64.getEncoder().encodeToString(fileBytes);
            String encodedImage = URLEncoder.encode(base64Image, "UTF-8");

            // 5. 获取Access Token
            String accessToken = getAccessToken();

            // 6. 调用百度车牌识别API
            String licenseNumber = callBaiduLicenseAPI(accessToken, encodedImage);

            // 7. 验证识别结果
            if (licenseNumber == null || licenseNumber.contains("失败") || licenseNumber.contains("未识别")) {
                logger.warn("车牌识别结果不理想: {}", licenseNumber);
                return "识别失败：无法识别有效车牌";
            }

            logger.info("车辆认证成功，识别车牌: {}, 用户: {}", licenseNumber, vehiclePO.getPhone());
            return licenseNumber;

        } catch (Exception e) {
            logger.error("车牌识别过程出错", e);
            throw new IOException("车牌识别失败：" + e.getMessage());
        } finally {
            // 8. 清理临时文件
            if (tempImageFile != null && tempImageFile.exists()) {
                boolean deleted = tempImageFile.delete();
                if (!deleted) {
                    logger.warn("临时文件清理失败: {}", tempImageFile.getAbsolutePath());
                }
            }
        }
    }
    /**
     * 下载网络图片到临时目录
     */
    private File downloadImage(String imageUrl) throws IOException {
        // 创建临时目录
        String tempDirPath = System.getProperty("java.io.tmpdir") + "/hitch_ai/";
        File tempDir = new File(tempDirPath);
        if (!tempDir.exists()) {
            boolean created = tempDir.mkdirs();
            if (!created) {
                throw new IOException("无法创建临时目录: " + tempDirPath);
            }
        }

        // 生成唯一文件名
        String fileName = "vehicle_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
        File tempFile = new File(tempDir, fileName);

        logger.debug("下载图片: {} -> {}", imageUrl, tempFile.getAbsolutePath());

        // 下载文件
        FileUtils.copyURLToFile(
                new URL(imageUrl),
                tempFile,
                10000,  // 10秒连接超时
                60000   // 60秒读取超时
        );

        // 验证文件
        if (!tempFile.exists() || tempFile.length() == 0) {
            throw new IOException("下载的图片文件无效或为空");
        }

        logger.debug("图片下载成功，大小: {} bytes", tempFile.length());
        return tempFile;
    }
    /**
     * 获取百度API的Access Token
     */
    private String getAccessToken() throws IOException {
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType,
                "grant_type=client_credentials&client_id=" + API_KEY + "&client_secret=" + SECRET_KEY);

        Request request = new Request.Builder()
                .url("https://aip.baidubce.com/oauth/2.0/token")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        Response response = HTTP_CLIENT.newCall(request).execute();
        String responseStr = response.body().string();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(responseStr);
        return node.get("access_token").asText();
    }
    /**
     * 调用百度车牌识别API
     */
    private String callBaiduLicenseAPI(String accessToken, String encodedImage) throws IOException {
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "image=" + encodedImage);

        Request request = new Request.Builder()
                .url("https://aip.baidubce.com/rest/2.0/ocr/v1/license_plate?access_token=" + accessToken)
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        Response response = HTTP_CLIENT.newCall(request).execute();
        String responseStr = response.body().string();

        // 解析返回结果
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(responseStr);

        if (node.has("error_code")) {
            logger.error("百度API错误: {}", responseStr);
            return "识别失败: " + node.get("error_msg").asText();
        }

        JsonNode wordsResult = node.get("words_result");
        if (wordsResult != null && wordsResult.has("number")) {
            return wordsResult.get("number").asText();
        }

        return "未识别到车牌";
    }


}
