package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ReviewFileItemModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewItemModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.service.OpenEulerPublishService;
import com.openlibing.platformrelease.openeuler.service.PublishService;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;
import java.util.Objects;

/**
 * publish thread
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
public class PublishThread implements Runnable {

    private ReviewItemModel reviewItemModel;
    private Query queryCheck;
    private Update update;
    private List<ReviewFileItemModel> files;
    private MongoTemplate mongoTemplate;

    /**
     * OpenEulerPublishThread
     *
     * @param reviewItemModel reviewItemModel
     * @param queryCheck      queryCheck
     * @param update          update
     * @param files           files
     * @param mongoTemplate   mongoTemplate
     */
    public PublishThread(ReviewItemModel reviewItemModel, Query queryCheck, Update update,
                         List<ReviewFileItemModel> files, MongoTemplate mongoTemplate) {
        this.reviewItemModel = reviewItemModel;
        this.queryCheck = queryCheck;
        this.update = update;
        this.files = files;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run() {
        Query configQuery = Query.query(Criteria.where("project_id")
            .is(reviewItemModel.getReviewInfo().getProjectId()));
        PublishConfig config = mongoTemplate.findOne(configQuery, PublishConfig.class,
            PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG);
        if (Objects.nonNull(config)) {
            update.set("sbomResult", "发布中");
            mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_ITEMS);
            PublishService publishService = new OpenEulerPublishService();
            publishService.publishBranch(files, config);
            mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_ITEMS);
        }
    }
}
