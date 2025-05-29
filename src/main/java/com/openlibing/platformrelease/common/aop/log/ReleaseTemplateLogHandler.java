package com.openlibing.platformrelease.common.aop.log;


import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldItemsLinkEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateRepoEntity;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.business.mapper.config.ReleaseFieldItemsLinkDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.platformrelease.common.constants.LogOperationAndModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.OPERATION_MODULE_RELEASE_TEMPLATE;

/**
 * Description: 日志切面处理类-模板管理
 *
 * @author lzl
 * @since 2025-04-16 15:41
 */
@Slf4j
@Component
public class ReleaseTemplateLogHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布分组
    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联
    @Resource
    private ReleaseFieldItemsLinkDao releaseFieldItemLinkDao;// 评审项评审模板关联表

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_RELEASE_TEMPLATE, this);
    }

    /**
     * 修改和删除时, 获取旧数据
     *
     * @param operation 具体操作类型
     * @param paramsMap 请求参数字典
     * @return 旧数据Json字符串
     */
    @Override
    protected String getOldData(String operation, Map<String, Object> paramsMap) {
        // 新增发布模板
        if (LogOperationAndModule.ADD_RELEASE_TEMPLATE.equals(operation)) {
            return "";
        }
        // 配置发布模板
        else if (LogOperationAndModule.UPDATE_RELEASE_TEMPLATE.equals(operation)) {
            if (paramsMap.get("dto") instanceof ReleaseTemplateConfigDTO) {
                ReleaseTemplateConfigDTO dto = (ReleaseTemplateConfigDTO) paramsMap.get("dto");
                // 发布模板
                ReleaseTemplateEntity oldTemplate = releaseTemplateDao.selectById(dto.getId());
                // 发布模板仓库关联
                List<ReleaseTemplateRepoEntity> oldTemplateRepoList = releaseTemplateRepoDao.selectList(
                        new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                                .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseTemplateRepoEntity::getTemplateId, dto.getId()));
                // 发布评审项关联
                List<ReleaseFieldItemsLinkEntity> oldFieldItemsLinkList = releaseFieldItemLinkDao.selectList(
                        new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>()
                                .eq(ReleaseFieldItemsLinkEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseFieldItemsLinkEntity::getTemplateId, dto.getId()));

                JSONObject oldDataObject = new JSONObject();
                oldDataObject.put("oldTemplate", oldTemplate);
                oldDataObject.put("oldTemplateRepoList", oldTemplateRepoList);
                oldDataObject.put("oldFieldItemsLinkList", oldFieldItemsLinkList);
                return oldDataObject.toJSONString();
            }
        }
        // 批量删除发布模板
        else if (LogOperationAndModule.DELETE_RELEASE_TEMPLATE.equals(operation)) {
            Object dataListObj = paramsMap.get("idList");
            if (dataListObj instanceof List) {
                List<?> dataListRaw = (List<?>) dataListObj;
                if (!CollectionUtils.isEmpty(dataListRaw) && dataListRaw.get(0) instanceof Integer) {
                    List<Integer> dataList = (List<Integer>) dataListRaw;
                    // 发布模板
                    List<ReleaseTemplateEntity> oldTemplateList = releaseTemplateDao.selectList(
                            new LambdaQueryWrapper<ReleaseTemplateEntity>()
                                    .in(ReleaseTemplateEntity::getId, dataList));
                    // 发布模板仓库关联
                    List<ReleaseTemplateRepoEntity> oldTemplateRepoList = releaseTemplateRepoDao.selectList(
                            new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                                    .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                    .in(ReleaseTemplateRepoEntity::getTemplateId, dataList));
                    // 发布评审项关联
                    List<ReleaseFieldItemsLinkEntity> oldFieldItemsLinkList = releaseFieldItemLinkDao.selectList(
                            new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>()
                                    .eq(ReleaseFieldItemsLinkEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                    .in(ReleaseFieldItemsLinkEntity::getTemplateId, dataList));

                    JSONObject oldDataObject = new JSONObject();
                    oldDataObject.put("oldTemplateList", oldTemplateList);
                    oldDataObject.put("oldTemplateRepoList", oldTemplateRepoList);
                    oldDataObject.put("oldFieldItemsLinkList", oldFieldItemsLinkList);
                    return oldDataObject.toJSONString();
                }
            }
        }
        return "";
    }

    /**
     * 封装日志数据
     * <p>
     * TODO: 使用了函数副作用修改入参引用值, 后续优化
     *
     * @param operation         操作
     * @param oldDataJsonString 旧数据json字符串
     * @param logsDetailVO      审计日志数据对象
     * @param resultMap         切面返回的结果字典
     */
    @Override
    protected void encapsulatingLogsDetailVO(String operation, String oldDataJsonString, LogsDetailVO logsDetailVO,
                                             Map resultMap) {
        String logCode = Objects.toString(logsDetailVO.getLogCode(),
                Integer.toString(ResultStatusConstant.FAIL.getCode()));
        if (!Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
            return;
        }

        // 新增发布模板
        if (LogOperationAndModule.ADD_RELEASE_TEMPLATE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增发布模板";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                // 发布模板
                ReleaseTemplateEntity newTemplate = releaseTemplateDao.selectById(resultMap.get("data").toString());
                // 发布模板仓库关联
                List<ReleaseTemplateRepoEntity> newTemplateRepoList = releaseTemplateRepoDao.selectList(
                        new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                                .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseTemplateRepoEntity::getTemplateId, resultMap.get("data").toString()));
                // 发布评审项关联
                List<ReleaseFieldItemsLinkEntity> oldFieldItemsLinkList = releaseFieldItemLinkDao.selectList(
                        new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>()
                                .eq(ReleaseFieldItemsLinkEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseFieldItemsLinkEntity::getTemplateId, resultMap.get("data").toString()));

                JSONObject newDataObject = new JSONObject();
                newDataObject.put("newTemplate", newTemplate);
                newDataObject.put("newTemplateRepoList", newTemplateRepoList);
                newDataObject.put("oldFieldItemsLinkList", oldFieldItemsLinkList);
                logsDetailVO.setNewData(newDataObject.toJSONString());
            }
        }
        // 配置发布模板
        else if (LogOperationAndModule.UPDATE_RELEASE_TEMPLATE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "配置发布模板";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                // 发布模板
                ReleaseTemplateEntity newTemplate = releaseTemplateDao.selectById(resultMap.get("data").toString());
                // 发布模板仓库关联
                List<ReleaseTemplateRepoEntity> newTemplateRepoList = releaseTemplateRepoDao.selectList(
                        new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                                .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseTemplateRepoEntity::getTemplateId, resultMap.get("data").toString()));
                // 发布评审项关联
                List<ReleaseFieldItemsLinkEntity> oldFieldItemsLinkList = releaseFieldItemLinkDao.selectList(
                        new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>()
                                .eq(ReleaseFieldItemsLinkEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseFieldItemsLinkEntity::getTemplateId, resultMap.get("data").toString()));

                JSONObject newDataObject = new JSONObject();
                newDataObject.put("newTemplate", newTemplate);
                newDataObject.put("newTemplateRepoList", newTemplateRepoList);
                newDataObject.put("oldFieldItemsLinkList", oldFieldItemsLinkList);
                logsDetailVO.setNewData(newDataObject.toJSONString());
            }
        }
        // 批量删除发布模板
        else if (LogOperationAndModule.DELETE_RELEASE_TEMPLATE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "批量删除发布模板";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }
    }

    /**
     * 保存日志
     *
     * @param tableName    表名
     * @param logsDetailVO 日志数据对象
     */
    @Override
    protected void saveLog(String tableName, LogsDetailVO logsDetailVO) {
        int insert = getLogsMapper.insert(logsDetailVO, tableName);
        if (insert != 1) {
            log.info("insert {} log error", tableName);
        }
    }

}
