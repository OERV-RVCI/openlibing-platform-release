package com.openlibing.platformrelease.business.validatedGroup;

/**
 * @description 用于分级校验，定义一些常用的组
 */
public class CommonGroups {

    // 自动动添加发布评审单
    public interface addReleaseReviewAuto {}
    // 手动添加发布评审单
    public interface addReleaseReviewByUser {}
    public interface submitReleaseReview {}

    // 添加数据
    public interface addData {}
    // 修改数据
    public interface updateData {}
    // 查询数据
    public interface queryData {}

}
