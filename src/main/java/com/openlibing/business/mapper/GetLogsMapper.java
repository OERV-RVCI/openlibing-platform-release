package com.openlibing.business.mapper;

import com.openlibing.common.vo.LogsDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface GetLogsMapper {

    /**
     * 新增数据
     *
     * @param groupLog 实例对象
     * @return 影响行数
     */
    int insert(@Param("groupLog") LogsDetailVO groupLog, @Param("tableName") String tableName);

}