package com.openlibing.platformrelease.business.mapper.decision;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.decision.HwProjectInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Title: HwProjectInfoDao
 * @Package: com.openlibing.releaseplatform.business.mapper.decision
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 17:14
 * @Version: 1.0
 */
@Mapper
public interface HwProjectInfoDao extends BaseMapper<HwProjectInfoEntity> {

    // 根据repoId查询仓库地址
    String queryRepoUrl(@Param("repoId") Integer repoId);

}
