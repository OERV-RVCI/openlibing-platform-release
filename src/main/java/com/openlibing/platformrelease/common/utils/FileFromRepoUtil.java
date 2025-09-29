package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.model.FileFromRepoModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.PublishFilePO;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 获取发布文件
 *
 * @author chentao
 * @since 2022/4/26 20:37
 */
@Slf4j
@Component
public class FileFromRepoUtil {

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
     * 爬取网页信息
     *
     * @param url       url
     * @return 文件信息
     */
    public static List<PublishFilePO> getFiles(String url) {
        List<PublishFilePO> files = new ArrayList<>();
        try {
            Document document = Jsoup.connect(url).get();

            // 获取包含文件链接的部分
            Element listElement = document.getElementById("list");
            if (listElement == null) {
                log.error("Failed, could not connect to the file repository");
                return files;
            }

            Elements tableRows = listElement.select("tbody > tr");
            if (tableRows.isEmpty()) {
                log.error("Failed, could not connect to the file repository");
                return files;
            }

            String parentDir = null;
            Pattern pattern = SundryConstantName.REPO_URL_REGEX;
            Matcher matcher = pattern.matcher(url);
            if (matcher.find()) {
                parentDir = matcher.group(1);
            }

            // 遍历表格行，提取文件链接
            for (int i = 1; i < tableRows.size(); i++) {
                PublishFilePO file = new PublishFilePO();
                file.setParentDir(parentDir);
                file.setTargetPath(parentDir);
                Element row = tableRows.get(i);

                Element linkElement = row.selectFirst("a[href]");
                if (linkElement != null) {
                    String name = linkElement.attr("href");
                    file.setName(name);
                    file.setUrl(url+ name);
                }

                Element sizeElement = row.selectFirst("td.size");
                if (sizeElement != null) {
                    file.setSize(sizeElement.text());
                }
                files.add(file);
            }
            return files;
        } catch (IOException e) {
            log.error("Failed, could not connect to the file repository: {}", e.getMessage());
            return files;
        } catch (Exception e) {
            log.error("error occurred: {}", e.getMessage());
            return files;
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
     * 爬取网页信息 - 获取文件名
     *
     * @param url       url
     * @return 文件信息
     */
    public static List<String> getFilesByUrl(String url) {
        return getFileUrls(url, false);
    }

    /**
     * 爬取网页信息 - 获取全路径
     *
     * @param url       url
     * @return 文件信息
     */
    public static List<String> getFilesUrlByUrl(String url) {
        return getFileUrls(url, true);
    }

    private static List<String> getFileUrls(String url, boolean appendBaseUrl) {
        List<String> fileUrls = new ArrayList<>();
        try {
            Document document = Jsoup.connect(url).get();

            // 获取包含文件链接的部分
            Element listElement = document.getElementById("list");
            if (listElement == null) {
                log.error("Parsing failed, could not connect to the file repository");
                return fileUrls;
            }

            Elements tableRows = listElement.select("tbody > tr");
            if (tableRows.isEmpty()) {
                log.error("Parsing failed, could not connect to the file repository");
                return fileUrls;
            }

            // 遍历表格行，提取文件链接
            for (int i = 1; i < tableRows.size(); i++) {
                Element row = tableRows.get(i);
                Element linkElement = row.selectFirst("a[href]");

                if (linkElement != null) {
                    String fileUrl = appendBaseUrl ? url + linkElement.attr("href") : linkElement.attr("href");
                    fileUrls.add(fileUrl);
                }
            }
            return fileUrls;
        } catch (IOException e) {
            log.error("Parsing failed, could not connect to the file repository: {}", e.getMessage());
            return fileUrls;
        } catch (Exception e) {
            log.error("An error occurred: {}", e.getMessage());
            return fileUrls;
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