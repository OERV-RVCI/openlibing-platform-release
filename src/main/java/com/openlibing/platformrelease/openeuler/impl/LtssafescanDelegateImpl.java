package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.PermissionsVerifyUtil;
import com.openlibing.platformrelease.openeuler.delegate.LtssafescanDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanSoftwareModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import com.openlibing.platformrelease.openeuler.entity.vo.lts.LtsReviewRoundScanAddressVo;
import com.openlibing.platformrelease.openeuler.entity.vo.lts.LtsReviewRoundScanVo;
import com.openlibing.platformrelease.openeuler.enums.LtsScanStatusType;
import com.openlibing.platformrelease.openeuler.enums.LtsScanTaskStatusEnum;
import com.openlibing.platformrelease.openeuler.enums.ProjectConstants;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.CveReleaseScanOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsSafeScanOperation;
import com.openlibing.platformrelease.openeuler.taskhandler.LtsRoundScanTask;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LtssafescanDelegateImpl implements LtssafescanDelegate {

    @Autowired
    private LtsSafeScanOperation ltsSafeScanOperation;
    @Autowired
    private LtsRoundScanTask ltsRoundScanTask;

    @Autowired
    VssDelegateImpl vssDelegate;
    @Autowired
    CveReleaseScanOperation cveReleaseScanOperation;

    @Value("${vss.scan.task.url}")
    private String VSS_SCAN_TASK_URL;

    @Value("${platform.lts.scan.address}")
    private String ltsScanAddress;


    /**
     * 新增安全扫描
     *
     * @param ltsReviewRoundScanModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse addRoundScan(LtsReviewRoundScanModel ltsReviewRoundScanModel, String userId) {
        MultiResponse multiResponse = verifyLtsReviewScanRound(ltsReviewRoundScanModel, userId);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }
        try {
            // 1.保存扫描
            LtsReviewRoundScanModel scanModel = ltsSafeScanOperation.addLtsReviewRoundScanModel(ltsReviewRoundScanModel, userId);
            // 2.保存扫描地址
            String scanUrl = ltsReviewRoundScanModel.getScanUrl();
            LinkedHashMap<String, String> addressMap = new LinkedHashMap<>();
            if (scanUrl.endsWith("Packages") || scanUrl.endsWith(("Packages/"))) {
                this.getSingleAddressUrlList(scanUrl, addressMap);
            } else {
                this.getAddressUrlList(scanUrl, addressMap);
            }
            List<LtsReviewRoundScanAddressModel> scanAddressModelList = this.saveScanAddress(scanModel, addressMap);
            // 3.保存扫描软件包,拆分任务
            CompletableFuture.runAsync(() -> {
                this.saveSoftwareAndTask(scanModel, scanAddressModelList, userId);
            });
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            Optional.ofNullable(ltsReviewRoundScanModel.getRoundId())
                    .ifPresent(roundId -> {
                        this.deleteRoundScan(roundId, userId);
                    });
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    // 轮次地址拼接
    public void getAddressUrlList(String scanUrl, LinkedHashMap<String, String> addressMap) throws BusinessException {
        // 确保 scanUrl 格式统一
        scanUrl = scanUrl.endsWith("/") ? scanUrl : scanUrl + "/";

        // 构建 URL 并加入到 addressMap
        List<Map<String, String>> scanConfig = JSON.parseObject(ltsScanAddress,
                new TypeReference<List<Map<String, String>>>() {});

        for (Map<String, String> entry : scanConfig) {
            String base = entry.get("basePath");
            String subPath = entry.get("arch");
            addAddress(addressMap, scanUrl, base, subPath);
        }
        if (addressMap.isEmpty()) {
            throw new BusinessException("保存软件包失败，请检查扫描路径，未添加任何有效地址", 400);
        }
    }

    private void addAddress(LinkedHashMap<String, String> addressMap, String scanUrl, String basePath, String arch) {
        String key = basePath + "-" + arch;
        String url = scanUrl;

        if (org.apache.commons.lang3.StringUtils.isNotBlank(basePath)) {
            url += basePath + "/";
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(arch)) {
            url += arch + "/";
        }
        url += "Packages/";

        // 如果路径有效才加入
        if (testScanUrl(url)) {
            addressMap.put(key, url);
        }
    }

    public boolean testScanUrl(String scanUrl) {
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();
            Request request = new Request.Builder()
                    .url(scanUrl)
                    .build();
            try (Response response = client.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (IOException e) {
            return false;
        }
    }

    public void getSingleAddressUrlList(String scanUrl, LinkedHashMap<String, String> addressMap) throws BusinessException {
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();
            Request request = new Request.Builder()
                    .url(scanUrl)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new BusinessException("保存软件包失败，请检查扫描路径", 400);
                }
            }
        } catch (IOException e) {
            throw new BusinessException("保存软件包失败，请检查扫描路径", 400);
        }

        String trimmedUrl = scanUrl.endsWith("/") ? scanUrl.substring(0, scanUrl.length() - 1) : scanUrl;
        String[] parts = trimmedUrl.split("/");
        String secondLast = parts[parts.length - 3];
        String thirdLast = parts[parts.length - 2];
        String scanUrlName = thirdLast + "-" + secondLast;
        addressMap.put(scanUrlName, scanUrl);
    }

    // 保存扫描轮次地址
    public List<LtsReviewRoundScanAddressModel> saveScanAddress(LtsReviewRoundScanModel scanModel, Map<String, String> addressMap) {
        List<LtsReviewRoundScanAddressModel> scanAddressModelList = new ArrayList<>();
        Set<String> addressNameList = addressMap.keySet();
        int scanSort = 1;
        for (String addressName : addressNameList) {
            LtsReviewRoundScanAddressModel addressModel = new LtsReviewRoundScanAddressModel();
            addressModel.setDelFlag(YesOrNoEnum.NO.getCode());
            addressModel.setReviewId(scanModel.getReviewId());
            addressModel.setRoundId(scanModel.getRoundId());
            addressModel.setRoundScanId(scanModel.getId());
            addressModel.setScanName(addressName);
            addressModel.setScanUrl(addressMap.get(addressName));
            addressModel.setScanSort(Integer.toString(scanSort++));
            scanAddressModelList.add(addressModel);
        }
        return ltsSafeScanOperation.addLtsReviewRoundScanAddress(scanAddressModelList);
    }

    // 保存扫描软件包,拆分任务
    public void saveSoftwareAndTask(LtsReviewRoundScanModel scanModel, List<LtsReviewRoundScanAddressModel> scanAddressModelList, String userId) {
        double maxSizeKib = 2 * 1024 * 1024;
        double maxSingleSizeKib = 1 * 1024 * 1024;
        try {
            for (LtsReviewRoundScanAddressModel addressModel : scanAddressModelList) {
                int taskSort = 1;

                OkHttpClient client = new OkHttpClient().newBuilder()
                        .connectTimeout(30, TimeUnit.SECONDS)
                        .readTimeout(30, TimeUnit.SECONDS)
                        .writeTimeout(30, TimeUnit.SECONDS)
                        .build();
                Request request = new Request.Builder().url(addressModel.getScanUrl()).build();
                try (Response response = client.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        continue;
                    }
                    // 获取网页内容并解析
                    String content = response.body().string();
                    Document doc = Jsoup.parse(content);
                    Elements trElements = doc.select("tr");

                    List<LtsReviewScanSoftwareModel> softwareModelList = new ArrayList<>();
                    double totalSizeKib = 0d;
                    for (Element trElement : trElements) {
                        String softwareName = null;
                        BigDecimal softwareSize = null;
                        // 获取包含文件名的元素
                        Element fileNameElement = trElement.selectFirst(".link a");
                        if (fileNameElement == null || !fileNameElement.text().endsWith(".rpm")) {
                            continue;
                        }
                        softwareName = fileNameElement.text();
                        // 获取包含文件大小的元素
                        Element sizeElement = trElement.selectFirst(".size");
                        if (sizeElement != null) {
                            String size = sizeElement.text();
                            double sizeKib = this.convertToKiBSize(size);
                            totalSizeKib += sizeKib;
                            softwareSize = new BigDecimal(Double.toString(sizeKib));
                        }
                        // 设置软件包字段
                        LtsReviewScanSoftwareModel softwareModel = new LtsReviewScanSoftwareModel();
                        softwareModel.setReviewId(scanModel.getReviewId());
                        softwareModel.setRoundId(scanModel.getRoundId());
                        softwareModel.setRoundScanId(scanModel.getId());
                        softwareModel.setRoundScanAddressId(addressModel.getId());
                        softwareModel.setSoftwareName(softwareName);
                        softwareModel.setFilePath(addressModel.getScanUrl() + softwareName);
                        softwareModel.softwareSize(softwareSize);
                        // 单个软件包达到1G时单独保存
                        if (softwareSize != null && softwareSize.doubleValue() >= maxSingleSizeKib) {
                            this.saveScanTaskAndSoftware(scanModel, addressModel, Collections.singletonList(softwareModel), softwareSize.doubleValue(), taskSort++);
                            continue;
                        } else {
                            softwareModelList.add(softwareModel);
                        }
                        // 软件包达到指定大小后 保存扫描任务、保存软件包
                        if (totalSizeKib >= maxSizeKib) {
                            this.saveScanTaskAndSoftware(scanModel, addressModel, softwareModelList, totalSizeKib, taskSort++);
                            totalSizeKib = 0d;
                            softwareModelList.clear();
                        }
                    }
                    // 保存剩余任务、软件包
                    if (!softwareModelList.isEmpty()) {
                        this.saveScanTaskAndSoftware(scanModel, addressModel, softwareModelList, totalSizeKib, taskSort++);
                    }

                } catch (Exception e) {
                    log.error("获取软件包扫描路径失败", e);
                }
            }
        } catch (Exception e) {
            log.error("保存软件包失败，请检查扫描路径", e);
            this.deleteRoundScan(scanModel.getRoundId(), userId);
        }
    }

    private void saveScanTaskAndSoftware(LtsReviewRoundScanModel roundModel, LtsReviewRoundScanAddressModel addressModel,
                                         List<LtsReviewScanSoftwareModel> softwareModelList, double totalSizeKib, int taskSort) throws BusinessException {
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setReviewId(roundModel.getReviewId());
        taskModel.setRoundId(roundModel.getRoundId());
        taskModel.setRoundScanId(roundModel.getId());
        taskModel.setRoundScanAddressId(addressModel.getId());
        taskModel.setTaskStatus(LtsScanTaskStatusEnum.ZERO.getCode());
        BigDecimal softwareTotalSize = new BigDecimal(Double.toString(totalSizeKib));
        softwareTotalSize = softwareTotalSize.setScale(2, BigDecimal.ROUND_HALF_UP);
        taskModel.setSoftwareTotalSize(softwareTotalSize);
        taskModel.setSoftwareTotalNum(new BigDecimal(Integer.toString(softwareModelList.size())));
        taskModel.setTaskName(addressModel.getScanName() + "_" + taskSort);
        taskModel.setScanSort(Integer.toString(taskSort));
        taskModel.setFailCount(0);
        taskModel.setScanStatus(LtsScanStatusType.EXECUTING);
        //漏扫
        if (YesOrNoEnum.YES.getCode().equals(roundModel.getHaveBinaryVulnerabilityScan())) {
            taskModel.setBinaryVulnerabilityScan(LtsScanStatusType.CAN_EXECUTE);
        } else if (YesOrNoEnum.NO.getCode().equals(roundModel.getHaveBinaryVulnerabilityScan())) {
            taskModel.setBinaryVulnerabilityScan(LtsScanStatusType.NOT_EXECUTE);
        } else {
            throw new BusinessException("不支持的扫描类型", 400);
        }
        // 病毒扫描
        if (YesOrNoEnum.YES.getCode().equals(roundModel.getHaveVirusScan())) {
            taskModel.setVirusScan(LtsScanStatusType.CAN_EXECUTE);
        } else if (YesOrNoEnum.NO.getCode().equals(roundModel.getHaveVirusScan())) {
            taskModel.setVirusScan(LtsScanStatusType.NOT_EXECUTE);
        } else {
            throw new BusinessException("不支持的扫描类型", 400);
        }
        // 验签
        if (YesOrNoEnum.YES.getCode().equals(roundModel.getHaveVerifySignature())) {
            taskModel.setVerifySignature(LtsScanStatusType.CAN_EXECUTE);
        } else if (YesOrNoEnum.NO.getCode().equals(roundModel.getHaveVerifySignature())) {
            taskModel.setVerifySignature(LtsScanStatusType.NOT_EXECUTE);
        } else {
            throw new BusinessException("不支持的扫描类型", 400);
        }
        // sbom扫描
        if (YesOrNoEnum.YES.getCode().equals(roundModel.getHaveSbomStatus())) {
            taskModel.setSbomStatus(LtsScanStatusType.CAN_EXECUTE);
        } else if (YesOrNoEnum.NO.getCode().equals(roundModel.getHaveSbomStatus())) {
            taskModel.setSbomStatus(LtsScanStatusType.NOT_EXECUTE);
        } else {
            throw new BusinessException("不支持的扫描类型", 400);
        }

        String taskId = ltsSafeScanOperation.addLtsReviewScanTask(taskModel);
        softwareModelList.forEach(model -> model.setScanTaskId(taskId));
        ltsSafeScanOperation.addLtsReviewScanSoftware(softwareModelList);
    }

    // 将给定的字符串（1 GiB、1 MiB、1 KiB、1 B）转换为KiB。
    public double convertToKiBSize(String softwareSize) throws BusinessException {
        double sizeInKiB;
        List<String> softwareSizeList = Arrays.asList(softwareSize.split(" "));
        String sizeString = softwareSizeList.get(0).trim();
        String unit = softwareSizeList.get(1).trim();
        BigDecimal size = new BigDecimal(sizeString);
        // 根据单位部分进行转换
        switch (unit) {
            case "GiB":
                BigDecimal giBToKiB = new BigDecimal(1024 * 1024); // GiB 到 KiB 的转换因子
                sizeInKiB = size.multiply(giBToKiB).doubleValue(); // 使用 BigDecimal 进行乘法运算
                break;
            case "MiB":
                sizeInKiB = size.multiply(BigDecimal.valueOf(1024)).doubleValue(); // MiB 到 KiB 的转换
                break;
            case "KiB":
                sizeInKiB = size.doubleValue(); // KiB 不用转换
                break;
            case "B":
                sizeInKiB = size.divide(BigDecimal.valueOf(1024), 2, BigDecimal.ROUND_HALF_UP).doubleValue(); // B 到 KiB 的转换
                break;
            default:
                throw new BusinessException("不支持的软件包单位:" + unit, 400);
        }
        // 使用 BigDecimal 来保留两位小数
        BigDecimal sizeInKiBDecimal = new BigDecimal(sizeInKiB);
        sizeInKiBDecimal = sizeInKiBDecimal.setScale(2, BigDecimal.ROUND_HALF_UP);
        return sizeInKiBDecimal.doubleValue();
    }

    // 参数校验
    public MultiResponse verifyLtsReviewScanRound(LtsReviewRoundScanModel ltsReviewScanRoundModel, String userId) {
        if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        if (StringUtils.isEmpty(ltsReviewScanRoundModel.getReviewId())) {
            return new MultiResponse().code(400).message("评审单ID不能为空");
        }
        if (StringUtils.isEmpty(ltsReviewScanRoundModel.getRoundId())) {
            return new MultiResponse().code(400).message("轮次ID不能为空");
        }
        if (StringUtils.isEmpty(ltsReviewScanRoundModel.getScanUrl())) {
            return new MultiResponse().code(400).message("扫描轮次路径地址不能为空");
        }
        if (YesOrNoEnum.NO.getCode().equals(ltsReviewScanRoundModel.getHaveBinaryVulnerabilityScan())
                && YesOrNoEnum.NO.getCode().equals(ltsReviewScanRoundModel.getHaveVirusScan())
                && YesOrNoEnum.NO.getCode().equals(ltsReviewScanRoundModel.getHaveVerifySignature())
                && YesOrNoEnum.NO.getCode().equals(ltsReviewScanRoundModel.getHaveSbomStatus())) {
            return new MultiResponse().code(400).message("无扫描内容");
        }
        LtsReviewRoundScanModel scanRoundModel = ltsSafeScanOperation.queryLtsReviewRoundScanDetails(ltsReviewScanRoundModel.getRoundId());
        if (!ObjectUtils.isEmpty(scanRoundModel)) {
            return new MultiResponse().code(400).message("该轮次扫描任务已存在");
        }
        return null;
    }

    /**
     * 删除轮次扫描
     *
     * @param roundId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse deleteRoundScan(String roundId, String userId) {
        try {
            if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
                throw new BusinessException("no permission", 400);
            }
            deleteRoundScanByRoundId(roundId);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    public void deleteRoundScanByRoundId(String roundId) {
        // 删除轮次扫描
        ltsSafeScanOperation.deleteLtsReviewRoundScanByRoundId(roundId);
        // 删除扫描轮次地址
        ltsSafeScanOperation.deleteLtsReviewRoundScanAddressByRoundId(roundId);
        // 删除扫描软件包
        ltsSafeScanOperation.removeLtsReviewScanSoftwareByRoundId(roundId);
        // 删除软件包扫描任务
        ltsSafeScanOperation.removeLtsReviewScanTaskByRoundId(roundId);
    }

    /**
     * 查询扫描详情
     * @param roundId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse queryRoundScanDetails(String roundId, String userId) {
        if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        return getRoundScanDetails(roundId, userId, true);
    }

    public MultiResponse getRoundScanDetails(String roundId, String userId, Boolean queryBinaryVulnerabilitySummary) {
        // 查询扫描
        LtsReviewRoundScanModel scanRoundModel = ltsSafeScanOperation.queryLtsReviewRoundScanDetails(roundId);
        if (ObjectUtils.isEmpty(scanRoundModel)) {
            return new MultiResponse().code(200).message("success").result(null);
        }
        // 查询扫描地址列表
        List<LtsReviewRoundScanAddressModel> addressModelList =  ltsSafeScanOperation.queryLtsReviewRoundScanAddressList(roundId);
        // 查询扫描任务
        List<LtsReviewScanTaskModel> taskModelList = ltsSafeScanOperation.queryLtsReviewScanTaskList(roundId);
        // 组装数据
        LtsReviewRoundScanVo scanRoundVo = ConvertUtils.sourceToTarget(scanRoundModel, LtsReviewRoundScanVo.class);
        List<LtsReviewRoundScanAddressVo> addressList = ConvertUtils.sourceToTarget(addressModelList, LtsReviewRoundScanAddressVo.class);
        Map<String, List<LtsReviewScanTaskModel>> taskMap = taskModelList.stream()
                .collect(Collectors.groupingBy(LtsReviewScanTaskModel::getRoundScanAddressId));
        for (LtsReviewRoundScanAddressVo addressVo : addressList) {
            List<LtsReviewScanTaskModel> taskList = taskMap.getOrDefault(addressVo.getId(), Collections.emptyList());
            addressVo.setTaskList(taskList.isEmpty() ? taskList : taskList.stream()
                    .sorted(Comparator.comparingInt(task -> {
                        try {
                            return Integer.parseInt(task.getScanSort());
                        } catch (NumberFormatException e) {
                            return Integer.MAX_VALUE;  // 如果转换失败，设置为最大值
                        }
                    }))
                    .collect(Collectors.toList()));
        }
        scanRoundVo.setAddressList(addressList);
        // 查询漏扫结果
        if (queryBinaryVulnerabilitySummary) {
            CompletableFuture.runAsync(() -> {
                queryBinaryVulnerabilitySummary(taskModelList);
            });
        }
        return new MultiResponse().code(200).message("success").result(scanRoundVo);
    }

    public void queryBinaryVulnerabilitySummary(List<LtsReviewScanTaskModel> taskModelList) {
        for (LtsReviewScanTaskModel taskModel : taskModelList) {
            String scanTaskId = taskModel.getId();
            String taskId = taskModel.getBinaryVulnerabilityScanTaskId();
            if (LtsScanStatusType.EXECUTING.equals(taskModel.getBinaryVulnerabilityScan())) {
                if (StringUtils.isNotBlank(taskId) && LtsScanStatusType.EXECUTING.equals(taskModel.getBinaryVulnerabilityScan())) {
                    try {
                        Map<String, String> binaryVulnerabilitySummaryMap = new HashMap<>();
                        Map<String, String> header = new HashMap<>();
                        header.put("X-Auth-Token", vssDelegate.getIamToken());
                        String requestUrl = VSS_SCAN_TASK_URL + "/status?id=" + taskId;
                        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
                        // 查询任务状态
                        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) { // 如果返回数据为空
                            throw new BusinessException("漏洞二进制扫描任务状态查询失败", 400);
                        }
                        JSONObject scanStatus = getScanStatus(response);
                        if (Objects.isNull(scanStatus.get("status"))) {
                            throw new BusinessException("漏洞二进制扫描任务状态查询失败", 400);
                        }
                        String status = scanStatus.get("status").toString();
                        binaryVulnerabilitySummaryMap.put("scanStatus", status);
                        // 更新漏扫子任务表状态
                        cveReleaseScanOperation.updateReleaseScanStatusByParentId(status, scanTaskId);
                        if (ProjectConstants.CveScanState.RIGHT.equals(status)) { // 如果状态为扫描成功，查询开源漏洞数，并返回结果
                            String resultUrl = VSS_SCAN_TASK_URL + "/summary/opensource?id=" + taskId;
                            Response taskResponse = HttpRequestUtil.sendGetOrDelete(resultUrl, header, "GET");
                            JSONObject object = getScanStatus(taskResponse);
                            // 解析开源漏洞数
                            JSONObject software = JSON.parseObject(object.get("software").toString());
                            binaryVulnerabilitySummaryMap.put("component", software.get("component").toString());
                            binaryVulnerabilitySummaryMap.put("vuln", software.get("vuln").toString());
                            cveReleaseScanOperation.updateReleaseScanResultByParentId(software.get("component").toString(), software.get("vuln").toString(), scanTaskId);
                            ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScan", LtsScanStatusType.EXECUTE_SUCCESS);
                        } else if (ProjectConstants.CveScanState.FAIL.equals(status)) {
                            ltsSafeScanOperation.updateTaskStatus(scanTaskId, LtsScanTaskStatusEnum.THREE.getCode());
                            ltsSafeScanOperation.updateTaskIntegerFieldById(scanTaskId, "failCount", taskModel.getFailCount() + 1);
                            ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScan", LtsScanStatusType.EXECUTE_FAILED);
                        }
                        binaryVulnerabilitySummaryMap.put("task_id", taskId);
                        ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilitySummary", JSON.toJSONString(binaryVulnerabilitySummaryMap));
                    } catch (Exception e) {
                        log.error("漏洞二进制扫描结果查询失败", e);
                        ltsSafeScanOperation.updateTaskStatus(scanTaskId, LtsScanTaskStatusEnum.THREE.getCode());
                        ltsSafeScanOperation.updateTaskIntegerFieldById(scanTaskId, "failCount", taskModel.getFailCount() + 1);
                        ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "binaryVulnerabilityScan", LtsScanStatusType.EXECUTE_FAILED);
                    }
                }
            }
            updateTaskScanStatus(scanTaskId);
            updateRoundScanStatus(taskModel.getRoundScanId());
        }
    }

    // 更新轮次任务状态
    public void updateTaskScanStatus(String scanTaskId) {
        LtsReviewScanTaskModel taskModel = ltsSafeScanOperation.queryScanTaskModelById(scanTaskId);
        // 初始状态设为 EXECUTING
        String taskScanStatus = LtsScanStatusType.EXECUTING;
        // 检查各个部分的状态
        List<String> statuses = Arrays.asList(
                taskModel.getBinaryVulnerabilityScan(),
                taskModel.getVirusScan(),
                taskModel.getVerifySignature(),
                taskModel.getSbomStatus()
        );
        // 如果所有部分的状态都是 NOT_EXECUTE 或 EXECUTE_SUCCESS，则整体状态为 EXECUTE_SUCCESS
        boolean allSuccessfulOrNotExecuted = statuses.stream()
                .allMatch(status -> LtsScanStatusType.NOT_EXECUTE.equals(status) || LtsScanStatusType.EXECUTE_SUCCESS.equals(status));
        if (allSuccessfulOrNotExecuted) {
            taskScanStatus = LtsScanStatusType.EXECUTE_SUCCESS;
        }
        if (statuses.contains(LtsScanStatusType.EXECUTE_FAILED)) {
            taskScanStatus = LtsScanStatusType.EXECUTE_FAILED;
        }
        // 更新任务状态
        ltsSafeScanOperation.updateTaskFieldById(scanTaskId, "scanStatus", taskScanStatus);
    }

    // 更新轮次状态
    public void updateRoundScanStatus(String roundScanId) {
        List<LtsReviewScanTaskModel> taskList = ltsSafeScanOperation.queryScanTaskListByRoundScanId(roundScanId);
        if (!CollectionUtils.isEmpty(taskList)) {
            Set<String> statusSet = taskList.stream().map(LtsReviewScanTaskModel::getScanStatus).collect(Collectors.toSet());
            String taskScanStatus = LtsScanStatusType.EXECUTING;
            if (statusSet.size() == 1 && statusSet.contains(LtsScanStatusType.EXECUTE_SUCCESS)) {
                taskScanStatus = LtsScanStatusType.EXECUTE_SUCCESS;
            }
            if (statusSet.contains(LtsScanStatusType.EXECUTE_FAILED)) {
                taskScanStatus = LtsScanStatusType.EXECUTE_FAILED;
            }
            ltsSafeScanOperation.updateRoundScanById(roundScanId, "scanStatus", taskScanStatus);
        }
    }

    /**
     * 解析任务状态
     *
     * @param response 响应体
     * @return JSONObject
     */
    private JSONObject getScanStatus(Response response) {
        // 解析数据，更新状态
        JSONObject result = new JSONObject();
        String statusString = null;
        try {
            statusString = response.body().string();
        } catch (IOException e) {
            response.close();
            log.error(e.getMessage());
        }
        response.close();
        JSONObject statusJsonObject = JSON.parseObject(statusString);
        Object statusResult = statusJsonObject.get("data");
        if (Objects.nonNull(statusResult)) {
            result = JSON.parseObject(statusResult.toString());
        }
        return result;
    }

    //执行扫描任务
    @Override
    public MultiResponse executeScanTask(String userId, String scanTaskId) {
        if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
            return new MultiResponse().code(400).message("execute failed, no permission");
        }
        CompletableFuture.runAsync(() -> {
            ltsRoundScanTask.executeScanTask(scanTaskId);
        });
        return new MultiResponse().code(200).message("success");
    }

}