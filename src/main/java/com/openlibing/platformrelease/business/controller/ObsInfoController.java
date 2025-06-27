package com.openlibing.platformrelease.business.controller;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.common.page.BasePageReqVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.openlibing.platformrelease.business.entity.ObsInfo;
import com.openlibing.platformrelease.business.service.ObsInfoService;

/**
 * obs_info;(obs_info)表控制层
 *
 * @author : http://www.chiner.pro
 * @date : 2025-6-25
 */
@RestController
@RequestMapping("/obsInfo")
public class ObsInfoController {
    @Autowired
    private ObsInfoService obsInfoService;

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    @GetMapping("{id}")
    public ResponseEntity<ObsInfo> queryById(Integer id) {
        return ResponseEntity.ok(obsInfoService.queryById(id));
    }

    /**
     * 新增数据
     *
     * @param obsInfo 实例对象
     * @return 实例对象
     */
    @PostMapping
    public ResponseEntity<ObsInfo> add(ObsInfo obsInfo) {
        return ResponseEntity.ok(obsInfoService.insert(obsInfo));
    }

    /**
     * 更新数据
     *
     * @param obsInfo 实例对象
     * @return 实例对象
     */
    @PostMapping(value = "/edit")
    public DataResult edit(@RequestBody ObsInfo obsInfo, @RequestParam(value = "userId") String userId,
                           @RequestParam(value = "userName") String userName) {
        return obsInfoService.update(obsInfo,userName,userId);
    }

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @DeleteMapping
    public ResponseEntity<Boolean> deleteById(Integer id) {
        return ResponseEntity.ok(obsInfoService.deleteById(id));
    }


    /**
     * 从对象存储下载
     *
     * @param objectKey objectKey
     * @param response  response
     * @return ResponseEntity
     */
    @GetMapping(value = "/downloadFile")
    @ResponseBody
    public DataResult downloadFile(@RequestParam(required = true) String objectKey, @RequestParam(required = true) String bucketName, @RequestParam(required = true) int projectId, HttpServletResponse response) {
        return obsInfoService.downloadFile(objectKey, bucketName, projectId, response);
    }

    /**
     * 获取桶列表
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuket")
    @ResponseBody
    public DataResult queryBuket(@RequestBody ObsInfo obsInfo) {
        return obsInfoService.queryBuket(obsInfo);
    }

    /**
     * 获取桶列表
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuket1")
    @ResponseBody
    public DataResult queryBuket1() {
        return obsInfoService.queryBuket1();
    }

    /**
     * 获取桶内部信息
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuketFileInfo")
    @ResponseBody
    public DataResult queryBuketFileInfo(@RequestBody ObsInfo obsInfo) {
        return obsInfoService.queryBuketFileInfo(obsInfo);
    }
}