package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.model.FileFromRepoModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 获取发布文件
 *
 * @author chentao
 * @since 2022/4/26 20:37
 */
@Slf4j
@Component
public class FileFromRepoUtil {
    private static final String URL_SPLIT = "/";

    private static FileFromRepoUtil fileFromRepoUtil;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    @PostConstruct
    public void init() {
        fileFromRepoUtil = this;
        fileFromRepoUtil.mongoTemplate = this.mongoTemplate;
    }

    /**
     * getDeepFiles
     *
     * @param dir       dir
     * @param projectId projectId
     * @param files     files
     */
    public static void getDeepFiles(FileFromRepoModel dir, String projectId, List<FileFromRepoModel> files) {
        String size = dir.getSize();
        if (!StringUtils.isEmpty(size) && !SundryConstantName.MIDDLE_LINE_TAG.equals(size)) {
            files.add(dir);
        } else {
            List<FileFromRepoModel> children = getFiles(dir, projectId);
            for (FileFromRepoModel child : children) {
                getDeepFiles(child, projectId, files);
            }
        }
    }

    /**
     * 查询发布文件信息
     *
     * @param dir       查询信息
     * @param projectId projectId
     * @return 文件信息
     */
    public static List<FileFromRepoModel> getFiles(FileFromRepoModel dir, String projectId) {
        String baseUrl = getBaseUrl(projectId);
        if (dir == null) {
            return Collections.emptyList();
        }
        String size = dir.getSize();
        if (!StringUtils.isEmpty(size) && !SundryConstantName.MIDDLE_LINE_TAG.equals(size)) {
            return Collections.emptyList();
        }
        Document document = null;
        try {
            List<FileFromRepoModel> ret = new ArrayList<>();
            document = Jsoup.connect(baseUrl + dir.getParentDir() + dir.getName()).get();
            Elements elementsByTag = document.getElementById("list").getElementsByTag("tbody");
            Element element = elementsByTag.get(0);
            Elements elements = element.getElementsByTag("tr");
            int init = 1;
            if (baseUrl.equals(baseUrl + dir.getParentDir() + dir.getName())) {
                // 根路径，不需要过滤 Parent directory
                init = 0;
            }
            for (int i = init; i < elements.size(); i++) {
                FileFromRepoModel file = new FileFromRepoModel();
                file.setName(elements.get(i).child(0)
                        .getElementsByTag("a").get(0).attributes().get("href"));
                file.setSize(elements.get(i).child(1).text());
                file.setDate(elements.get(i).child(2).text());
                file.setParentDir(dir.getParentDir() + dir.getName());
                ret.add(file);

            }
            return ret;
        } catch (UnknownHostException e) {
            List<FileFromRepoModel> ret = new ArrayList<>();
            FileFromRepoModel file = new FileFromRepoModel();
            file.setErrorLog("解析失败,连接发布件仓库失败：" + e.getMessage());
            ret.add(file);
            return ret;
        } catch (IOException e) {
            List<FileFromRepoModel> ret = new ArrayList<>();
            FileFromRepoModel file = new FileFromRepoModel();
            file.setErrorLog("解析失败,连接发布件仓库发生异常。");
            ret.add(file);
            return ret;
        }
    }

    /**
     * 爬取网页信息 - 根据url
     *
     * @param url       url
     * @param projectId projectId
     * @return 文件信息
     */
    public static List<String> getFilesByUrl(String url, String projectId) {
        List<String> ret = new ArrayList<>();
        try {
            Document document = Jsoup.connect(url).get();
            Elements elementsByTag = Objects.requireNonNull(document.getElementById("list")).getElementsByTag("tbody");
            Element element = elementsByTag.get(0);
            Elements elements = element.getElementsByTag("tr");
            int init = 1;
            for (int i = init; i < elements.size(); i++) {
                ret.add(elements.get(i).child(0)
                        .getElementsByTag("a").get(0).attributes().get("href"));
            }
            return ret;
        } catch (Exception e) {
            ret.add("解析失败,连接发布件仓库失败：" + e.getMessage());
            return ret;
        }
    }

    private static String getBaseUrl(String projectId) {
        String baseUrl = "";
        Query query = new Query(Criteria.where("projectId").is(projectId));
        PublishConfig config = fileFromRepoUtil.mongoTemplate
            .findOne(query, PublishConfig.class, PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG);
        if (config != null) {
            baseUrl = config.getRepoUrl();
        }
        return baseUrl;
    }
}