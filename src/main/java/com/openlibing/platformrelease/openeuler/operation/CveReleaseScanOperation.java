package com.openlibing.platformrelease.openeuler.operation;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.vo.CveScanVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 *
 * 发布扫描任务操作类
 *
 */
@Component
public class CveReleaseScanOperation {

    /**
     * 发布的子任务漏扫表
     */
    public static final String CVE_RELEASE_CHILD_SCAN = "cve_release_child_scan";

    /**
     * 发布的漏扫表
     */
    public static final String CVE_RELEASE_SCAN = "cve_release_scan";

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 保存发布扫描子任务
     *
     * @param cveScanVo       任务信息
     */
    public CveScanVo saveChildTask(CveScanVo cveScanVo) {
        return mongoTemplate.save(cveScanVo, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     *  更新扫描结果
     *
     * @param fail             更新任务创建错误信息
     * @param id               任务id
     * @param errorMessage     错误信息
     */
    public void updateReleaseCreateStatus(String fail, String id, String errorMessage) {
        Update update = new Update();
        update.set("scan_state", fail);
        update.set("error_info", errorMessage);
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新任务信息
     *
     * @param result   任务创建的结果
     * @param taskId   华为云任务id
     * @param id       数据库id
     * @param length   文件大小KB
     */
    public void updateReleaseScanTask(String id, JSONObject result, String taskId, long length) {
        Update update = new Update();
        String filePath = result.get("file_path").toString(); // 文件保存路径
        String fileName = result.get("file_name").toString();
        String uploadId = result.get("upload_id").toString(); // 分片上传任务id
        update.set("file_name", fileName);
        update.set("file_path", filePath);
        update.set("upload_id", uploadId);
        BigDecimal bigDecimal = new BigDecimal(String.valueOf(length));
        BigDecimal bigDecimal2 = bigDecimal.divide(BigDecimal.valueOf(1024 * 1024), 2, BigDecimal.ROUND_HALF_UP);
        update.set("file_size", String.valueOf(bigDecimal2));
        update.set("task_id", taskId); // 任务id
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 查询发布子任务
     *
     * @param id      父任务id
     * @return List<CveScanVo>
     */
    public List<CveScanVo> queryChildTask(String id) {
        return mongoTemplate.find(new Query(Criteria.where("release_parent_id").is(id)), CveScanVo.class, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新发布
     *
     * @param status 状态
     * @param id     数据库id
     */
    public void updateReleaseScanStatus(String status, String id) {
        Update update = new Update();
        update.set("scan_state", status); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    public void updateReleaseScanStatusByParentId(String status, String parentId) {
        Update update = new Update();
        update.set("scan_state", status); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("release_parent_id").is(parentId)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新发布漏洞扫描结果
     *
     * @param component 状态
     * @param vuln 状态
     * @param id     数据库id
     */
    public void updateReleaseScanResult(String component, String vuln, String id) {
        Update update = new Update();
        update.set("component", component); // 更改状态
        update.set("vuln", vuln); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    public void updateReleaseScanResultByParentId(String component, String vuln, String parentId) {
        Update update = new Update();
        update.set("component", component); // 更改状态
        update.set("vuln", vuln); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("release_parent_id").is(parentId)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     *  更新父任务状态
     *
     * @param fail             更新任务创建错误信息
     * @param id               任务id
     */
    public void updateReleaseParentStatus(String fail, String id) {
        Update update = new Update();
        update.set("scan_state", fail);
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_SCAN);
    }

    /**
     * 通过taskid查询子扫描任务（发布）
     *
     * @param id      子扫描任务id
     * @return List<CveScanVo>
     */
    public CveScanVo queryChildTaskByTaskId(String id) {
        return mongoTemplate.findOne(new Query(Criteria.where("task_id").is(id)), CveScanVo.class, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新任务状态
     *
     * @param status 状态
     * @param id     数据库id
     */
    public void updateScanStatus(String status, String id) {
        Update update = new Update();
        update.set("scan_state", status); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新开始时间和结束时间到库中
     *
     * @param id        数据库id
     * @param startTime 开始时间
     * @param endTime   结束时间
     */
    public void updateTime(String id, String startTime, String endTime) {
        Update update = new Update();
        update.set("start_time", startTime);
        update.set("end_time", endTime);
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新cve表中pdf任务情况(发布子任务)
     *
     *  @param cveScanVo cve
     * @param id     cve数据库id
     */
    public void updatePdf(CveScanVo cveScanVo, String id, boolean isPdf) {
        Update update = new Update();
        if (isPdf) {
            update.set("report_state", cveScanVo.getReportState()); // 更改状态
            update.set("report_id", cveScanVo.getReportId()); // 更新任务id
            update.set("report_create_time", cveScanVo.getReportCreateTime());
        } else {
            update.set("excel_state", cveScanVo.getExcelState()); // 更改状态
            update.set("excel_id", cveScanVo.getExcelId()); // 更新任务id
            update.set("excel_create_time", cveScanVo.getExcelCreateTime());
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新cve表中pdf任务状态
     *
     * @param status        状态
     * @param id            cve数据库id
     */
    public void updatePdfStatus(String status, String id) {
        Update update = new Update();
        update.set("report_state", status); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 更新cve表中excel任务状态
     *
     * @param status        状态
     * @param id            cve数据库id
     */
    public void updateExcelStatus(String status, String id) {
        Update update = new Update();
        update.set("excel_state", status); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }

    /**
     * 标记是否完成复扫
     *
     * @param number   复扫标识
     * @param id       数据库id
     */
    public void updateMarkingIsRescan(String number, String id) {
        Update update = new Update();
        update.set("is_rescan", number); // 更改状态
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
    }
}
