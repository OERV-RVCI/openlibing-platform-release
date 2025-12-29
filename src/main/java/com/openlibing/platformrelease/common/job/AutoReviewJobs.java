package com.openlibing.platformrelease.common.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.huaweicloud.sdk.codeartspipeline.v2.CodeArtsPipelineClient;
import com.huaweicloud.sdk.codeartspipeline.v2.model.ShowPipelineRunDetailRequest;
import com.huaweicloud.sdk.codeartspipeline.v2.model.ShowPipelineRunDetailResponse;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.HwProjectInfoEntity;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.decision.HwProjectInfoDao;
import com.openlibing.platformrelease.business.service.impl.ReleaseDecisionServiceImpl;
import com.openlibing.platformrelease.business.service.impl.SafeScanServiceImpl;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.common.config.thread.ThreadPoolProperties;
import com.openlibing.platformrelease.common.exception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * 自动执行评审单定时任务
 */
@Slf4j
@Configuration
@EnableScheduling
public class AutoReviewJobs {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private HwProjectInfoDao hwProjectInfoDao;
    @Autowired
    private SafeScanServiceImpl safeScanServiceImpl;
    @Autowired
    private ReleaseDecisionServiceImpl releaseDecisionServiceImpl;
    @Autowired
    private ThreadPoolProperties threadPoolProperties;
    @Autowired
    @Qualifier("visibleTaskExecutor")
    private Executor taskExecutor;

    @Autowired
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    public void autoReview() throws Exception {
        log.info("Starting automatic release review task execution");

        //查询待处理的任务
        List<ReleaseReviewEntity> reviewList = releaseReviewDao.selectList(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .in(ReleaseReviewEntity::getAutoReviewStatus, Arrays.asList(ExecuteStatusEnum.WAIT.getCode(), ExecuteStatusEnum.FAIL.getCode()))
                        .lt(ReleaseReviewEntity::getAutoReviewFailCount, 4)
                        .last("LIMIT " + threadPoolProperties.getCorePoolSize())
        );

        //任务数量
        int size = reviewList.size();
        log.info("Retrieved {} automatic review tasks", size);

        if (size == 0) {
            log.info("No pending tasks to process");
            return;
        }

        CountDownLatch countDownLatch = new CountDownLatch(size);

        reviewList.forEach(reviewEntity -> {
            taskExecutor.execute(() -> processReview(reviewEntity, countDownLatch));
        });

        //阻塞,指定最大限制的等待时间，阻塞最多等待一定的时间后就解除阻塞
        countDownLatch.await(5, TimeUnit.MINUTES);
        log.info("Automatic release review task execution completed");
    }

    private void processReview(ReleaseReviewEntity reviewEntity, CountDownLatch countDownLatch) {
        try {
            if (!acquireTaskLock(reviewEntity)) {
                return; // 如果抢占任务失败，直接返回
            }

            String pipelineStatus = getPipelineRunDetail(reviewEntity);
            if ("RUNNING".equals(pipelineStatus)) {
                // 如果构建流水线正在运行，跳过，继续等待下次执行
                releaseReviewDao.update(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .set(ReleaseReviewEntity::getAutoReviewStatus, ExecuteStatusEnum.WAIT.getCode())
                        .eq(ReleaseReviewEntity::getId, reviewEntity.getId()));
                return;
            } else if ("COMPLETED".equals(pipelineStatus)) {
                executeReview(reviewEntity); // 如果流水线已完成，执行评审
            } else {
                throw new BusinessException("构建流水线运行异常", 500);
            }
            // 更新任务状态
            releaseReviewDao.update(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                    .set(ReleaseReviewEntity::getAutoReviewStatus, ExecuteStatusEnum.SUCCESS.getCode())
                    .eq(ReleaseReviewEntity::getId, reviewEntity.getId()));
        } catch (Exception e) {
            log.error("Automatic release review task execution failed, review ID: {}", reviewEntity.getId(), e);
            releaseReviewDao.update(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                    .set(ReleaseReviewEntity::getAutoReviewStatus, ExecuteStatusEnum.FAIL.getCode())
                    .set(ReleaseReviewEntity::getAutoReviewFailCount, reviewEntity.getAutoReviewFailCount() + 1)
                    .eq(ReleaseReviewEntity::getId, reviewEntity.getId()));
        } finally {
            countDownLatch.countDown();
        }
    }

    // 抢占任务
    private boolean acquireTaskLock(ReleaseReviewEntity reviewEntity) {
        int update = releaseReviewDao.update(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                .set(ReleaseReviewEntity::getAutoReviewStatus, ExecuteStatusEnum.EXECUTING.getCode())
                .eq(ReleaseReviewEntity::getId, reviewEntity.getId())
                .in(ReleaseReviewEntity::getAutoReviewStatus, Arrays.asList(ExecuteStatusEnum.WAIT.getCode(), ExecuteStatusEnum.FAIL.getCode()))
                .le(ReleaseReviewEntity::getAutoReviewFailCount, 3));

        if (update <= 0) {
            log.warn("Failed to acquire task lock for task ID: {}, current status: {}.", reviewEntity.getId(), reviewEntity.getAutoReviewStatus());
            return false;
        }
        return true;
    }

    // 获取构建流水线运行详情
    public String getPipelineRunDetail(ReleaseReviewEntity reviewEntity) throws Exception {
        if (reviewEntity.getCicdPipelineId() == null || reviewEntity.getCicdPipelineRunId() == null) {
            throw new BusinessException("No pipeline information found.", 500);
        }
        // 查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, reviewEntity.getProjectId());
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            throw new BusinessException("No such HW Cloud project information found.", 500);
        }
        CodeArtsPipelineClient client = releaseDecisionServiceImpl.auth(hwProjectInfoEntity);
        if (client == null) {
            throw new BusinessException("HW Cloud authentication failed.", 500);
        }
        ShowPipelineRunDetailRequest request = new ShowPipelineRunDetailRequest();
        // 4.选择流水线
        request.withProjectId(hwProjectInfoEntity.getHwProjectId());
        request.withPipelineId(reviewEntity.getCicdPipelineId());
        // 选择流水线运行实例ID
        request.withPipelineRunId(reviewEntity.getCicdPipelineRunId());
        ShowPipelineRunDetailResponse response = client.showPipelineRunDetail(request);
        if (response.getHttpStatusCode() != 200 || StringUtils.isBlank(response.getStatus())) {
            throw new BusinessException("get pipeline-run detail failed", 500);
        }
        String pipelineStatus = response.getStatus();
        // COMPLETED：已完成
        // RUNNING：运行中
        // FAILED：失败
        // CANCELED：取消
        // PAUSED：暂停
        // SUSPEND：挂起
        // IGNORED：忽略
        log.info("pipeline-run status:{}", pipelineStatus);
        return pipelineStatus;
    }

    /**
     * 自动执行发布评审
     *
     * @param reviewEntity
     * @throws Exception
     */
    public void executeReview(ReleaseReviewEntity reviewEntity) throws Exception {
        // 1.执行病毒扫描
        if (YesOrNoEnum.YES.getCode().equals(reviewEntity.getHaveVirusScan())
                && !ExecuteStatusEnum.EXECUTING.getCode().equals(reviewEntity.getVirusScanStatus())) {
            List<ReleaseReviewVirusScanVo> list =
                releaseReviewVirusScanDao.querySoftwareListByReviewId(reviewEntity.getId());
            boolean virusScanResult =
                safeScanServiceImpl.performVirusScan(reviewEntity.getProjectId(),
                    reviewEntity, null, true, list);
            if (!virusScanResult) {
                throw new BusinessException("Virus scan failed.", 500);
            }
        }
        // 2.执行发布决策
        // 更新评审单发布决策内容和决策状态
        ReleaseDecisionDTO decisionDTO = new ReleaseDecisionDTO();
        decisionDTO.setReviewId(reviewEntity.getId());
        decisionDTO.setDecisionContent("自动通过");
        decisionDTO.setTagName("tag名称");
        decisionDTO.setReleaseName("release名称");
        decisionDTO.setReleaseDescription("release描述");
        releaseDecisionServiceImpl.updateReleaseDecisionInfo(decisionDTO, reviewEntity);
        // 触发发布
        releaseDecisionServiceImpl.runRelease(reviewEntity.getProjectId(), reviewEntity, decisionDTO);
    }
}
