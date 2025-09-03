package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.vo.CveScanVo;
import com.openlibing.platformrelease.openeuler.enums.ProjectConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
 *
 * cve 漏洞扫描操作类
 *
 */
@Component
public class CveVssScanOperation {

    /**
     * 漏洞扫面任务表
     */
    public static final String CVE_SCAN_INFO = "cve_scan_info";

    /**
     * 发布的漏扫表
     */
    public static final String CVE_RELEASE_SCAN = "cve_release_scan";

    /**
     * 发布的子任务漏扫表
     */
    public static final String CVE_RELEASE_CHILD_SCAN = "cve_release_child_scan";

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 保存扫描任务
     *
     * @param cveScanVo 任务信息
     * @param isVuln    是否是发布扫描
     */
    public CveScanVo saveTaskScan(CveScanVo cveScanVo, boolean isVuln) {
        if (isVuln) {
            return mongoTemplate.insert(cveScanVo, CVE_RELEASE_SCAN);
        }
        return mongoTemplate.insert(cveScanVo, CVE_SCAN_INFO);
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
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_SCAN);
    }

    /**
     *  记录本次扫描的任务个数
     *
     * @param fileCount     个数
     * @param id      数据库id
     */
    public void updateReleaseTaskCount(int fileCount, String id) {
        Update update = new Update();
        update.set("scan_count", fileCount);
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_SCAN);
    }

    /**
     * 根据id查询创建的任务
     *
     * @param id        数据库id
     * @param isRelease 是否是发布流水线任务
     * @return CveScanVo
     */
    public CveScanVo queryCveScanTask(String id, boolean isRelease) {
        if (isRelease) {
            return mongoTemplate.findById(id, CveScanVo.class, CVE_RELEASE_SCAN);
        }
        return mongoTemplate.findById(id, CveScanVo.class, CVE_SCAN_INFO);
    }

    /**
     * 更新任务状态
     *
     * @param status 状态
     * @param id     数据库id
     */
    public void updateScanStatus(String status, String id, String isRelease) {
        Update update = new Update();
        update.set("scan_state", status); // 更改状态
        if (ProjectConstants.CommonNumber.ONE.equals(isRelease)) {
            mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
            return;
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_SCAN_INFO);
    }
    /**
     * 更新开始时间和结束时间到库中
     *
     * @param id        数据库id
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param isRelease 是否是发布
     */
    public void updataTime(String id, String startTime, String endTime, String isRelease) {
        Update update = new Update();
        update.set("start_time", startTime);
        update.set("end_time", endTime);
        if (ProjectConstants.CommonNumber.ONE.equals(isRelease)) {
            mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_RELEASE_CHILD_SCAN);
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(id)), update, CVE_SCAN_INFO);
    }
}
