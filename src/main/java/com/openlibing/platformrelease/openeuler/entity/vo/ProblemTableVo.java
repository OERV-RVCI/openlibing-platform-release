package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 版本待修复问题清单
 */
@Data
public class ProblemTableVo implements Serializable {

    private String number;//任务ID/任务编号
    private String title;//任务标题
    private String issue_state;//任务状态
    private String priority;//优先级
    private String assignee;//任务负责人
    private String labels;//标签
    private String issue_type;//任务类型
    private String created_at;//创建时间

    private String link;//任务路径
    private String repo;//关联仓库
    private String sig;//sig组
    private String milestone;//里程碑

    private String ownerName;
    private String domain;//所属边界
    private String department;//所属领域
    private String ownerRemark;//任务负责人备注
    private String author;//测试提单人
    private String stayTime;//停留时间(天)
}
