package com.openlibing.platformrelease.openeuler.file;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.impl.VssDelegateImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/vss")
public class VssController {

    @Autowired
    VssDelegateImpl vssDelegate;

    /**
     * 查询发布子任务执行的状态
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/child/status", method = RequestMethod.GET)
    public MultiResponse queryVssScanChildStatus(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryVssScanChildStatus(id);
    }

    /**
     * 获取开源漏洞分析统计数据(多任务)
     *
     * @param id 任务id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/opensource", method = RequestMethod.GET)
    public MultiResponse queryChildOpensource(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildOpensource(id);
    }

    /**
     * 获取开源漏洞分析统计数据详情(多任务)
     *
     * @param id 任务id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/opensource/detail", method = RequestMethod.GET)
    public MultiResponse queryChildOpensourceDetail(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildOpensourceDetail(id);
    }

    /**
     * 获取开源漏洞分析统计数据的许可协议TOP6
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/openlicense", method = RequestMethod.GET)
    public MultiResponse queryChildLicense(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildLicense(id);
    }

    /**
     * 获取密钥和信息泄露统计数据
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/infoLeak", method = RequestMethod.GET)
    public MultiResponse queryChildInfoLeak(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildInfoLeak(id);
    }

    /**
     * 获取安全配置统计数据(发布子任务)
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/secConfig", method = RequestMethod.GET)
    public MultiResponse queryChildSecConfig(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildSecConfig(id);
    }

    /**
     * 获取安全配置统计饼状图数据(发布子任务)
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/secConfigChart", method = RequestMethod.GET)
    public MultiResponse queryChildSecConfigChart(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildSecConfigChart(id);
    }

    /**
     * 获取安全编译选项统计数据
     *
     * @param id 数据库的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/task/summary/child/secCompile", method = RequestMethod.GET)
    public MultiResponse queryChildSecCompile(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.queryChildSecCompile(id);
    }

    /**
     * 创建报告PDF
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/report/pdf/child/create", method = RequestMethod.GET)
    public MultiResponse createChildReport(@RequestParam(value = "id", required = true) String id) throws IOException {

        return vssDelegate.createChildReport(id);
    }

    /**
     * 查看报告PDF状态
     *
     * @param id 数据的id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/report/pdf/child/status", method = RequestMethod.GET)
    public MultiResponse queryChildReportStatus(@RequestParam(value = "id", required = true) String id) throws IOException {

        return vssDelegate.queryChildReportStatus(id);
    }

    /**
     * 判断是报告超时
     *
     * @param id    数据的id
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/pdf/child/timeout", method = RequestMethod.GET)
    public MultiResponse downloadChildReportTimeOut(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.downloadChildReportTimeOut(id);
    }

    /**
     * 下载报告PDF
     *
     * @param id 数据的id
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/pdf/child/download", method = RequestMethod.GET)
    public ResponseEntity<ByteArrayResource> downloadChildReport(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.downloadChildReport(id);
    }

    /**
     * 创建excel报告
     *
     * @param id 任务id
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/excel/child/create", method = RequestMethod.GET)
    public MultiResponse createChildExcel(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.createChildExcel(id);
    }

    /**
     * 查看报告excel状态
     *
     * @param id 任务id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/report/excel/child/status", method = RequestMethod.GET)
    public MultiResponse queryChildExcelStatus(@RequestParam(value = "id", required = true) String id) throws IOException {

        return vssDelegate.queryChildExclStatus(id);
    }

    /**
     * 下载excel报告
     *
     * @param id 任务id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/report/excel/child/download", method = RequestMethod.GET)
    public Resource downloadChildExcel(@RequestParam(value = "id", required = true) String id) {
        byte[] bytes = vssDelegate.downloadChildExcel(id);
        if (bytes.length == 0) {
            bytes = "no file to download".getBytes(StandardCharsets.UTF_8);
        }
        return new FileResponse(bytes, "二进制扫描excel报告" + getTime() + ".xls");
    }


    /**
     * 下载复扫后的报告
     *
     * @param id 任务id
     * @return MultiResponse
     */
    @RequestMapping(value = "/sbc/report/excel/rescan/download", method = RequestMethod.GET)
    public Resource downloadReScanChildExcel(@RequestParam(value = "id", required = true) String id) {
        byte[] bytes = vssDelegate.downloadReScanChildExcel(id);
        if (bytes.length == 0) {
            bytes = "no file to download".getBytes(StandardCharsets.UTF_8);
        }
        return new FileResponse(bytes, "二进制扫描excel报告" + getTime() + ".xls");
    }

    /**
     * 判断excel复扫是否完成
     *
     * @param id    数据的id
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/excel/rescan/timeout", method = RequestMethod.GET)
    public MultiResponse downloadRescanExcelReportTimeOut(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.downloadRescanExcelReportTimeOut(id);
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
     * 判断excel报告是否超时
     *
     * @param id    数据的id
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/excel/child/timeout", method = RequestMethod.GET)
    public MultiResponse downloadChildExcelReportTimeOut(@RequestParam(value = "id", required = true) String id) {

        return vssDelegate.downloadChildExcelReportTimeOut(id);
    }

    /**
     * 判断LTS版本的excel报告是否可以下载
     *
     * @param id          数据的id
     * @param isRescan    是否是复扫报告
     * @param isUpdate    是否是复扫报告
     * @return ResponseEntity<ByteArrayResource>
     */
    @RequestMapping(value = "/sbc/report/excel/ltsChild/timeout", method = RequestMethod.GET)
    public MultiResponse downloadLtsExcelReportTimeOut(@RequestParam(value = "id", required = true) String id, @RequestParam(value = "isRescan", required = true) String isRescan, @RequestParam(value = "isUpdate", required = true) String isUpdate) {

        return vssDelegate.downloadLtsExcelReportTimeOut(id, isRescan, isUpdate);
    }


    /**
     * 下载LTS复扫后的报告
     *
     * @param id       任务id
     * @param isRescan 是否是复扫报告
     * @param isUpdate 是否是复扫报告
     * @return Resource
     */
    @RequestMapping(value = "/sbc/report/excel/ltsChild/download", method = RequestMethod.GET)
    public Resource downloadLtsChildExcel(@RequestParam(value = "id", required = true) String id, @RequestParam(value = "isRescan", required = true) String isRescan, @RequestParam(value = "isUpdate", required = true) String isUpdate) {
        byte[] bytes = vssDelegate.downloadLtsChildExcel(id, isRescan, isUpdate);
        if (bytes.length == 0) {
            bytes = "no file to download".getBytes(StandardCharsets.UTF_8);
        }
        if ("0".equals(isUpdate)) {
            return new FileResponse(bytes, "LTS二进制扫描excel报告" + getTime() + ".xlsx");
        }
        return new FileResponse(bytes, "update二进制扫描excel报告" + getTime() + ".xlsx");
    }
}
