package com.openlibing.platformrelease.business.mapper;

import com.openlibing.platformrelease.business.entity.base.HwProjectEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @description 华为云项目信息
 * @since: 2024/11/21 16:04
 */
@Mapper
public interface HwProjectInfoMapper {
    /**
     * 查询华为云项目数据
     *
     * @return 影响行数
     */
    List<HwProjectEntity> queryHwProjectInfo(Integer projectId);
}
