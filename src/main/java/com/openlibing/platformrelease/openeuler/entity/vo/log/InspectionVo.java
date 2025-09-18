package com.openlibing.platformrelease.openeuler.entity.vo.log;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 仓库级别平均时间接收体
 *
 * @author cqx
 * @since 2022/4/2516:36
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InspectionVo {
    // 区域
    private String domainName;

    // 社区
    private String projectName;

    // 仓库
    private String repoNameEn;

    private long dateTime;

    private List<InspectionVo> inspectionVos;

    // 个数
    private long count;

    // 已解决数
    private long solveCount;

    // 未解决数
    private long issueCount;

    private String result;

    private String codeCheckStatus;

    private String dateTimeGroup;

    private String codeLineGroup;

    private String userId;

    private String date;

    private int total;

    public InspectionVo(String domainName, String projectName, String repoNameEn, long dateTime,
                        List<InspectionVo> inspectionVos) {
        this.domainName = domainName;
        this.projectName = projectName;
        this.repoNameEn = repoNameEn;
        this.dateTime = dateTime;
        this.inspectionVos = inspectionVos;
    }
}

