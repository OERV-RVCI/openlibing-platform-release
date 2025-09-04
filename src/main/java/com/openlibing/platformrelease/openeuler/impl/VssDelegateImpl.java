package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.collect.Lists;
import com.netflix.config.DynamicPropertyFactory;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.common.utils.DateUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.RedisOperateUtils;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.vo.CveScanVo;
import com.openlibing.platformrelease.openeuler.entity.vo.ReleaseVo;
import com.openlibing.platformrelease.openeuler.enums.ProjectConstants;
import com.openlibing.platformrelease.openeuler.operation.CveReleaseScanOperation;
import com.openlibing.platformrelease.openeuler.operation.CveVssScanOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsSafeScanOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import okhttp3.Response;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 *
 * 二进制扫面实现类
 *
 */

@Component
public class VssDelegateImpl {

    private static final Logger logger = LoggerFactory.getLogger(VssDelegateImpl.class);

    @Autowired
    CveVssScanOperation cveVssScanOperation;

    @Autowired
    RedisOperateUtils redisOperateUtils;

    @Autowired
    CveReleaseScanOperation cveReleaseScanOperation;

    @Autowired
    @Qualifier("publishTaskExecutor")
    private ThreadPoolTaskExecutor cveTaskExecutor;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private LtsSafeScanOperation ltsSafeScanOperation;

    /**
     * 漏洞复扫报告
     */
    private static final String URL = "cse://majun-vulnerability-view/majun-vulnerability-view/schedule/webhook/schedule/v1/cve-resan";

    /**
     * 二进制扫描任务基础URL
     */
    @Value("${vss.scan.task.url}")
    private String VSS_SCAN_TASK_URL;

    /**
     * pdf和excel报告基础URL
     */
    @Value("${vss.scan.report.url}")
    private String VSS_SCAN_REPORT_URL;

    @Value("${security.part1}")
    private String part1;

    /**
     * 华为云账号
     */
    @Value("${hwstaff.username}")
    private String hwstaffUsername;

    /**
     * 华为云租户账号
     */
    @Value("${hwstaff.tenant}")
    private String hwstaffTenant;

    /**
     * 华为云账号密码
     */
    @Value("${hwstaff.password}")
    private String hwstaffPassword;

    /**
     * 发布服务漏洞扫描
     *
     * @param releaseVo 发布rpm链接
     * @return MultiResponse
     */
    public MultiResponse creatVssTaskByRelease(ReleaseVo releaseVo) {
        // 判断传入的url是否存在
        if (CollectionUtils.isEmpty(releaseVo.getRpmUrl())) {
            return new MultiResponse().code(500).message("没有下载的文件的链接");
        }
        // 保存任务，并返回数据库id
        CveScanVo cveScanVo = saveVssTaskByRelease(releaseVo.getUserId(), releaseVo.getUserName(), releaseVo.getVersion());
        // 异步执行任务
        CompletableFuture.runAsync(() -> {
            try {
                executeReleaseScanTask(releaseVo, cveScanVo);
            } catch (IOException e) {
                logger.error("发布整体捕获异常：{}", e.getMessage());
                String errorMessage = "发布任务创建整体失败";
                cveVssScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, cveScanVo.getId(), errorMessage);
            }
        });
        return new MultiResponse().code(200).message("发布漏洞扫描任务开始执行").result(JSON.toJSON(cveScanVo.getId()));
    }

    /**
     * 获取发布流水线任务状态
     *
     * @param id 发布表数据库id
     * @return MultiResponse
     */
    public MultiResponse creatVssTaskByReleaseStatus(String id) {
        // 查询是否存在此发布任务
        CveScanVo cveScanVo = cveVssScanOperation.queryCveScanTask(id, true);
        List<Map<String, Object>> scanChild = new ArrayList<>();
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("无此任务，请尝试重新扫描生成报告");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", cveScanVo.getId());
        if (ProjectConstants.CveScanState.FAIL.equals(cveScanVo.getScanState())) {
            result.put("status", ProjectConstants.CveScanState.FAIL);
            return new MultiResponse().code(200).message("success").result(JSON.toJSON(result));
        }
        if (ProjectConstants.CveScanState.WAIT.equals(cveScanVo.getScanState())) {
            Map<String, Object> childResult = new HashMap<>();
            result.put("status", ProjectConstants.CveScanState.WAIT);
            childResult.put("name", cveScanVo.getVersion());
            childResult.put("scanStatus", ProjectConstants.CveScanState.WAIT);
            childResult.put("task_id", "");
            childResult.put("component", ProjectConstants.CommonNumber.NUMBER_ZERO);
            childResult.put("vuln", ProjectConstants.CommonNumber.NUMBER_ZERO);
            scanChild.add(childResult);
            result.put("childScanResult", scanChild);
            return new MultiResponse().code(200).message("success").result(JSON.toJSON(result));
        }
        // 根据父任务，查询其所有子任务
        List<CveScanVo> childList = cveReleaseScanOperation.queryChildTask(cveScanVo.getId());
        if (CollectionUtils.isEmpty(childList)) {
            return new MultiResponse().code(500).message("无扫描任务");
        }
        result.put("scanCount", childList.size());
        // 分别查询子任务的扫描状态
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", getIamToken());
        boolean countScanResult = true;
        for (CveScanVo childScanVo : childList) {
            queryChildScanResult(header, scanChild, childScanVo);
            if (ProjectConstants.CveScanState.WAIT.equals(childScanVo.getScanState())
                    || ProjectConstants.CveScanState.SCAN.equals(childScanVo.getScanState())) {
                countScanResult = false;
            }
        }
        if (countScanResult) { //如果为ture证明全部扫描完成
            cveReleaseScanOperation.updateReleaseParentStatus(ProjectConstants.CveScanState.RIGHT, cveScanVo.getId());
            result.put("status", ProjectConstants.CveScanState.RIGHT);
        } else {
            cveReleaseScanOperation.updateReleaseParentStatus(ProjectConstants.CveScanState.SCAN, cveScanVo.getId());
            result.put("status", ProjectConstants.CveScanState.SCAN);
        }
        result.put("childScanResult", scanChild);
        return new MultiResponse().code(200).message("success").result(JSON.toJSON(result));
    }

    /**
     * 查询任务状态
     *
     * @param id        数据库id
     * @return MultiResponse
     */
    public MultiResponse queryVssScanChildStatus(String id) {
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", getIamToken());
        String requestUrl = VSS_SCAN_TASK_URL + "/status?id=" + id;
        // 查询任务状态
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) { // 如果返回数据为空
            // 更新状态，直接修改为失败
            cveReleaseScanOperation.updateScanStatus(ProjectConstants.CveScanState.FAIL, cveScanVo.getId());
            return new MultiResponse().code(500).message("查询状态失败");
        }
        return updateScanStatus(cveScanVo, id, header, response, ProjectConstants.CommonNumber.ONE);
    }

    /**
     * 获取开源漏洞分析统计数据
     *
     * @param id 数据库id
     * @return MultiResponse
     */
    public MultiResponse queryChildOpensource(String id) {
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        if (StringUtils.isBlank(iamToken)) {
            logger.error("-------获取token失败---------");
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        JSONObject result = getChildOpensourceJosn(id, iamToken); // 获取返回结果
        if (ObjectUtils.isEmpty(result)) {
            return new MultiResponse().code(500).message("未查到开源分析统计信息");
        }
        JSONObject data = JSON.parseObject(result.get("data").toString());
        if (Objects.isNull(data)) {
            return new MultiResponse().code(500).message("未查到开源分析统计信息");
        }
        String startTime = data.get("start_time").toString();
        String endTime = data.get("end_time").toString();
        cveReleaseScanOperation.updateTime(cveScanVo.getId(), startTime, endTime);
        return new MultiResponse().code(200).result(result);
    }

    /**
     * 获取开源漏洞详情
     *
     * @param id 数据库id
     * @return MultiResponse
     */
    public MultiResponse queryChildOpensourceDetail(String id) {
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        if (StringUtils.isBlank(iamToken)) {
            logger.error("-------获取token失败---------");
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        JSONObject result = getChildOpensourceDetailJosn(id, iamToken); // 获取返回结果
        if (ObjectUtils.isEmpty(result)) {
            return new MultiResponse().code(500).message("未查到开源分析统计信息");
        }
        JSONObject data = JSON.parseObject(result.get("data").toString());
        if (Objects.isNull(data)) {
            return new MultiResponse().code(500).message("未查到开源分析统计信息");
        }
        String startTime = data.get("start_time").toString();
        String endTime = data.get("end_time").toString();
        cveReleaseScanOperation.updateTime(cveScanVo.getId(), startTime, endTime);
        return new MultiResponse().code(200).result(result);
    }

    /**
     * 获取开源漏洞分析统计数据的许可协议TOP6(发布子任务)
     *
     * @param id 数据库id
     * @return MultiResponse
     */
    public MultiResponse queryChildLicense(String id) {
        MultiResponse res = queryChildOpensource(id);
        Map<String, Object> result = getLicenseTopSix(res);
        return new MultiResponse().code(200).result(result);
    }

    /**
     * 许可协议TOP6解析(发布子任务)
     *
     * @param res     开源漏洞分析统计数据结果
     * @return Map<String, Object>
     */
    private Map<String, Object> getLicenseTopSix(MultiResponse res) {
        JSONObject detail = JSON.parseObject(res.getResult().toString());
        JSONObject data = JSON.parseObject(detail.get("data").toString());
        JSONObject license = JSON.parseObject(data.get("license").toString());
        List<Map> mapList = JSON.parseArray(license.get("list").toString(), Map.class);
        //按照num降序排列
        Collections.<Map>sort(mapList, new Comparator<Map>() {
            @Override
            public int compare(Map o1, Map o2) {
                // 降序排序
                return (Integer) o2.get("num") - (Integer) o1.get("num");
            }
        });
        if (mapList.size() > 6) {
            mapList = mapList.subList(0, 6);
        }
        int count = 0;
        for (Map map : mapList) {
            count += (Integer) map.get("num");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("mapList", mapList);
        result.put("count", count);
        return result;
    }

    /**
     * 获取密钥和信息泄露统计数据(发布子任务)
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse queryChildInfoLeak(String id) {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        String iamToken = getIamToken(); // 获取IAM验证token
        if (StringUtils.isBlank(iamToken)) {
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        Map<String, Object> data = getChildInfoLeak(id, iamToken);
        return new MultiResponse().code(200).result(data);
    }

    /**
     * 获取安全配置统计数据(发布子任务)
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    public MultiResponse queryChildSecConfig(String id) {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        JSONObject result = getChildSecConfig(id, iamToken);
        return new MultiResponse().code(200).result(result);
    }

    /**
     * 安全配置选项饼状图需要的数据
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse queryChildSecConfigChart(String id) {
        MultiResponse res = queryChildSecConfig(id);
        if (res.getCode() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return new MultiResponse().code(500).message("查询安全配置统计数据失败");
        }
        Map<String, Integer> map = getChildSecConfigChart(res);
        return new MultiResponse().code(200).result(map);
    }

    /**
     * 安全编译选项统计数据(发布子任务)
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse queryChildSecCompile(String id) {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        if (StringUtils.isBlank(iamToken)) {
            logger.error("-------获取token失败---------");
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        Map<String, Object> histogram = getChildSecCompile(id, iamToken);
        return new MultiResponse().code(200).result(histogram);
    }

    /**
     * 创建报告PDF
     *
     * @param id cve数据的id
     * @return MultiResponse
     */
    public MultiResponse createChildReport(String id) throws IOException {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        return createChildReportTask(id, cveScanVo);
    }

    /**
     * 查看报告PDF状态(发布子任务)
     *
     * @param id cve数据库id
     * @return MultiResponse
     */
    public MultiResponse queryChildReportStatus(String id) throws IOException {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        String reportId = cveScanVo.getReportId();
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", getIamToken());
        String requestUrl = VSS_SCAN_REPORT_URL + "/pdf/status?id=" + reportId;
        //查询pdf状态
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            //返回数据为空，更新状态，直接修改为失败
            cveReleaseScanOperation.updatePdfStatus(ProjectConstants.VssReportState.FAIL, cveScanVo.getId());
            return new MultiResponse().code(500).message("查询状态失败");
        }
        //解析数据更新状态
        String satusString = response.body().string();
        response.close();
        JSONObject statusJsonObject = JSON.parseObject(satusString);
        JSONObject result = new JSONObject();
        Object statusResult = statusJsonObject.get("data");
        if (Objects.nonNull(statusResult)) {
            result = JSON.parseObject(statusResult.toString());
        }
        if (Objects.isNull(result.get("status"))) {
            //数据更新状态为空，直接修改为失败
            cveReleaseScanOperation.updatePdfStatus(ProjectConstants.VssReportState.FAIL, cveScanVo.getId());
            return new MultiResponse().code(500).message("查询状态失败");
        }
        //查询成功，更新状态
        String status = result.get("status").toString();
        if (!status.equals(ProjectConstants.VssReportState.WAIT) && !status.equals(cveScanVo.getReportState())) {
            cveReleaseScanOperation.updatePdfStatus(status, cveScanVo.getId());
        }
        return new MultiResponse().code(200).message("success").result(status);
    }

    /**
     * 判断是报告超时（发布子任务）
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse downloadChildReportTimeOut(String id) {
        // 根据id查询是否有该任务:
        CveScanVo reportVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (reportVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        return isReportTimeOut(reportVo);
    }

    /**
     * 下载报告PDF
     *
     * @param id cve数据库的id
     * @return ResponseEntity<ByteArrayResource>
     */
    public ResponseEntity<ByteArrayResource> downloadChildReport(String id) {
        logger.info("开始下载子任务PDF文件-----{}", DateUtil.dateToString(new Date()));
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        return downPdfReport(cveScanVo);
    }

    /**
     * 下载PDF报告
     *
     * @param cveScanVo   子任务信息
     * @return ResponseEntity<ByteArrayResource>
     */
    private ResponseEntity<ByteArrayResource> downPdfReport(CveScanVo cveScanVo) {
        // 获取IAM验证token
        String iamToken = getIamToken();
        Map<String, String> header = new HashMap<>();
        String reportId = cveScanVo.getReportId();
        String requestUrl = VSS_SCAN_REPORT_URL + "/pdf?id=" + reportId;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        logger.info("调用接口状态-----{}", response.code());

        // 设置响应头信息
        HttpHeaders headers = new HttpHeaders();
        // 获取输入流
        // 创建字节数组输出流
        try (InputStream inputStream = response.body().byteStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            // 定义缓冲区大小
            byte[] buffer = new byte[4096];
            int bytesRead;
            // 从输入流读取数据到缓冲区，并写入到输出流
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            // 将输出流中的字节数组转换为byte[]
            byte[] byteArray = outputStream.toByteArray();
            // 创建一个ByteArrayResource对象并将二进制数据放入其中
            ByteArrayResource resource = new ByteArrayResource(byteArray);
            headers.setContentType(MediaType.parseMediaType("application/pdf"));
            headers.set(HttpHeaders.CONTENT_ENCODING, StandardCharsets.UTF_8.name());
            headers.setContentDispositionFormData("attachment", "vssScanReport" + getTime() + ".pdf");
            logger.info("开始返回相应体-----");
            // 创建一个ResponseEntity对象
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(byteArray.length)
                    .body(resource);
        } catch (IOException e) {
            logger.error("写入文件错误{}", e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    /**
     * 时间格式转换
     *
     * @return String
     */
    private String getTime() {
        Date now = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        return dateFormat.format(now);
    }

    /**
     * 判断是否超时
     *
     * @param reportVo  扫描任务
     * @return MultiResponse
     */
    private MultiResponse isReportTimeOut(CveScanVo reportVo) {
        if (ObjectUtils.isEmpty(reportVo.getReportCreateTime())) {
            return new MultiResponse().code(500).message("无此任务报告，请尝试重新扫描生成报告");
        }
        // 判断该时间是否超过12小时
        Date date = DateUtil.stringToDate(reportVo.getReportCreateTime());
        boolean betweenToDate = DateUtil.betweenToDate(date, new Date());
        if (betweenToDate) {
            return new MultiResponse().code(500).message("报告已超时，请尝试重新生成报告");
        }
        return new MultiResponse().code(200).message("success");
    }

    /**
     * 创建pdf（发布子任务）
     *
     * @param id           任务id
     * @param cveScanVo    子任务信息
     * @return MultiResponse
     * @throws IOException
     */
    private MultiResponse createChildReportTask(String id, CveScanVo cveScanVo) throws IOException {
        // 判断是否超期
        if (ObjectUtils.isNotEmpty(cveScanVo.getReportCreateTime())) {
            // 判断是否超期
            // 判断该时间是否超过12小时
            Date date = DateUtil.stringToDate(cveScanVo.getReportCreateTime());
            boolean betweenToDate = DateUtil.betweenToDate(date, new Date());
            if (!betweenToDate) {
                return new MultiResponse().code(500).message("已生成报告，可直接下载");
            }
        }
        //判断是否report是已完成的状态，已完成且未超期，返回已生成可以直接下载
        if (ObjectUtils.isNotEmpty(cveScanVo.getReportState()) && !cveScanVo.getReportState().equalsIgnoreCase("R")) {
            return new MultiResponse().code(500).message("报告生成失败，请重新扫描");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        if (StringUtils.isBlank(iamToken)) {
            logger.error("-------获取token失败---------");
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        Map<String, String> header = new HashMap<>();
        String requestUrl = VSS_SCAN_REPORT_URL + "/pdf/create?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendPost(requestUrl, id, header);
        JSONObject result = parsePdfValue(response);//获取返回值
        if (result == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return new MultiResponse().code(500).message("创建PDF任务失败");
        }
        response.close();
        cveScanVo.setReportId(result.get("id").toString());
        cveScanVo.setReportState("W");//设置报告状态
        cveScanVo.setReportCreateTime(DateUtil.dateToString(new Date())); // 报告生成时间
        cveReleaseScanOperation.updatePdf(cveScanVo, cveScanVo.getId(), true);
        return new MultiResponse().code(200).message("创建pdf报告成功");
    }

    /**
     * 解析PDF任务创建的返回值
     *
     * @param response 请求体
     * @return JSONObject
     * @throws IOException
     */
    private JSONObject parsePdfValue(Response response) throws IOException {
        String taskString = response.body().string();
        JSONObject jsonObject = JSON.parseObject(taskString);
        Object taskResultString = jsonObject.get("data");
        JSONObject result = new JSONObject();
        if (Objects.nonNull(taskResultString)) {
            result = JSON.parseObject(taskResultString.toString());
        }
        if (Objects.isNull(result.get("id"))) {
            result = null;
        }
        return result;
    }

    /**
     * 创建excel报告
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse createChildExcel(String id) {
        // 查询是否存在此发布任务
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) { // 无此任务
            return new MultiResponse().code(500).message("无此任务！！！！");
        }
        if (reportIsTimeout(cveScanVo, false)) {
            return new MultiResponse().code(200).message("报告已生成，可直接下载");
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        //判断是否report是已完成的状态，已完成且未超期，返回已生成可以直接下载
        if (ObjectUtils.isNotEmpty(cveScanVo.getExcelState()) && !cveScanVo.getExcelState().equalsIgnoreCase("R")) {
            return new MultiResponse().code(500).message("excel报告生成失败，请重新扫描");
        }
        if (StringUtils.isBlank(iamToken)) {
            return new MultiResponse().code(500).message("IAM认证获取失败");
        }
        String requestUrl = VSS_SCAN_REPORT_URL + "/excel/create?id=" + id + "&" + "locale=Zh";
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendPost(requestUrl, id, header);
        JSONObject result; // 获取返回值
        try {
            result = parsePdfValue(response);
            response.close();
        } catch (IOException e) {
            logger.error("解析excl创建返回结果失败");
            return new MultiResponse().code(500).message("创建Excel任务失败");
        }
        if (result == null) {
            return new MultiResponse().code(500).message("创建Excel任务失败，无报告id返回");
        }
        cveScanVo.setExcelId(result.get("id").toString());
        cveScanVo.setExcelState(ProjectConstants.CveScanState.WAIT); // 设置报告状态
        cveScanVo.setExcelCreateTime(DateUtil.dateToString(new Date())); // 报告生成时间
        cveReleaseScanOperation.updatePdf(cveScanVo, cveScanVo.getId(), false);
        return new MultiResponse().code(200).message("excel报告生成中。。。");
    }

    /**
     * 判断是否超时，没有超过三天就直接下载
     *
     * @param cveScanVo 任务对象
     * @param isPdf     ture表示pdf报告， false表示
     * @return boolean
     */
    private boolean reportIsTimeout(CveScanVo cveScanVo, boolean isPdf) {
        if (ObjectUtils.isNotEmpty(cveScanVo.getReportCreateTime()) && isPdf) {
            // 判断是否超期
            // 判断该时间是否超过12小时
            Date date = DateUtil.stringToDate(cveScanVo.getReportCreateTime());
            return !DateUtil.betweenToDate(date, new Date());
        }
        if (ObjectUtils.isNotEmpty(cveScanVo.getExcelCreateTime()) && !isPdf) { // 判断excl是否超期
            Date date = DateUtil.stringToDate(cveScanVo.getExcelCreateTime());
            return !DateUtil.betweenToDate(date, new Date());
        }
        return false;
    }

    /**
     * 查询excel生成状态
     *
     * @param id    任务id
     * @return MultiResponse
     */
    public MultiResponse queryChildExclStatus(String id) throws IOException {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        Map<String, String> header = new HashMap<>();
        String excelId = cveScanVo.getExcelId();
        header.put("X-Auth-Token", getIamToken());
        String requestUrl = VSS_SCAN_REPORT_URL + "/excel/status?id=" + excelId;
        // 查询excel状态
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            cveReleaseScanOperation.updateExcelStatus(ProjectConstants.VssReportState.FAIL, cveScanVo.getId());
            return new MultiResponse().code(500).message("查询状态失败");
        }
        JSONObject result = new JSONObject();
        // 解析数据更新状态
        String statusString = response.body().string();
        response.close();
        JSONObject statusJsonObject = JSON.parseObject(statusString);
        Object statusResult = statusJsonObject.get("data");
        if (Objects.nonNull(statusResult)) {
            result = JSON.parseObject(statusResult.toString());
        }
        if (Objects.isNull(result.get("status"))) {
            // 数据更新状态为空，直接修改为失败
            cveReleaseScanOperation.updateExcelStatus(ProjectConstants.VssReportState.FAIL, cveScanVo.getId());
            return new MultiResponse().code(500).message("查询状态失败");
        }
        // 查询成功，更新状态
        String status = result.get("status").toString();
        if (!status.equals(ProjectConstants.VssReportState.WAIT) && !status.equals(cveScanVo.getReportState())) {
            cveReleaseScanOperation.updateExcelStatus(status, cveScanVo.getId());
        }
        return new MultiResponse().code(200).message("success").result(status);
    }

    /**
     * 下载excel文档报告
     *
     * @param id   任务id
     * @return byte[]
     */
    public byte[] downloadChildExcel(String id) {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new byte[0];
        }
        // 获取IAM验证token
        String iamToken = getIamToken();
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", iamToken);
        String requestUrl = VSS_SCAN_REPORT_URL + "/excel?id=" + cveScanVo.getExcelId();
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        return getBytes(response);
    }

    /**
     * 解析excel文档，转换成二进制数组
     *
     * @param response 响应体
     * @return byte[]
     */
    private byte[] getBytes(Response response) {
        // 获取输入流
        try (InputStream inputStream = response.body() != null ? response.body().byteStream() : null;
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            if (inputStream == null) {
                return new byte[0];
            }
            // 定义缓冲区
            byte[] buffer = new byte[4096];
            int bytesRead;
            // 从输入流读取数据到缓冲区，并写入到输出流
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            // 将输出流中的字节数组转换为byte[]
            return outputStream.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    /**
     * 判断excel报告是否超时
     *
     * @param id 任务id
     * @return MultiResponse
     */
    public MultiResponse downloadChildExcelReportTimeOut(String id) {
        // 根据id查询是否有该任务:
        CveScanVo reportVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (reportVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        return isExcelReportTimeOut(reportVo);
    }

    /**
     * 判断excel报告是否超时
     *
     * @param reportVo 扫描任务
     * @return MultiResponse
     */
    private MultiResponse isExcelReportTimeOut(CveScanVo reportVo) {
        if (ObjectUtils.isEmpty(reportVo.getExcelCreateTime())) {
            return new MultiResponse().code(500).message("无此任务报告，请尝试重新扫描生成报告");
        }
        // 判断该时间是否超过12小时
        Date date = DateUtil.stringToDate(reportVo.getExcelCreateTime());
        boolean betweenToDate = DateUtil.betweenToDate(date, new Date());
        if (betweenToDate) {
            return new MultiResponse().code(500).message("报告已超时，请尝试重新生成报告");
        }
        return new MultiResponse().code(200).message("success");
    }

    /**
     * 获取安全编译结果（子任务）
     *
     * @param id              任务id
     * @param iamToken        认证
     * @return Map<String, Object>
     */

    private Map<String, Object> getChildSecCompile(String id, String iamToken) {
        Map<String, String> header = new HashMap<>();
        String requestUrl = VSS_SCAN_TASK_URL + "/summary/seccompile?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return null;
        }
        Map<String, Object> histogram = new HashMap<>();
        try {
            analysisSecCompile(response, histogram);
            return histogram;
        } catch (IOException e) {
            logger.error("解析返回数据失败:{}", e.getMessage());
        }
        response.close();
        return histogram;
    }

    /**
     * 解析安全编译结果
     *
     * @param response       返回的信息
     * @param histogram      解析结果
     * @throws IOException
     */
    private void analysisSecCompile(Response response, Map<String, Object> histogram) throws IOException {
        JSONObject res = JSON.parseObject(response.body().string());
        JSONObject data = JSON.parseObject(res.get("data").toString());
        List<Map> items = JSONArray.parseArray(data.get("items").toString(), Map.class);
        int totalCount = 0;
        List<Map> list = new ArrayList<>();
        for (Map item : items) {
            Map tmp = new HashMap<>();
            JSONObject result = JSON.parseObject(item.get("result").toString());
            String jsonString = result.getString("count");
            tmp.put("count", jsonString);
            totalCount += Integer.parseInt(jsonString);
            tmp.put("name", item.get("name"));
            tmp.put("desc", item.get("desc"));
            tmp.put("coverage", result.get("coverage"));
            list.add(tmp);
        }
        histogram.put("list", list);
        histogram.put("totalCount", totalCount);
        response.close();
    }

    /**
     * 解析安全配置选项（饼状图）
     *
     * @param res    解析对象
     * @return Map<String, Integer>
     */
    private Map<String, Integer> getChildSecConfigChart(MultiResponse res) {
        JSONObject result = JSON.parseObject(res.getResult().toString());
        JSONObject data = JSON.parseObject(result.get("data").toString());
        List<Map> mapList = JSONArray.parseArray(data.get("items").toString(), Map.class);
        int unUseCount = 0;
        int passCount = 0;
        int failCount = 0;
        for (Map map : mapList) {
            if (map.get("result").toString().equalsIgnoreCase("NA")) {
                unUseCount++;
            }
            if (map.get("result").toString().equalsIgnoreCase("pass")) {
                passCount++;
            }
            if (map.get("result").toString().equalsIgnoreCase("failed")) {
                failCount++;
            }
        }
        Map<String, Integer> map = new HashMap<>();
        map.put("Pass", passCount);
        map.put("Failed", failCount);
        map.put("NA", unUseCount);
        return map;
    }

    /**
     * 解析安全配置统计数据
     *
     * @param id         任务id
     * @param iamToken   认证
     * @return JSONObject
     */
    private JSONObject getChildSecConfig(String id, String iamToken) {
        Map<String, String> header = new HashMap<>();
        JSONObject data = null;
        String requestUrl = VSS_SCAN_TASK_URL + "/summary/secconfig?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return null;
        }
        try {
            String str = response.body().string();
            data = JSON.parseObject(str);
        } catch (IOException e) {
            logger.error("解析返回数据失败:{}", e.getMessage());
        }
        response.close();
        return data;
    }

    /**
     * 解析密钥和信息泄露统计数据
     *
     * @param id          任务id
     * @param iamToken    认证
     * @return Map<String, Object>
     */
    private Map<String, Object> getChildInfoLeak(String id, String iamToken) {
        Map<String, String> header = new HashMap<>();
        Map<String, Object> data = new HashMap<>();
        String requestUrl = VSS_SCAN_TASK_URL + "/summary/infoleak?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return data;
        }
        try {
            JSONObject result = JSON.parseObject(response.body().string());
            JSONObject detail = JSON.parseObject(result.get("data").toString());
            List<Map> items = JSONArray.parseArray(detail.get("items").toString(), Map.class);
            int totalCount = 0;
            for (Map item : items) {
                totalCount += Integer.parseInt(item.get("result").toString());
            }
            data.put("detail", detail);
            data.put("totalCount", totalCount);
        } catch (IOException e) {
            logger.error("解析返回数据失败:{}", e.getMessage());
        }
        response.close();
        return data;
    }

    /**
     * 获取
     *
     * @param id          任务id
     * @param iamToken    认证
     * @return JSONObject
     */
    private JSONObject getChildOpensourceJosn(String id, String iamToken) {
        Map<String, String> header = new HashMap<>();
        String requestUrl = VSS_SCAN_TASK_URL + "/summary/opensource?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return null;
        }
        JSONObject result = null;
        try {
            String str = response.body().string();
            result = JSON.parseObject(str);
        } catch (IOException e) {
            logger.error("解析返回数据失败:{}", e.getMessage());
            response.close();
        }
        response.close();
        return result;
    }


    /**
     * 获取
     *
     * @param id          任务id
     * @param iamToken    认证
     * @return JSONObject
     */
    private JSONObject getChildOpensourceDetailJosn(String id, String iamToken) {
        Map<String, String> header = new HashMap<>();
        String requestUrl = VSS_SCAN_TASK_URL + "/report/opensource?id=" + id;
        header.put("X-Auth-Token", iamToken);
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        if (response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return null;
        }
        JSONObject result = null;
        try {
            String str = response.body().string();
            result = JSON.parseObject(str);
            changeTime(result);
            cveLevel(result);
        } catch (IOException e) {
            logger.error("解析返回数据失败:{}", e.getMessage());
            response.close();
        }
        response.close();
        return result;
    }

    /**
     * 修改时间戳为北京时间
     * @param result
     */
    private static void changeTime(JSONObject result) {
        JSONObject data = result.getJSONObject("data");
        JSONArray components = data.getJSONArray("components");
        // 遍历每个组件
        for (int i = 0; i < components.size(); i++) {
            JSONObject component = components.getJSONObject(i);
            JSONArray extendedObjects = component.getJSONArray("extended_objects");
            // 遍历每个 extended_objects
            for (int j = 0; j < extendedObjects.size(); j++) {
                JSONObject extObject = extendedObjects.getJSONObject(j);
                long timestamp = extObject.getLong("timestamp");
                ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.of("Asia/Shanghai"));
                // 格式化时间为所需格式
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss OOOO");
                String formattedTimestamp = zonedDateTime.format(formatter);
                extObject.put("timestamp", formattedTimestamp);
            }
        }
    }


    /**
     * 判断漏洞等级并按照漏洞个数降序排序
     * @param result
     */
    private static void cveLevel(JSONObject result) {
        JSONObject data = result.getJSONObject("data");
        JSONArray components = data.getJSONArray("components");
        // 遍历每个组件
        for (int i = 0; i < components.size(); i++) {
            JSONObject component = components.getJSONObject(i);
            JSONArray vulns = component.getJSONArray("vulns");
            for (int j = 0; j < vulns.size(); j++) {
                JSONObject vuln = vulns.getJSONObject(j);
                JSONObject vulnDetail = vuln.getJSONObject("vuln");
                if (vulnDetail.containsKey("cvss_score")) {
                    double cvssCore = vulnDetail.getDouble("cvss_score");
                    String level = getVulnerabilityLevel(cvssCore);
                    vulnDetail.put("cve_level", level);
                }
            }
        }
        // 按照 vuln_num 降序排列 components
        components.sort((c1, c2) -> {
            int vulnNum1 = ((JSONObject) c1).getInteger("vuln_num");
            int vulnNum2 = ((JSONObject) c2).getInteger("vuln_num");
            return Integer.compare(vulnNum2, vulnNum1); // 降序排列
        });
    }


    /**
     * 判断等级
     * @param cvssCore cvss评分
     * @return String
     */
    private static String getVulnerabilityLevel(double cvssCore) {
        if (cvssCore >= 0.1 && cvssCore <= 3.9) {
            return "低危";
        } else if (cvssCore >= 4.0 && cvssCore <= 6.9) {
            return "中危";
        }  else if (cvssCore >= 7.0 && cvssCore <= 8.9) {
            return "高危";
        } else if (cvssCore >= 9.0) {
            return "超危";
        } else {
            return " ";
        }
    }

    /**
     * 更新任务状态
     *
     * @param cveScanVo 查询任务body
     * @param taskId    任务id
     * @param header    请求头
     * @param response  相应对象
     * @param isRelease 是否是发布
     * @return MultiResponse
     * @throws IOException
     */
    private MultiResponse updateScanStatus(CveScanVo cveScanVo, String taskId, Map<String, String> header, Response response, String isRelease) {
        JSONObject result = getScanStatus(response);
        if (Objects.isNull(result.get("status"))) {
            // 更新状态，直接修改为失败
            cveVssScanOperation.updateScanStatus(ProjectConstants.CveScanState.FAIL, cveScanVo.getId(), isRelease);
            return new MultiResponse().code(500).message("查询状态失败");
        }
        // 查询成功，更新状态
        String status = result.get("status").toString();
        if (status.equals(ProjectConstants.CveScanState.WAIT) || status.equals(cveScanVo.getScanState())) { // 为等待或者状态不变直接返回
            return new MultiResponse().code(200).message("success").result(cveScanVo);
        }
        cveVssScanOperation.updateScanStatus(status, cveScanVo.getId(), isRelease);
        // 获取扫描时间
        String timeUrl = VSS_SCAN_TASK_URL + "/summary/opensource?id=" + taskId;
        header.put("X-Auth-Token", getIamToken());
        Response timeResponse = HttpRequestUtil.sendGetOrDelete(timeUrl, header, "GET");
        if (timeResponse == null || timeResponse.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) {
            return new MultiResponse().code(500).message("获取任务执行时间失败1");
        }
        cveScanVo.setScanState(status);
        String timeString = "";
        try {
            timeString = timeResponse.body().string();
        } catch (IOException e) {
            logger.error(e.getMessage());
            return new MultiResponse().code(500).message("获取任务执行时间失败2");
        }
        timeResponse.close();
        JSONObject data = JSON.parseObject(timeString);
        Object timeResult = data.get("data");
        if (Objects.isNull(timeResult)) {
            return new MultiResponse().code(500).message("无任务执行时间");
        }
        JSONObject time = JSON.parseObject(timeResult.toString());
        String startTime = time.get("start_time").toString();
        String endTime = time.get("end_time").toString();
        if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
            return new MultiResponse().code(500).message("time is null");
        }
        cveScanVo.setStartTime(startTime);
        cveScanVo.setEndTime(endTime);
        // 更新时间
        cveVssScanOperation.updataTime(cveScanVo.getId(), startTime, endTime, isRelease);
        return new MultiResponse().code(200).message("success").result(cveScanVo);
    }

    /**
     * 保存发布流水线任务
     *
     * @param userId   用户名
     * @param userName 用户id
     * @param version  update版本
     * @return CveScanVo
     */
    private CveScanVo saveVssTaskByRelease(String userId, String userName, String version) {
        // 存入库表，任务创建完成
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setCreateTime(DateUtil.dateToString(new Date())); // 创建时间
        cveScanVo.setTaskDescription("发布流水任务"); // 任务描述
        cveScanVo.setUserName(userName); // 创建人
        cveScanVo.setUserId(userId); // 创建人id
        cveScanVo.setVersion(version);
        cveScanVo.setScanState(ProjectConstants.CveScanState.WAIT); // 任务创建是，默认为等待中，还未开始扫描
        cveScanVo.setIsScan(ProjectConstants.CommonNumber.NUMBER_ZERO);
        return cveVssScanOperation.saveTaskScan(cveScanVo, true);
    }

    /**
     * 执行发布任务
     *
     * @param releaseVo 发布body
     * @param cveScanVo 任务对象
     * @throws IOException
     */
    private void executeReleaseScanTask(ReleaseVo releaseVo, CveScanVo cveScanVo) throws IOException {
        // 下载文件并打包
        List<String> rpmUrl = releaseVo.getRpmUrl();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        // 生成文件编号
        String taskDirectory = dateFormat.format(new Date());
        String uuid = UUID.randomUUID().toString();
        List<String> badUrl = downloadRpm(rpmUrl, taskDirectory + "/" + uuid);
        if (!CollectionUtils.isEmpty(badUrl)) {
            logger.error("下载失败的url:{}", badUrl); // 存在下载失败的rpm包
        }
        if (!CollectionUtils.isEmpty(badUrl)) {
            List<String> downloadRpm = downloadRpm(badUrl, taskDirectory + "/" + uuid); // 重试一次下载
            logger.info("下载重试再次失败链接：{}", downloadRpm);
        }
        // 打包文件
        String folderPath = "/vss/scan/" + taskDirectory + "/" + uuid; // 文件夹路径
        String zipFilePath = "/vss/scan/" + taskDirectory; // 压缩包保存路径
        // 压缩文件
        zipFolder(folderPath, zipFilePath, releaseVo.getVersion());
        // 将压缩包进行上传
        File zipFile = new File(zipFilePath);
        // 创建扫描任务
        String iamToken = getIamToken();
        if (StringUtils.isBlank(iamToken)) {
            logger.error("-------获取token失败---------");
            String errorMessage = "上传任务失败，IAM认证获取失败";
            cveVssScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, cveScanVo.getId(), errorMessage);
        }
        int fileCount = getTaskCount(zipFile); // 获取任务个数
        // 刷新任务个数
        cveVssScanOperation.updateReleaseTaskCount(fileCount, cveScanVo.getId());
        if (fileCount == 0) return; // 为0直接返回
        // 上传并扫描多个任务
        for (File file : zipFile.listFiles()) { // 前面已校验空
            if (!file.isFile()) { // 如果为文件夹直接跳过
                continue;
            }
            try {
                uploadAndCreateScanningTasks(cveScanVo, file, iamToken, zipFilePath);
            } catch (IOException e) {
                logger.error(file.getName() + "子任务任务扫描创建失败");
            }
        }
        // 更改父任务的状态，变为扫描中
        cveVssScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.SCAN, cveScanVo.getId(), "任务创建成功");
        // 删除文件及文件夹
        deleteFolder(new File(zipFilePath));
    }

    /**
     * 删除文件及文件夹
     *
     * @param folder 文件或文件夹位置
     * @return boolean
     */
    public boolean deleteFolder(File folder) {
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteFolder(file);
                }
            }
        }
        return folder.delete();
    }

    /**
     * 上传扫描文件并启动扫描任务
     *
     * @param cveScanVo   任务id
     * @param zipFile     要上传的文件
     * @param iamToken    IAM认证
     * @param zipFilePath 文件位置
     * @throws IOException
     */
    private void uploadAndCreateScanningTasks(CveScanVo cveScanVo, File zipFile, String iamToken, String zipFilePath) throws IOException {
        // 创建子任务扫描状态
        CveScanVo cveScanVoChild = new CveScanVo();
        cveScanVoChild.setReleaseParentId(cveScanVo.getId());
        cveScanVoChild.setCreateTime(DateUtil.dateToString(new Date()));
        cveScanVoChild.setTaskDescription(Thread.currentThread().getId() + "发布流水线任务");
        cveScanVoChild.setUserId(cveScanVo.getUserId());
        cveScanVoChild.setUserName(cveScanVo.getUserName());
        cveScanVoChild.setScanState(ProjectConstants.CveScanState.WAIT);
        // 保存子任务
        CveScanVo saveChildTask = cveReleaseScanOperation.saveChildTask(cveScanVoChild);
        // 创建扫描任务
        Response response = getCreateTaskResponse(zipFile, iamToken);
        JSONObject result = new JSONObject(); // 获取任务创建返回值
        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) { // 如果返回数据为空
            logger.error("发布漏扫任务创建失败");
            String errorMessage = "发布漏扫任务创建失败";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        try {
            result = parseReturnValue(response);
        } catch (IOException e) {
            logger.error("发布流水线任务创建解析失败");
            String errorMessage = "发布流水线任务创建解析失败";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        if (result == null) {
            String errorMessage = "创建任务失败";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        String filePath = result.get("file_path").toString(); // 文件保存路径
        String fileName = result.get("file_name").toString();
        String uploadId = result.get("upload_id").toString(); // 分片上传任务id
        if (shardUploadToVss(zipFilePath, zipFile, result)) {
            String errorMessage = "发布上传文件失败";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        // 停止文件上传
        Response stopResponse = stopUploadTask(filePath, fileName, uploadId);
        if (stopResponse.code() != 200) {
            String errorMessage = "发布流水线文件上传停止异常";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        Response startResponse = startScanningTask(filePath, fileName);
        if (startResponse.code() != ProjectConstants.CommonNumber.SUCCESS_CODE || Objects.isNull(startResponse.body())) {
            String errorMessage = "发布流水线扫描执行失败";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        String taskId = getScanTaskId(startResponse);
        startResponse.close();
        if (StringUtils.isBlank(taskId)) {
            String errorMessage = "扫描执行成功，解析任务id失败，";
            cveReleaseScanOperation.updateReleaseCreateStatus(ProjectConstants.CveScanState.FAIL, saveChildTask.getId(), errorMessage);
            return;
        }
        // 将任务id存入表中
        cveReleaseScanOperation.updateReleaseScanTask(saveChildTask.getId(), result, taskId, zipFile.length());
    }

    /**
     * 分片上传任务
     *
     * @param zipFilePath 压缩包路劲
     * @param zipFile     压缩文件
     * @param result      创建任务的结果
     * @return boolean           是否上传失败
     * @throws IOException
     */
    public boolean shardUploadToVss(String zipFilePath, File zipFile, JSONObject result) throws IOException {
        // 分片上传任务
        try (FileInputStream fileInputStream = new FileInputStream(zipFile)) {
            // 分片并返回结果
            String zipDownPath = zipFilePath + "/" + UUID.randomUUID().toString() + "task.zip"; // 压缩包保存路径
            byte[] buffer = new byte[20 * 1024 * 1024]; // 拆分文件为50MB
            int len;
            int chunkIndex = 1;
            while ((len = fileInputStream.read(buffer)) != -1) {
                long startTime = System.currentTimeMillis();
                // 写入新的文件中
                File chunkFile = new File(zipDownPath);
                try (FileOutputStream fos = new FileOutputStream(chunkFile)) {
                    fos.write(buffer, 0, len);
                    fos.flush();
                    fos.close();
                    // 封装请求参数
                    Map<String, String> fromDateMap = new HashMap<>();
                    fromDateMap.put("upload_id", result.get("upload_id").toString());
                    fromDateMap.put("file_path", result.get("file_path").toString());
                    fromDateMap.put("file_name", result.get("file_name").toString());
                    fromDateMap.put("part_size", String.valueOf(chunkFile.length()));
                    fromDateMap.put("part_number", String.valueOf(chunkIndex++));
                    fromDateMap.put("type", "devsecurity");
                    Response responseDown = HttpRequestUtil.postVssResponse(VSS_SCAN_TASK_URL + "/multipart", fromDateMap, getIamToken(), chunkFile);
                    if (responseDown == null) {
                        logger.error("-----------发布文件压缩包：{}上传失败：------------", zipFile.getName());
                        chunkFile.delete();
                        responseDown.close();
                        return true;
                    }
                    if (responseDown.code() != 200 && responseDown.body() != null) {
                        logger.error("-----------发布文件压缩包：{}上传失败：{}------------", zipFile.getName(), responseDown.body().string());
                        chunkFile.delete();
                        responseDown.close();
                        return true;
                    }
                    responseDown.close();
                    // 上传成功后删除文件
                    chunkFile.delete();
                    long endTime = System.currentTimeMillis();
                    logger.info("{}发布分片上传-{}-段耗时{}s", zipFile.getName(), chunkIndex - 1, (endTime - startTime) / 1000);
                }
            }
        }  catch (IOException e) {
            //处理异常
            logger.error(zipFile.getName() + "文件上传失败：{}", e.getMessage());
            return true;
        }
        return false;
    }

    /**
     * 结束分片上传任务
     *
     * @param filePath 分片上传路径
     * @param fileName 文件名称
     * @param uploadId 分片上传id
     * @return Response
     */
    public Response stopUploadTask(String filePath, String fileName, String uploadId) {
        // 结束任务上传
        Map<String, String> stopBody = new HashMap<>();
        stopBody.put("upload_id", uploadId);
        stopBody.put("file_path", filePath);
        stopBody.put("file_name", fileName);
        stopBody.put("paid_type", "package");
        stopBody.put("type", "devsecurity");
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", getIamToken());
        return HttpRequestUtil.sendPost(VSS_SCAN_TASK_URL + "/multipart/notify", JSON.toJSON(stopBody).toString(), header);
    }

    /**
     * 开始扫描任务
     *
     * @param filePath 分片路径
     * @param fileName 文件名称
     * @return Response
     */
    public Response startScanningTask(String filePath, String fileName) {
        // 开始扫描任务
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("file_name", fileName);
        requestBody.put("file_path", filePath);
        requestBody.put("service_type", "devsecurity");
        Map<String, String> startHeader = new HashMap<>();
        startHeader.put("X-Auth-Token", getIamToken());
        return HttpRequestUtil.sendPost(VSS_SCAN_TASK_URL + "/start", JSON.toJSON(requestBody).toString(), startHeader);
    }

    /**
     * 解析任务扫描的id
     *
     * @param response 响应体
     * @return String
     * @throws IOException
     */
    public String getScanTaskId(Response response) throws IOException {
        String string = response.body().string();
        JSONObject taskIdObject = JSON.parseObject(string);
        Object taskIdResult = taskIdObject.get("data");
        JSONObject result = null;
        if (taskIdResult instanceof JSONObject) {
            result = (JSONObject) taskIdResult;
        }
        if (result != null && result.containsKey("id")) {
            return result.getString("id");
        }
        return null;
    }

    /**
     * 创建发布流水线任务
     *
     * @param zipFile  文件
     * @param iamToken IAM认证
     * @return Response
     */
    public Response getCreateTaskResponse(File zipFile, String iamToken) {
        Map<String, String> header = new HashMap<>();
        header.put("X-Auth-Token", iamToken);
        // 创建文件上传任务
        Map<String, String> body = new HashMap<>();
        body.put("file_name", zipFile.getName()); // 文件名称的确认
        body.put("type", "devsecurity");
        return HttpRequestUtil.sendPost(VSS_SCAN_TASK_URL + "/multipart/create", JSON.toJSON(body).toString(), header);
    }

    /**
     * 解析任务创建的返回值
     *
     * @param response 待解析数据
     * @return JSONObject
     * @throws IOException
     */
    private JSONObject parseReturnValue(Response response) throws IOException {
        String taskString = response.body().string();
        response.close();
        JSONObject taskJsonObject = JSON.parseObject(taskString);
        Object taskResultString = taskJsonObject.get("data");
        JSONObject result = new JSONObject();
        if (Objects.nonNull(taskResultString)) {
            result = JSON.parseObject(taskResultString.toString());
        }
        if (Objects.isNull(result.get("file_path")) || Objects.isNull(result.get("upload_id"))) {
            result = null;
        }
        return result;
    }

    /**
     * 获取任务个数
     *
     * @param zipFile 要上传的文件位置
     * @return Integer
     */
    private int getTaskCount(File zipFile) {
        // 计算打包的文件数量（即任务个数）
        File[] files = zipFile.listFiles();
        int fileCount = 0;
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    fileCount++;
                }
            }
        }
        return fileCount;
    }

    /**
     * 下载rpm文件
     *
     * @param rpmUrl   rpm链接
     * @param downPath 下载路径
     */
    private List<String> downloadRpm(List<String> rpmUrl, String downPath) {
        int total = 1;
        // 限制最多开启3个线程
        if (rpmUrl.size() != 1) {
            total = rpmUrl.size() / 2;
        }
        List<List<String>> listList = Lists.partition(rpmUrl, total);
        int pageCount = listList.size(); // 将分割的集合长度作为线程数
        CountDownLatch countDownLatch = new CountDownLatch(pageCount);
        List<String> badUrl = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        for (List<String> list : listList) {
            cveTaskExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    // 下载文件
                    for (String url : list) { // 分别下载
                        try {
                            downloadRpm(url, badUrl, downPath);
                        } catch (IOException e) {
                            logger.error(e.getMessage());
                        }
                    }
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
            long endTime = System.currentTimeMillis();
            logger.info("文件下载耗费时间：-------{} 秒", (endTime - startTime) / 1000);
        } catch (InterruptedException e) {
            logger.error("线程池异常：{}", e.getMessage());
        }
        return badUrl;
    }

    /**
     * 文件下载
     *
     * @param url    下载链接
     * @param badUrl 不存在的链接
     * @param downPath   downPath
     */
    private void downloadRpm(String url, List<String> badUrl, String downPath) throws IOException {
        Response response = HttpRequestUtil.sendGetOrDelete(url, null, "GET");
        if (response.code() != 200) {
            badUrl.add(url);
            return;
        }
        // 创建一个输出流，用于写入文件
        File file = new File("/vss/scan/" + downPath);
        file.mkdirs();
        try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(file.getAbsoluteFile() + url.substring(url.lastIndexOf("/")))); InputStream inputStream = response.body().byteStream()) {
            // 从输入流中读取数据，并写入到输出流中
            byte[] buffer = new byte[1024 * 1024 * 2];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                outputStream.flush();
            }
            outputStream.flush();
        } catch (IOException e) {
            logger.error("发布包文件下载失败：{}", e.getMessage());
            badUrl.add(url);
        }
    }

    /**
     * 打包文件
     *
     * @param folderPath  文件路径
     * @param zipFilePath 压缩包文件保存
     * @param version     update版本
     * @throws IOException
     */
    public static void zipFolder(String folderPath, String zipFilePath, String version) throws IOException {
        int zipCounter = 1;
        File folder = new File(folderPath);
        File zipFile = new File(zipFilePath + File.separator + version + "_" + zipCounter + ".zip");

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)))) {
            zipFiles(zipFilePath, folder, zipCounter, zipOutputStream, version);
        }
    }

    /**
     *
     * @param zipFilePath     压缩包地址
     * @param folder          要打包的文件
     * @param zipCounter      文件路径
     * @param zipOutputStream 打包内容
     * @param version         update版本
     * @throws IOException
     */
    public static void zipFiles(String zipFilePath, File folder, long zipCounter, ZipOutputStream zipOutputStream, String version) throws IOException {
        long currentSize = 0;
        File[] files = folder.listFiles();

        if (files != null) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            // 开始压缩文件
            try {
                for (File file : files) {
                    if (currentSize + file.length() >= (3L * 1024 * 1024 * 1024)) { // 按照5个G进行打包
                        zipCounter++;
                        currentSize = file.length();
                        File zipFile = new File(zipFilePath + File.separator + version+ "_" + zipCounter + ".zip");
                        zipOutputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)));
                    }
                    try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(file))) {
                        String entryPath = file.getName();
                        ZipEntry entry = new ZipEntry(entryPath);
                        zipOutputStream.putNextEntry(entry);
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            zipOutputStream.write(buffer, 0, bytesRead);
                        }
                    }
                    currentSize += file.length();
                }
            } catch (IOException e) {
                logger.error("文件打包失败了----{}", e.getMessage());
            } finally {
                zipOutputStream.close();
            }
        }
    }

    /**
     * 获取IAM认证token
     *
     * @return String
     */
    public String getIamToken() {
        if (redisOperateUtils.hasKey("iam-token")) { // 如果存在直接返回
            try {
                return SecurityUtil.decrypt((String) redisOperateUtils.get("iam-token"), part1);
            } catch (Exception e) {
                logger.error("----解密失败-----");
            }
        }
        // 不存在则重新获取token
        List<String> methods = Collections.singletonList("password");
        Map<String, String> domain = new HashMap<>();
        domain.put("name", hwstaffUsername);
        Map<String, Object> user = new HashMap<>();
        user.put("domain", domain);
        user.put("name", hwstaffTenant);
        user.put("password", SecurityUtil.decrypt(hwstaffPassword, part1));
        Map<String, Object> password = new HashMap<>();
        password.put("user", user);
        Map<String, Object> identity = new HashMap<>();
        identity.put("methods", methods);
        identity.put("password", password);
        Map<String, Object> scoDomain = new HashMap<>();
        scoDomain.put("name", "cn-north-4");
        Map<String, Object> scope = new HashMap<>();
        scope.put("project", scoDomain);
        Map<String, Object> auth = new HashMap<>();
        auth.put("identity", identity);
        auth.put("scope", scope);
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("auth", auth);


        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("vss_iam_token_url");
        String iamTokenUrl = jenkinsJobConfig.getJenkinsUrl();
        String IAM_URL = DynamicPropertyFactory.getInstance().getStringProperty("iam.rul", iamTokenUrl).get();
        Response response = HttpRequestUtil.sendPost(IAM_URL, JSON.toJSON(requestBody).toString(), null);
        String iamToken = response.header("X-Subject-Token");
        if (response.code() != 201 || Objects.isNull(iamToken)) {
            response.close();
            logger.error("---------- IAM token request failed." + " ----------");
            return "";
        }
        response.close();
        // 存入缓存中，并设置过期时间
        try {
            redisOperateUtils.set("iam-token", SecurityUtil.encrypt(iamToken, part1), 12 * 3600, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("----加密失败----");
        }
        return iamToken;
    }

    /**
     * 查看扫描结果
     *
     * @param header         验证
     * @param scanChild      子任务集
     * @param childScanVo    子任务
     */
    private void queryChildScanResult(Map<String, String> header, List<Map<String, Object>> scanChild, CveScanVo childScanVo) {
        Map<String, Object> childResult = new HashMap<>();
        childResult.put("component", ProjectConstants.CommonNumber.NUMBER_ZERO);
        childResult.put("vuln", ProjectConstants.CommonNumber.NUMBER_ZERO);
        childResult.put("name", childScanVo.getFileName());
        childResult.put("scanStatus", childScanVo.getScanState());
        if (ProjectConstants.CveScanState.RIGHT.equals(childScanVo.getScanState())) { // 成功直接返回结果
            childResult.put("task_id", childScanVo.getTaskId());
            childResult.put("component", childScanVo.getComponent());
            childResult.put("vuln", childScanVo.getVuln());
            scanChild.add(childResult);
            return;
        }
        if (ProjectConstants.CveScanState.FAIL.equals(childScanVo.getScanState())
                || ProjectConstants.CveScanState.STOP.equals(childScanVo.getScanState())
                || ObjectUtils.isEmpty(childScanVo.getTaskId())) { // 失败也直接返回
            scanChild.add(childResult);
            return;
        }
        String taskId = childScanVo.getTaskId();
        childResult.put("task_id", taskId);
        String requestUrl = VSS_SCAN_TASK_URL + "/status?id=" + taskId;
        Response response = HttpRequestUtil.sendGetOrDelete(requestUrl, header, "GET");
        // 查询任务状态
        if (response == null || response.code() != ProjectConstants.CommonNumber.SUCCESS_CODE) { // 如果返回数据为空
            // 更新状态，直接修改为失败
            childResult.put("scanStatus", ProjectConstants.CveScanState.FAIL);
            cveReleaseScanOperation.updateReleaseScanStatus(ProjectConstants.CveScanState.FAIL, childScanVo.getId());
            scanChild.add(childResult);
            return;
        }
        JSONObject scanStatus = getScanStatus(response);
        if (Objects.isNull(scanStatus.get("status"))) {
            // 更新状态，直接修改为失败
            childResult.put("scanStatus", ProjectConstants.CveScanState.FAIL);
            cveReleaseScanOperation.updateReleaseScanStatus(ProjectConstants.CveScanState.FAIL, childScanVo.getId());
            scanChild.add(childResult);
            return;
        }
        // 查询成功，更新状态
        String status = scanStatus.get("status").toString();
        childResult.put("scanStatus", status);
        childScanVo.setScanState(status);
        if (ProjectConstants.CveScanState.RIGHT.equals(status)) { // 如果状态为扫描成功，查询开源漏洞数，并返回结果
            createExcelJob(header, scanChild, childScanVo, childResult);
        } else {
            scanChild.add(childResult);
        }
        cveReleaseScanOperation.updateReleaseScanStatus(childScanVo.getScanState(), childScanVo.getId());
    }

    /**
     * 创建报告任务
     *
     * @param header        请求头
     * @param scanChild     子任务集
     * @param childScanVo   子任务
     * @param childResult   子任务扫描结果
     */
    private void createExcelJob(Map<String, String> header, List<Map<String, Object>> scanChild, CveScanVo childScanVo, Map<String, Object> childResult) {
        // 进行二次扫描
        // 1、首先查询是否有数据了，有就证明已经完成了第二次扫描
        if (childScanVo.getComponent() != null) {
            childResult.put("component", childScanVo.getComponent());
            childResult.put("vuln", childScanVo.getVuln());
            childResult.put("scanStatus", ProjectConstants.CveScanState.RIGHT);
            childScanVo.setScanState(ProjectConstants.CveScanState.RIGHT);
            scanChild.add(childResult);
            return;
        }
        childResult.put("scanStatus", ProjectConstants.CveScanState.RIGHT);
        childScanVo.setScanState(ProjectConstants.CveScanState.RIGHT);
        // 计算组件漏洞数量
        String resultUrl = VSS_SCAN_TASK_URL + "/summary/opensource?id=" + childScanVo.getTaskId();
        Response taskResponse = HttpRequestUtil.sendGetOrDelete(resultUrl, header, "GET");
        JSONObject object = getScanStatus(taskResponse);
        // 解析开源漏洞数
        JSONObject software = JSON.parseObject(object.get("software").toString());
        childResult.put("vuln", software.get("vuln").toString());
        childResult.put("component", software.get("component").toString());
        scanChild.add(childResult);
        if (ObjectUtils.isNotEmpty(childScanVo.getExcelId())) { // 如果已经确认有id，就不再触发了
            return;
        }
        CompletableFuture.runAsync(() -> {
            // 标记为可以复扫，方便后续定时任务任务扫描
            cveReleaseScanOperation.updateMarkingIsRescan(ProjectConstants.CommonNumber.NUMBER_ZERO, childScanVo.getId());
            // 同时触发报告生成，方便后续进行报告下载
            createExcelJob(header, childScanVo);
        });
    }

    /**
     * 创建excel扫描任务
     *
     * @param header        请求头
     * @param childScanVo   子任务
     */
    private void createExcelJob(Map<String, String> header, CveScanVo childScanVo) {
        String resultUrl = VSS_SCAN_REPORT_URL + "/excel/create?id=" + childScanVo.getTaskId() + "&" + "locale=Zh";
        Response taskResponse = HttpRequestUtil.sendPost(resultUrl, childScanVo.getTaskId(), header);
        JSONObject resultExcel = null; // 获取返回值
        try {
            resultExcel = parsePdfValue(taskResponse);
            taskResponse.close();
        } catch (IOException e) {
            logger.error("解析excl创建返回结果失败");
            return;
        }
        childScanVo.setExcelId(Objects.isNull(resultExcel.get("id")) ? null : resultExcel.get("id").toString());
        childScanVo.setExcelState(ProjectConstants.CveScanState.WAIT); // 设置报告状态
        childScanVo.setExcelCreateTime(DateUtil.dateToString(new Date())); // 报告生成时间
        cveReleaseScanOperation.updatePdf(childScanVo, childScanVo.getId(), false);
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
            logger.error(e.getMessage());
        }
        response.close();
        JSONObject statusJsonObject = JSON.parseObject(statusString);
        Object statusResult = statusJsonObject.get("data");
        if (Objects.nonNull(statusResult)) {
            result = JSON.parseObject(statusResult.toString());
        }
        return result;
    }

    /**
     * 下载复扫后的报告
     *
     * @param id  任务id
     * @return byte[]
     */
    public byte[] downloadReScanChildExcel(String id) {
        // 根据id查询是否有该任务:
        CveScanVo cveScanVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (cveScanVo == null) {
            return new byte[0];
        }
        // 获取对象
        String excelBinaryString = cveScanVo.getExcelBinary();
        if (StringUtils.isBlank(excelBinaryString)) {
            return new byte[0];
        }
        byte[] excelBinary = Base64.getDecoder().decode(excelBinaryString);
        if (excelBinary == null || excelBinary.length == 0) {
            return new byte[0];
        }
        return excelBinary;
    }

    /**
     * 判断是否已经完成复扫，没有就再出发复扫
     *
     * @param id 数据库id
     * @return MultiResponse
     */
    public MultiResponse downloadRescanExcelReportTimeOut(String id) {
        // 根据id查询是否有该任务:
        CveScanVo reportVo = cveReleaseScanOperation.queryChildTaskByTaskId(id);
        if (reportVo == null) {
            return new MultiResponse().code(500).message("本地无数据");
        }
        if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(reportVo.getIsRescan()) && !ObjectUtils.isEmpty(reportVo.getExcelId())) {
            return new MultiResponse().code(500).message("报告生成中，请稍后下载！！！");
        }
        if (ObjectUtils.isEmpty(reportVo.getIsRescan())) {
            Map<String, String> header = new HashMap<>();
            header.put("X-Auth-Token", getIamToken());
            createExcelJob(header, reportVo);
            cveReleaseScanOperation.updateMarkingIsRescan(ProjectConstants.CommonNumber.NUMBER_ZERO, reportVo.getId());
            Map<String, String> map = new HashMap<>();
            // todo: 调用漏洞扫描服务
//            RestTemplateUtil.postForObject(URL, map, MultiResponse.class);
            return new MultiResponse().code(500).message("报告正在进行补丁修复扫描，预计扫描时间5分钟左右！！！");
        }
        if (ObjectUtils.isEmpty(reportVo.getExcelBinary())) {
            return new MultiResponse().code(500).message("报告生成中，请稍后下载！！！");
        }
        return new MultiResponse().code(200).message("success");
    }


    /**
     * 下载复扫后的报告
     *
     * @param id        任务id
     * @param isRescan  是否是复扫报告
     * @param isUpdate  是否是复扫报告
     * @return byte[]
     */
    public byte[] downloadLtsChildExcel(String id, String isRescan, String isUpdate) {
        // 根据id查询是否有该任务:
        Map childTask = new HashMap();
        if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isUpdate)) { // 0 表示LTS
            childTask = ltsSafeScanOperation.queryTaskById(id);
        }
        if (ProjectConstants.CommonNumber.ONE.equals(isUpdate)) { // 1 表示update
            childTask = ltsSafeScanOperation.queryUpdateTaskById(id);
        }
        String excelBinaryString = "";
        if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isUpdate)) {
            if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isRescan)) {
                excelBinaryString = Objects.isNull(childTask.get("oldExcelBinary")) ? "" : childTask.get("oldExcelBinary").toString();
            } else {
                excelBinaryString = Objects.isNull(childTask.get("newExcelBinary")) ? "" : childTask.get("newExcelBinary").toString();
            }
        } else {
            if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isRescan)) {
                excelBinaryString = Objects.isNull(childTask.get("old_excel_binary")) ? "" : childTask.get("old_excel_binary").toString();
            } else {
                excelBinaryString = Objects.isNull(childTask.get("new_excel_binary")) ? "" : childTask.get("new_excel_binary").toString();
            }
        }
        if (ObjectUtils.isEmpty(excelBinaryString)) {
            return new byte[0];
        }
        byte[] excelBinary = Base64.getDecoder().decode(excelBinaryString);
        if (excelBinary == null || excelBinary.length == 0) {
            return new byte[0];
        }
        return excelBinary;
    }

    /**
     * 判断是否可以下载
     *
     * @param id        任务id
     * @param isRescan  是否是复扫报告
     * @param isUpdate  是否是update版本
     * @return MultiResponse
     */
    public MultiResponse downloadLtsExcelReportTimeOut(String id, String isRescan, String isUpdate) {
        Map childTask = new HashMap();
        if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isUpdate)) { // 0表示LTS
            childTask = ltsSafeScanOperation.queryTaskById(id);
        }
        if (ProjectConstants.CommonNumber.ONE.equals(isUpdate)) { // 1表示update
            childTask = ltsSafeScanOperation.queryUpdateTaskById(id);
        }
        if (childTask == null) {
            return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("该任务不存在");
        }
        if (ProjectConstants.CommonNumber.ONE.equals(isUpdate)) { // update版本
            if (Objects.isNull(childTask.get("excel_state")) || !"R".equals(childTask.get("excel_state"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告正在生成中，请稍后下载");
            }
            if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isRescan) && Objects.isNull(childTask.get("old_excel_binary"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告生成失败，请联系Majun人员确认");
            }
            if (ProjectConstants.CommonNumber.ONE.equals(isRescan) && Objects.isNull(childTask.get("new_excel_binary"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告生成失败，请联系Majun人员确认");
            }
        } else {
            if (Objects.isNull(childTask.get("excelStatus")) || !"R".equals(childTask.get("excelStatus"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告正在生成中，请稍后下载");
            }
            if (ProjectConstants.CommonNumber.NUMBER_ZERO.equals(isRescan) && Objects.isNull(childTask.get("oldExcelBinary"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告生成失败，请联系Majun人员确认");
            }
            if (ProjectConstants.CommonNumber.ONE.equals(isRescan) && Objects.isNull(childTask.get("newExcelBinary"))) {
                return new MultiResponse().code(ProjectConstants.CommonNumber.ERROR_CODE).message("报告生成失败，请联系Majun人员确认");
            }
        }
        return new MultiResponse().code(ProjectConstants.CommonNumber.SUCCESS_CODE).message("success");
    }

}
