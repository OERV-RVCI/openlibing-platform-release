package com.openlibing.platformrelease.business.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Pageable;
import com.openlibing.platformrelease.business.entity.ObsInfo;

 /**
 * obs_info;(obs_info)表数据库访问层
 * @author : http://www.chiner.pro
 * @date : 2025-6-25
 */
@Mapper
public interface ObsInfoMapper{
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    ObsInfo queryById(Integer id);
    /** 
     * 分页查询指定行数据
     *
     * @param obsInfo 查询条件
     * @return 对象列表
     */
    List<ObsInfo> queryAllByLimit(@Param("entity") ObsInfo obsInfo);
    /** 
     * 统计总行数
     *
     * @param obsInfo 查询条件
     * @return 总行数
     */
    long count(@Param("entity") ObsInfo obsInfo);
    /** 
     * 新增数据
     *
     * @param obsInfo 实例对象
     * @return 影响行数
     */
    int insert(@Param("entity") ObsInfo obsInfo);
    /** 
     * 批量新增数据
     *
     * @param entities List<ObsInfo> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<ObsInfo> entities);
    /** 
     * 批量新增或按主键更新数据
     *
     * @param entities List<ObsInfo> 实例对象列表
     * @return 影响行数
     */
    int insertOrUpdateBatch(@Param("entities") List<ObsInfo> entities);
    /** 
     * 更新数据
     *
     * @param obsInfo 实例对象
     * @return 影响行数
     */
    int update(@Param("entity") ObsInfo obsInfo);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(Integer id);
}