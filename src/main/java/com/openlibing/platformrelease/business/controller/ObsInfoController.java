package com.openlibing.platformrelease.business.controller;

import com.openlibing.common.pojo.response.DataResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.openlibing.platformrelease.business.entity.ObsInfo;
import com.openlibing.platformrelease.business.service.ObsInfoService;

/**
 * obs_info;(obs_info)表控制层
 *
 * @date : 2025-6-25
 */
@RestController
@RequestMapping("/obsInfo")
public class ObsInfoController {
    @Autowired
    private ObsInfoService obsInfoService;

    /**
     * 更新数据
     *
     * @param obsInfo 实例对象
     * @return 实例对象
     */
    @PostMapping(value = "/edit")
    public DataResult edit(@RequestBody ObsInfo obsInfo, @RequestParam(value = "userId") String userId,
                           @RequestParam(value = "userName") String userName) {
        return obsInfoService.update(obsInfo, userName, userId);
    }

    /**
     * 从对象存储下载
     *
     * @param objectKey objectKey
     * @return ResponseEntity
     */
    @GetMapping(value = "/downloadFile")
    @ResponseBody
    public DataResult downloadFile(@NotBlank @RequestParam String objectKey, @NotBlank @RequestParam String bucketName
            , @NotNull @RequestParam Integer projectId, @RequestParam(value = "userId") String userId) {
        return obsInfoService.downloadFile(objectKey, bucketName, projectId, userId);
    }

    /**
     * 获取桶列表
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuket")
    @ResponseBody
    public DataResult queryBuket(@RequestBody ObsInfo obsInfo,@RequestParam(value = "userId") String userId) {
        return obsInfoService.queryBuket(obsInfo,userId);
    }

    /**
     * 获取桶列表
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuketCron")
    @ResponseBody
    public DataResult queryBuketCron() {
        return obsInfoService.queryBuketCron();
    }

    /**
     * 获取桶列表
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuketCronByProjectId")
    @ResponseBody
    public DataResult queryBuketCronByProjectId(@RequestParam(value = "projectId") Integer projectId) {
        return obsInfoService.queryBuketCronByProjectId(projectId);
    }

    /**
     * 获取桶内部信息
     *
     * @return ResponseEntity
     */
    @PostMapping(value = "/queryBuketFileInfo")
    @ResponseBody
    public DataResult queryBuketFileInfo(@RequestBody ObsInfo obsInfo, @RequestParam(value = "userId") String userId,
                                         @RequestParam(value = "userName", required = false) String userName) {
        return obsInfoService.queryBuketFileInfo(obsInfo,userName,userId);
    }
}