package com.openlibing.platformrelease.openeuler.taskhandler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanSoftwareModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import com.openlibing.platformrelease.openeuler.entity.vo.CveScanVo;
import com.openlibing.platformrelease.openeuler.enums.LtsScanStatusType;
import com.openlibing.platformrelease.openeuler.enums.LtsScanTaskStatusEnum;
import com.openlibing.platformrelease.openeuler.enums.ProjectConstants;
import com.openlibing.platformrelease.openeuler.impl.VssDelegateImpl;
import com.openlibing.platformrelease.openeuler.operation.CveReleaseScanOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsSafeScanOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * LTS版本安全扫描任务类
 */
@Slf4j
@Component
public class LtsRoundScanTask {

    @Autowired
    private LtsSafeScanOperation ltsSafeScanOperation;
    @Autowired
    VssDelegateImpl vssDelegate;
    @Autowired
    CveReleaseScanOperation cveReleaseScanOperation;

    public static final String FILE_PATH = "/opt/app/openlibing/lts_vss/rpm_temp/";

    public void executeScanTask(String scanTaskId) {
        log.info("LTS version security scan task started");
        long timeMillis = System.currentTimeMillis();
        String downFilePath = FILE_PATH + timeMillis; // 下载保存路径
        String zipFilePath = FILE_PATH + timeMillis + "_zip"; // 压缩包保存路径
        File downPath = new File(downFilePath);
        File zipPath = new File(zipFilePath);

        // 1.查询任务
        Query query = new Query(
                new Criteria()
                        .orOperator(
                                Criteria.where("taskStatus").is(LtsScanTaskStatusEnum.ZERO.getCode()),
                                Criteria.where("taskStatus").is(LtsScanTaskStatusEnum.THREE.getCode()).and("failCount").lte(3)
                        )
        );
        if (StringUtils.isNotBlank(scanTaskId)) {
            query.addCriteria(Criteria.where("_id").is(scanTaskId));
        } else {
            query.limit(1);
        }
        query.with(Sort.by(Sort.Direction.ASC, "scanSort"));
        LtsReviewScanTaskModel scanTaskModel = ltsSafeScanOperation.queryScanTask(query);
        if (ObjectUtils.isEmpty(scanTaskModel)) {
            log.info("No executable tasks");
            return;
        }
        scanTaskId = scanTaskModel.getId();
        try {
            downPath.mkdirs();
            zipPath.mkdirs();
            // 2.开启任务
           ltsSafeScanOperation.updateTaskStatus(scanTaskId, LtsScanTaskStatusEnum.ONE.getCode());
           // 3.查询任务软件包列表
            List<LtsReviewScanSoftwareModel> softwareList = ltsSafeScanOperation.querySoftwareList(scanTaskModel.getId());
            for (LtsReviewScanSoftwareModel softwareModel : softwareList) {
                String filePath = softwareModel.getFilePath();
                try {
                    // 4.下载软件包
                    downloadRpm(filePath, downPath);
                    // 5.病毒扫描
                    // 6.验签
                } catch (BusinessException e) {
                    log.error("LTS version security scan task execution failed", e);
                }
            }


            // 7.打包、上传创建漏扫任务
            if (LtsScanStatusType.CAN_EXECUTE.equals(scanTaskModel.getBinaryVulnerabilityScan())
                    || (LtsScanStatusType.EXECUTE_FAILED.equals(scanTaskModel.getBinaryVulnerabilityScan()))) {
                try {
                    String binaryVulnerabilityScanTaskId = zipAndUploadRpm(downPath
                            , zipFilePath
                            , scanTaskModel.getTaskName()
                            , scanTaskModel.getSoftwareTotalSize().toString()
                            , scanTaskModel.getRoundId()
                            , scanTaskId);
                    ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScanTaskId", binaryVulnerabilityScanTaskId);
                    ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScan", LtsScanStatusType.EXECUTING);
                } catch (Exception e) {
                    log.error("Vulnerability scan task failed", e);
                    ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScan", LtsScanStatusType.EXECUTE_FAILED);
                    throw new BusinessException("漏扫任务失败", 400);
                }
            }


            // 8.完成任务
            ltsSafeScanOperation.updateTaskStatus(scanTaskId, LtsScanTaskStatusEnum.TWO.getCode());
        } catch (Exception e) {
            log.error("LTS version security scan task execution failed", e);
            ltsSafeScanOperation.updateTaskStatus(scanTaskId, LtsScanTaskStatusEnum.THREE.getCode());
            ltsSafeScanOperation.updateTaskIntegerFieldById(scanTaskId, "failCount", scanTaskModel.getFailCount() + 1);
        } finally {
            // 删除临时文件夹
            deleteFolder(downPath);
            deleteFolder(zipPath);
        }
        log.info("LTS version security scan task finished, took {}s", (System.currentTimeMillis() - timeMillis) / 1000);
    }

    // 下载软件包
    public void downloadRpm(String filePath, File file) throws BusinessException {
        Response response = HttpRequestUtil.sendGetOrDelete(filePath, null, "GET");
        if (response == null) {
            log.error("HTTP request failed, response is null: {}", filePath);
            throw new BusinessException("HTTP请求失败，response为null", 400);
        }
        if (response.body() == null) {
            log.error("HTTP response body is empty: {}", filePath);
            throw new BusinessException("HTTP响应体为空", 400);
        }
        try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(file.getAbsoluteFile() + filePath.substring(filePath.lastIndexOf("/"))));
             InputStream inputStream = response.body().byteStream()) {
            // 从输入流中读取数据，并写入到输出流中
            byte[] buffer = new byte[1024 * 1024 * 2];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                outputStream.flush();
            }
            outputStream.flush();
        } catch (IOException e) {
            log.error("Release package file download failed: " + filePath, e);
            throw new BusinessException("发布包文件下载失败", 400);
        }
    }

    // 打包、上传创建漏扫任务
    public String zipAndUploadRpm(File downFile, String zipFilePath, String taskName, String softwareTotalSize, String roundId, String scanTaskId) throws BusinessException {
        taskName = taskName.replace(File.separator, "-");
        String zipFilePathName = zipFilePath + File.separator + taskName + ".zip";
        // 1.rpm包打包压缩
        try (FileOutputStream fos = new FileOutputStream(zipFilePathName);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipFile(downFile, downFile.getName(), zos);
        } catch (IOException e) {
            throw new BusinessException("rpm包打包压缩失败", 400);
        }
        // 2.rpm包上传、创建华为云漏扫任务
        try {
            // 2.1 华为云-创建漏扫任务
            File zipFile = new File(zipFilePathName);
            String iamToken = vssDelegate.getIamToken();
            Response response = vssDelegate.getCreateTaskResponse(zipFile, iamToken);
            if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE || response.body() == null) {
                throw new BusinessException("华为云-创建漏扫任务失败", 400);
            }
            String taskString = response.body().string();
            JSONObject taskJsonObject = JSON.parseObject(taskString);
            Object taskResultString = taskJsonObject.get("data");
            JSONObject result = new JSONObject();
            if (Objects.nonNull(taskResultString)) {
                result = JSON.parseObject(taskResultString.toString());
            }
            if (Objects.isNull(result.get("file_path")) || Objects.isNull(result.get("upload_id"))) {
                result = null;
            }
            String filePath = result.get("file_path").toString(); // 文件保存路径
            String fileName = result.get("file_name").toString();
            String uploadId = result.get("upload_id").toString(); // 分片上传任务id
            // 2.2 华为云-分片上传任务
            if (vssDelegate.shardUploadToVss(zipFilePath, zipFile, result)) {
                throw new BusinessException("华为云-发布上传文件失败", 400);
            }
            // 2.3 华为云-停止文件上传
            Response stopResponse = vssDelegate.stopUploadTask(filePath, fileName, uploadId);
            if (stopResponse.code() != 200) {
                throw new BusinessException("华为云-发布流水线文件上传停止异常", 400);
            }
            // 2.4 华为云-开始扫描任务
            Response startResponse = vssDelegate.startScanningTask(filePath, fileName);
            if (startResponse.code() != ProjectConstants.CommonNumber.SUCCESS_CODE || Objects.isNull(startResponse.body())) {
                throw new BusinessException("华为云-发布流水线扫描执行失败", 400);
            }
            String taskId = vssDelegate.getScanTaskId(startResponse);
            startResponse.close();
            if (StringUtils.isBlank(taskId)) {
                throw new BusinessException("华为云-扫描执行失败", 400);
            }
            saveScanTask(softwareTotalSize, roundId, taskName, filePath, uploadId, taskId, scanTaskId);
            return taskId;
        } catch (Exception e) {
            log.error("rpm package upload and Huawei Cloud vulnerability scan task creation failed", e);
            throw new BusinessException("rpm包上传、创建华为云漏扫任务失败", 400);
        }
    }

    private void zipFile(File fileToZip, String fileName, ZipOutputStream zos) throws IOException {
        if (fileToZip.isDirectory()) {
            if (fileName.endsWith("/")) {
                zos.putNextEntry(new ZipEntry(fileName));
            } else {
                zos.putNextEntry(new ZipEntry(fileName + "/"));
            }
            zos.closeEntry();
            File[] children = fileToZip.listFiles();
            for (File childFile : children) {
                zipFile(childFile, fileName + "/" + childFile.getName(), zos);
            }
            return;
        }
        try (FileInputStream fis = new FileInputStream(fileToZip)) {
            ZipEntry zipEntry = new ZipEntry(fileName);
            zos.putNextEntry(zipEntry);
            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zos.write(bytes, 0, length);
            }
            zos.closeEntry();
        }
    }

    private void deleteFolder(File folder) {
        if (folder.exists()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.delete()) {
                        log.warn("Unable to delete file: {}", file.getAbsolutePath());
                    }
                }
            }
            if (!folder.delete()) {
                log.warn("Unable to delete folder: {}", folder.getAbsolutePath());
            } else {
                log.info("{} file deleted successfully!", folder.getAbsolutePath());
            }
        }
    }

    private void saveScanTask(String softwareTotalSize, String roundId, String taskName, String filePath, String uploadId, String taskId, String scanTaskId) {
        LtsReviewRoundScanModel roundScanModel = ltsSafeScanOperation.queryLtsReviewRoundScanDetails(roundId);
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setUserName(roundScanModel.getCreatorName());
        cveScanVo.setUserId(roundScanModel.getCreatorId());
        cveScanVo.setTaskDescription("LTS版本发布流水线任务");
        cveScanVo.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        cveScanVo.setScanState(ProjectConstants.CveScanState.SCAN);
        cveScanVo.setIsScan(ProjectConstants.CommonNumber.NUMBER_ZERO);
        cveScanVo.setFileName(taskName);
        cveScanVo.setFilePath(filePath);
        cveScanVo.setFileSize(convertKiBToMB(softwareTotalSize));
        cveScanVo.setUploadId(uploadId);
        cveScanVo.setTaskId(taskId);
        cveScanVo.setReleaseParentId(scanTaskId);
        cveReleaseScanOperation.saveChildTask(cveScanVo);
    }

    // KiB 转化为 MB
    public static String convertKiBToMB(String sizeInKiB) {
        try {
            BigDecimal kiBToMB = new BigDecimal(1024);
            BigDecimal sizeInKiBDecimal = new BigDecimal(sizeInKiB);
            BigDecimal sizeInMB = sizeInKiBDecimal.divide(kiBToMB, 2, BigDecimal.ROUND_HALF_UP);
            return sizeInMB.toString();
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
