package com.openlibing.platformrelease.openeuler.service;

import com.google.gson.Gson;
import com.openlibing.platformrelease.common.utils.FileFromRepoUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.entity.model.FileFromRepoModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewFileItemModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.PublishFilePO;
import com.openlibing.platformrelease.openeuler.entity.po.PublishPO;
import com.openlibing.platformrelease.openeuler.entity.po.RepoIndex;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OpenEulerPublishService
 *
 * @Author xiongfengbo
 * @since 2022/06/11
 */
@Component
public class OpenEulerPublishService implements PublishService {

    @Value("${platform.release.verification.service.token}")
    private String verificationToken;

    /**
     * repo base path
     */
    public static final String REPO_OPENEULER_ORG = "repo.openeuler.org/";

    /**
     * repo base path
     */
    public static final String REPO_OPENEULER = "/repo/openeuler/";

    /**
     * update mirror path
     */
    public static final String EPOL_UPDATE = "/EPOL/update/";

    /**
     * EPOL main path
     */
    public static final String EPOL_MAIN = "/main";

    /**
     * packages path
     */
    public static final String PACKAGES = "/Packages";

    /**
     * common mirror update path
     */
    public static final String UPDATE = "/update";

    /**
     * main
     */
    public static final String MAIN = "main";

    /**
     * EPOL
     */
    public static final String EPOL = "EPOL";

    /**
     * multi_version
     */
    public static final String MULTI_VERSION = "multi_version";

    public static final String[] ARCH_LIST = {"aarch64", "x86_64", "source"};

    /**
     * LOGGER
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(OpenEulerPublishService.class);

    /**
     * publish branch
     *
     * @param files  files
     * @param config config
     * @return result
     */
    @Override
    public String publishBranch(List<ReviewFileItemModel> files, PublishConfig config) {
        PublishPO result = getPublish(files, config);
        String json = new Gson().toJson(result);
        Map<String, String> headerMap = new HashMap<>(1);
        headerMap.put("accessToken", SecurityManagerUtil.decrypt(verificationToken));
        Response response = HttpRequestUtil.sendPost(config.getPublishService(), json, headerMap);
        String string;
        try {
            string = response.body().string();
        } catch (IOException e) {
            return e.getMessage();
        }
        return string;
    }

    /**
     * 获取要发布的文件清单
     *
     * @param files files
     * @param config config
     * @return 发布对象
     */
    @Override
    public PublishPO getPublish(List<ReviewFileItemModel> files, PublishConfig config) {
        PublishPO result = getCommonPublish(config);
        result.setPublishId(files.get(0).getReviewId());
        result.setRemoteRepoIp(config.getRemoteIp());
        for (ReviewFileItemModel file : files) {
            publishHandle(file, result, config);
        }
        return result;
    }

    private void publishHandle(ReviewFileItemModel fileFromRepoModel, PublishPO result, PublishConfig config) {
        if (fileFromRepoModel.getFileName().endsWith(URL_SPLIT)) {
            fileFromRepoModel.setFileName(
                    fileFromRepoModel.getFileName().substring(0, fileFromRepoModel.getFileName().length() - 1));
        }
        String publishPath = fileFromRepoModel.getParentDir() + URL_SPLIT + fileFromRepoModel.getFileName().trim();
        String temp = publishPath.substring(publishPath.indexOf(REPO_OPENEULER_ORG) + 19);
        String branch = temp.substring(0, temp.indexOf(URL_SPLIT));
        String last = temp.substring(branch.length() + 1);
        if (last.startsWith(EPOL)) {
            if (last.contains(EPOL_MAIN)) {
                String targetBasePath = REPO_OPENEULER + branch + EPOL_UPDATE + MAIN;
                putFiles(result, publishPath, targetBasePath, config);
            } else if (last.contains(MULTI_VERSION)) {
                String targetBasePath =
                        REPO_OPENEULER + branch + EPOL_UPDATE + last.substring(last.indexOf(MULTI_VERSION));
                putFiles(result, publishPath, targetBasePath, config);
            } else {
                String targetBasePath = REPO_OPENEULER + branch + EPOL_UPDATE;
                putFiles(result, publishPath, targetBasePath, config);
            }
        } else if (last.startsWith(UPDATE + SundryConstantName.UNDERLINE_TAG) && last.lastIndexOf(URL_SPLIT) == 0) {
            String targetBasePath = REPO_OPENEULER + branch + UPDATE;
            putFiles(result, publishPath, targetBasePath, config);
        } else {
            LOGGER.info("{} {} not match publish.", fileFromRepoModel.getParentDir(), fileFromRepoModel.getFileName());
        }
    }

    private Map<String, List<FileFromRepoModel>> queryFiles(String publishPath, PublishConfig config) {
        Map<String, List<FileFromRepoModel>> map = new HashMap<>((int) (ARCH_LIST.length/0.75 +1));
        for (String arch : ARCH_LIST) {
            FileFromRepoModel path = new FileFromRepoModel();
            path.setParentDir(publishPath + URL_SPLIT + arch + URL_SPLIT);
            path.setName("Packages");
            List<FileFromRepoModel> files = FileFromRepoUtil.getFiles(path, config.getProjectId());
            map.put(arch, files);
        }
        return map;
    }

    private void putFiles(PublishPO result,String publishPath, String targetBasePath, PublishConfig config) {
        Map<String, List<FileFromRepoModel>> filesMap = queryFiles(publishPath, config);
        for (String arch : ARCH_LIST) {
            List<PublishFilePO> targetFiles = getPublishFiles(targetBasePath, arch, filesMap.get(arch), config);
            if (!CollectionUtils.isEmpty(targetFiles)) {
                result.getFiles().addAll(targetFiles);
                RepoIndex repoIndex = new RepoIndex();
                repoIndex.setIndexType("createrepo");
                if (targetBasePath.endsWith("/")) {
                    repoIndex.setRepoPath(targetBasePath + arch);
                } else {
                    repoIndex.setRepoPath(targetBasePath + "/" + arch);
                }
                result.getRepoIndexList().add(repoIndex);
            }
        }
    }

    private List<PublishFilePO> getPublishFiles(String targetBasePath, String arch, List<FileFromRepoModel> files
        , PublishConfig config) {
        List<PublishFilePO> targetFiles = new ArrayList<>();
        for (FileFromRepoModel file : files) {
            String size = file.getSize();
            if (!StringUtils.isEmpty(size) && !"-".equals(size)) {
                PublishFilePO targetFile = new PublishFilePO();
                targetFile.setName(file.getName());
                targetFile.setTargetPath(targetBasePath + URL_SPLIT + arch + PACKAGES);
                targetFile.setSize(file.getSize());
                targetFile.setParentDir(file.getParentDir());
                if (file.getName().endsWith(SundryConstantName.RPM_TAG)) {
                    targetFile.setVerifyType("rpm");
                }
                targetFile.setUrl(config.getRepoUrl() + file.getParentDir() + URL_SPLIT + file.getName());
                targetFiles.add(targetFile);
            }
        }
        return targetFiles;
    }
}
