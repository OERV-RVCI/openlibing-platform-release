package com.openlibing.platformrelease.openeuler.taskhandler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.ExecCmdUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.LinuxCommandInjectCheck;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.entity.po.ArchiveInfoPO;
import com.openlibing.platformrelease.openeuler.entity.po.PublishFilePO;
import com.openlibing.platformrelease.openeuler.entity.po.PublishResultPO;
import com.openlibing.platformrelease.openeuler.entity.po.virusscan.VirusScanDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * app-publish发布验签
 */
@Slf4j
@Component
public class PublishVerifyTask {

    @Value("${verify.gpgUrl}")
    private String gpgUrl;
    @Value("${verify.gpgName}")
    private String gpgName;
    @Value("${verify.rpmKey}")
    private String rpmKey;

    @Value("${gitee.url.prefix}")
    private String GITEE_URL_PREFIX;

    public static final String VIRUS_LOCAL_FOLDER = "/opt/app/openlibing/virus/scan/";
    public static final String VERIFY_LOCAL_FOLDER = "/opt/app/openlibing/verify/scan/";

    /**
     * 获取软件包类型
     * 区分出everything还是epol的软件包
     *
     * @param versionNumSub 版本号
     * @param softwareList 软件包名称
     * @return 软件包类型
     */
    public Map<String, String> returnEverythingOrEpol(String versionNumSub, Set<String> softwareList) {
        Set<String> everythingSet = new HashSet<>();
        Set<String> epolSet = new HashSet<>();
        Set<String> othersSet = new HashSet<>();
        //复制到临时文件
        String inputFilePath = "/template/versionNum.repo";
        String tmpDir = System.getProperty("java.io.tmpdir");
        // 确保路径正确分隔
        if (!tmpDir.endsWith(File.separator)) {
            tmpDir += File.separator;
        }
        String outputFilePath = tmpDir + versionNumSub + "-temp.repo";

        try {
            if (!LinuxCommandInjectCheck.checkCommand(outputFilePath)) {
                throw new BusinessException("command check fail", 400);
            }
            readAndCopyFile(inputFilePath, outputFilePath, versionNumSub);

            for (String software : softwareList) {
                // 执行命令
                String[] repos = {"published-everything", "published-everything-src", "published-update-src", "published-Epol-src", "published-Epol-update-src"};
                for (String repo : repos) {
                    if (!LinuxCommandInjectCheck.checkCommand(software)) {
                        throw new BusinessException("command check fail", 400);
                    }
                    String[] cmdArray = {"dnf", "info", software, "-c", outputFilePath, "--repo", repo};
                    String output = ExecCmdUtil.executeCmdArray(cmdArray);

                    if (StringUtils.isNotBlank(output) && output.contains("Available Packages")) {
                        if (repo.contains("Epol")) {
                            epolSet.add(software);
                        } else {
                            everythingSet.add(software);
                        }
                    }
                }
                if (!everythingSet.contains(software) && !epolSet.contains(software)) {
                    othersSet.add(software);
                }
            }
        } catch (Exception e) {
            log.error("Error occurred while querying software package types", e);
        } finally {
            // 删除临时文件
            File tempFile = new File(outputFilePath);
            if (tempFile.delete()) {
                log.info("File {} deleted successfully!", outputFilePath);
            }
        }
        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("everythingSetString", String.join(",", everythingSet));
        resultMap.put("epolSetString", String.join(",", epolSet));
        resultMap.put("othersSetString", String.join(",", othersSet));
        return resultMap;
    }

    // 读取文件并复制
    public void readAndCopyFile(String inputFilePath, String outputFilePath, String versionNumSub) throws IOException {
        try (InputStream inputStream = new ClassPathResource(inputFilePath).getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             FileWriter writer = new FileWriter(outputFilePath)) {

            // 读取整个文件内容
            StringBuilder fileContent = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                fileContent.append(line).append(System.lineSeparator());
            }

            // 替换{versionNum}为传入的versionNum
            String modifiedContent = fileContent.toString().replace("{versionNum}", versionNumSub);

            // 写入修改后的内容
            writer.write(modifiedContent);

            log.info("File content successfully copied from {} to {}", inputFilePath, outputFilePath);
        } catch (IOException e) {
            log.error("IO exception occurred while processing file, target path: {}", outputFilePath, e);
            throw new IOException("IO exception occurred while processing file: " + e.getMessage(), e);
        }
    }

    /**
     * 下载软件包、执行病毒扫描
     *
     * @param reviewId 评审单id
     * @param fileUrlList 软件包url列表
     * @return 扫描结果
     */
    public List<VirusScanDetail> executeVirusScanning(String reviewId, List<String> fileUrlList) {
        List<VirusScanDetail> details = new ArrayList<>();
        String localFolder = VIRUS_LOCAL_FOLDER + reviewId;

        for (String fileUrl : fileUrlList) {
            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
            String fileFolder = localFolder + File.separator + fileName;
            try {
                // 防止路径穿越校验
                if (!validatePathDir(fileFolder, VIRUS_LOCAL_FOLDER)) {
                    throw new BusinessException("dir check fail", 400);
                }
                // 下载软件包
                String downloadResult = downloadForUrl(fileUrl, fileFolder);
                if ("fail".equals(downloadResult)){
                    details.add(createVirusScanDetail(reviewId, fileName, "fail", "download fail"));
                    continue;
                }
                // Linux命令注入校验
                if (!LinuxCommandInjectCheck.checkCommand(fileUrl)) {
                    throw new BusinessException("command check fail", 400);
                }
                String scanDetails = ExecCmdUtil.executeCmd("clamscan " + fileFolder);
                String scanResult = (StringUtils.isBlank(scanDetails) || !scanDetails.contains(": OK")) ? "fail" : "success";

                details.add(createVirusScanDetail(reviewId, fileName, scanResult, scanDetails));
            } catch (Exception e) {
                log.error("Error occurred while executing virus scanning", e);
            } finally {
                cleanUpTempFiles(fileFolder);
            }
        }

        return details;
    }

    // 下载软件包
    public String downloadForUrl(String url, String dir) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            // 发送请求并接收响应
            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            // 获取文件长度
            HttpHeaders headers = response.headers();
            String contentLength = headers.firstValue("Content-Length").orElse("0");
            int fileLength = Integer.parseInt(contentLength);

            // 如果文件长度为0或文件不存在
            if (fileLength <= 0) {
                return "fail";
            }

            // 检查并创建目录
            File outputFile = new File(dir);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean dirsCreated = parentDir.mkdirs();
                if (!dirsCreated && !parentDir.exists()) {
                    log.error("Failed to create directories for path: {}", dir);
                    return "fail";
                }
            }

            // 使用try-with-resources来确保输入流和输出流被正确关闭
            try (InputStream inputStream = response.body();
                 FileOutputStream outputStream = new FileOutputStream(dir)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                // 将文件从输入流读取到输出流
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            return "success";
        } catch (IOException | InterruptedException e) {
            log.error("Error occurred while downloading file: {}", e.getMessage());
            return "fail";
        }
    }

    // 删除临时文件
    public void cleanUpTempFiles(String deleteFolder) {
        try {
            // Linux命令注入校验
            if (!LinuxCommandInjectCheck.checkCommand(deleteFolder)) {
                throw new BusinessException("command check fail", 400);
            }
            ExecCmdUtil.executeCmd("rm -rf " + deleteFolder);
        } catch (Exception e) {
            log.error("Failed to delete temporary files", e);
        }
    }

    // 防止路径穿越校验
    public static Boolean validatePathDir(String path, String tempDirPath) {
        try {
            File dirFile = new File(path);
            return dirFile.getCanonicalPath().startsWith(tempDirPath);
        } catch (IOException e) {
            log.error("Failed to validate path", e);
        }
        return false;
    }

    // 创建VirusScanDetail对象
    private VirusScanDetail createVirusScanDetail(String reviewId, String fileName, String result, String details) {
        return VirusScanDetail.builder()
                .reviewId(reviewId)
                .fileName(fileName)
                .virusScanResult(result)
                .details(details)
                .build();
    }

    /**
     * 下载软件包、执行验签
     *
     * @param reviewId 评审单id
     * @param files 软件包url列表
     * @return 扫描结果
     */
    public PublishResultPO executeVerifySignature(String reviewId, List<PublishFilePO> files) {
        PublishResultPO resultPO = new PublishResultPO();
        resultPO.setResult("success");
        String localFolder = VERIFY_LOCAL_FOLDER + reviewId;
        String rpmKeyDecrypt = SecurityManagerUtil.decrypt(rpmKey);
        String gpgNameDecrypt = SecurityManagerUtil.decrypt(gpgName);

        for (PublishFilePO file : files) {
            String fileUrl = file.getUrl();
            String fileName = file.getName();
            String fileFolder = localFolder + File.separator + fileName;
            try {
                // 防止路径穿越校验
                if (!validatePathDir(fileFolder, VERIFY_LOCAL_FOLDER)) {
                    throw new BusinessException("dir check fail", 400);
                }
                // 下载软件包
                String downloadResult = downloadForUrl(fileUrl, fileFolder);
                if ("fail".equals(downloadResult)){
                    file.setVerifyResult("download fail");
                    continue;
                }
                // Linux命令注入校验
                if (!LinuxCommandInjectCheck.checkCommand(fileUrl)) {
                    throw new BusinessException("command check fail", 400);
                }

                if (!rpmVerify(fileFolder, rpmKeyDecrypt, gpgNameDecrypt)) {
                    file.setVerifyResult(fileName + " digests signatures not OK.");
                    resultPO.setResult("fail");
                } else {
                    file.setVerifyResult("success");
                }

            } catch (Exception e) {
                log.error("Error occurred while verifying signature: {}", e.getMessage());
            } finally {
                cleanUpTempFiles(fileFolder);
            }
        }

        resultPO.setFiles(files);
        return resultPO;
    }

    public boolean rpmVerify(String filePath, String rpmKeyDecrypt, String gpgNameDecrypt) {
        try {
            String rpmQueryResult = ExecCmdUtil.executeCmd("rpm -q gpg-pubkey-*");
            // 检查 rpmKey 是否已经存在
            if (!rpmQueryResult.contains(rpmKeyDecrypt)) {
                // 仅当没有找到时才执行下载和导入操作
                String downloadResult = ExecCmdUtil.executeCmd("wget " + gpgUrl);
                if (downloadResult.contains("error")) {
                    throw new IOException("下载 GPG 公钥失败: " + downloadResult);
                }
                String importResult = ExecCmdUtil.executeCmd("rpm --import " + gpgNameDecrypt);
                if (importResult.contains("error")) {
                    throw new IOException("导入 GPG 公钥失败: " + importResult);
                }
            }
            // 执行 rpm 验证命令
            String rpmVerifyResult = ExecCmdUtil.executeCmd("rpm -K " + filePath);
            // 返回是否验证成功
            return rpmVerifyResult != null && rpmVerifyResult.contains("OK") && !rpmVerifyResult.contains("not");
        } catch (Exception e) {
            log.error("Error occurred while rpmVerify: {}", e.getMessage());
            return false;
        }
    }

    public boolean archiveBulletinAndReview(ArchiveInfoPO archiveInfo) {
        // 写出发布公告
        String bulletinName = archiveInfo.getBulletinArchivePath() + archiveInfo.getVersionNum() + "_publishBulletin.html";
        boolean bulletinResult = uploadFile2Gitee(archiveInfo, bulletinName, archiveInfo.getBulletin());
        // 写出发布详情
        String reviewName = archiveInfo.getReviewArchivePath() + archiveInfo.getVersionNum() + "_reviewDetails.md";
        boolean reviewResult = uploadFile2Gitee(archiveInfo, reviewName, archiveInfo.getReviewDetail());
        return bulletinResult && reviewResult;
    }

    public boolean uploadFile2Gitee(ArchiveInfoPO archiveInfo, String filePath, byte[] fileContent) {
        String owner = archiveInfo.getOwner();
        String repoName = archiveInfo.getRepoName();
        String accessToken = archiveInfo.getGiteeUploadAccessToken();
        String branch = archiveInfo.getBranch();
        String getUrl = GITEE_URL_PREFIX + "/repos/" + owner + "/" + repoName + "/contents/" + filePath +
                "?access_token=" + accessToken + "&ref=" + branch;
        String getResponseContent = HttpRequestUtil.doGet(getUrl);
        String fileContentBase64 = Base64.encodeBase64String(fileContent);
        String url = GITEE_URL_PREFIX + "/repos/" + owner + "/" + repoName + "/contents/" + filePath;
        Map<Object, Object> paramJson = new HashMap<>();
        paramJson.put("access_token", accessToken);
        paramJson.put("content", fileContentBase64);
        paramJson.put("path", filePath);
        paramJson.put("branch", branch);
        String uploadResponseContent;
        // 判断文件是否已经存在，存在则更新
        if(StringUtils.isEmpty(getResponseContent) || getResponseContent.contains("[]")) {
            paramJson.put("message", "Add file" + filePath);
            uploadResponseContent = HttpRequestUtil.doPost(url, JSON.toJSONString(paramJson));
        } else {
            JSONObject object = JSONObject.parseObject(getResponseContent);
            // 要更新的文件的原始 SHA 值。
            paramJson.put("sha", object.getObject("sha", String.class));
            paramJson.put("message", "Update file" + filePath);
            uploadResponseContent = HttpRequestUtil.doPut(url, JSON.toJSONString(paramJson));
        }
        return uploadResponseContent.contains("content") && uploadResponseContent.contains("commit");
    }

}
