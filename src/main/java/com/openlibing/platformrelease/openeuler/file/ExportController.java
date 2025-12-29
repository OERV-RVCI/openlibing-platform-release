package com.openlibing.platformrelease.openeuler.file;

import com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;
import com.openlibing.platformrelease.openeuler.impl.ExportDelegateImpl;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 导出功能Controller层
 */
@RestController
@RequestMapping("/publish/export")
public class ExportController {

    @Autowired
    private ExportDelegateImpl exportDelegate;

    /**
     * cve和bugfix清单导出
     * @param reviewId    reviewId
     * @return FileResponse
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportAllCveAndBugfix", method = RequestMethod.POST)
    public Resource exportAllCveAndBugfix(@RequestParam(value = "reviewId") String reviewId, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportAllCveAndBugfixAll(reviewId, userId, true),
                "CVE&BUGFIX-DATA-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * cve和bugfix清单导出-多架构评审单
     * @param manyFrameworkReviewId    manyFrameworkReviewId
     * @return FileResponse
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportManyFrameworkCveAndBugfix", method = RequestMethod.POST)
    public Resource exportManyFrameworkCveAndBugfix(@RequestParam(value = "manyFrameworkReviewId") String manyFrameworkReviewId, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportManyFrameworkCveAndBugfix(manyFrameworkReviewId, userId, false),
                "CVE&BUGFIX-DATA-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * 版本问题解决率导出
     * @param queryInfo
     * @param userId
     * @return
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportProblemSolve", method = RequestMethod.POST)
    public Resource exportProblemSolve(@RequestBody QueryProblemSolveModel queryInfo, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportProblemSolve(queryInfo, userId),
                "issues-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * 发布情况概览导出
     * @param queryModel
     * @param userId
     * @return
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportPlatformCveOrBugfixSumList", method = RequestMethod.POST)
    public Resource exportPlatformCveOrBugfixSumList(@RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportPlatformCveOrBugfixSumList(queryModel, userId),
                "cve&bugfix-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * 高危漏洞修复概览导出
     * @param queryModel
     * @param userId
     * @return
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportBugFixesList", method = RequestMethod.POST)
    public Resource exportBugFixesList(@RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportBugFixesList(queryModel, userId),
                "high-issues-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * 缺陷修复各sig占比导出
     * @param queryModel
     * @param userId
     * @return
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/exportSigProportionList", method = RequestMethod.POST)
    public Resource exportSigProportionList(@RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId") String userId) {
        return new FileResponse(exportDelegate.exportSigProportionList(queryModel, userId),
                "sig-proportion-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx");
    }

    /**
     * issue责任人导出
     *
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @PostMapping("/exportIssueOwnerManagerList")
    public void exportCveSource(HttpServletResponse response) {
        byte[] bytes;
        bytes = exportDelegate.exportIssueOwnerManagerList();
        if (bytes.length == 0) {
            bytes = "no file to download".getBytes(StandardCharsets.UTF_8);
        }
        reportExcel(response, bytes, "issue责任人管理");
    }

    /**
     * 导出excel文件
     *
     * @param response   响应体
     * @param bytes      内容
     */
    private void reportExcel(HttpServletResponse response, byte[] bytes, String fileName) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" +
                URLEncoder.encode(fileName + getTime() + ".xlsx", StandardCharsets.UTF_8).replace("+", "%20"));
            response.setContentLength(bytes.length);
            // 4. 写入响应流
            response.getOutputStream().write(bytes);
            response.flushBuffer();
        } catch (IOException e) {
            throw new RuntimeException("export personal data error!");
        }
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

}
