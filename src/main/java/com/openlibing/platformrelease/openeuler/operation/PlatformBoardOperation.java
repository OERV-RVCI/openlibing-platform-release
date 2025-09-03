package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.CveAndBugfixModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.BugFixesVo;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PlatformBoardOperation {

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    public List<ReviewInfoModel> queryReviewLst(String createTimeStart, String createTimeEnd) {
        Criteria criteria = new Criteria();
        criteria.and("createTime").gte(createTimeStart + " 00:00:00").lte(createTimeEnd + " 23:59:00");
        criteria.and("projectId").is("openeuler");
        criteria.and("deleted").is(0);
        return mongoTemplate.find(new Query().addCriteria(criteria),
                ReviewInfoModel.class,
                PublishReviewCollectionName.REVIEW_ITEMS);
    }

    public Map<String, Long> queryAllCveOrBugfixSumTotals(List<String> reviewIds, String type) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIds);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        criteria.and("type").is(type);

        Query query = new Query(criteria);
        query.fields().include("reviewId");

        List<CveAndBugfixModel> CveAndBugfixModelList = mongoTemplate.find(query, CveAndBugfixModel.class, PublishReviewCollectionName.CVE_AND_BUGFIXES);

        Map<String, Long> sumTotalMap = new HashMap<>();
        for (CveAndBugfixModel cveAndBugfixModel : CveAndBugfixModelList) {
            String reviewId = cveAndBugfixModel.getReviewId();
            sumTotalMap.put(reviewId, sumTotalMap.getOrDefault(reviewId, 0L) + 1);
        }

        return sumTotalMap;
    }

    public long queryCveCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }
    public List<BugFixesVo> queryCveList(Query query) {
        return mongoTemplate.find(query, BugFixesVo.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public Set<String> queryAllCveAndBugfixSigNameSet(List<String> reviewIds) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIds);
        criteria.and("isDelete").is(0);
        criteria.and("type").is("bugfix");
        criteria.and("operations").is("accept");

        Query query = new Query(criteria);
        query.fields().include("sigName");
        List<CveAndBugfixModel> cveAndBugfixModelList = mongoTemplate.find(query, CveAndBugfixModel.class, PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return cveAndBugfixModelList.stream().map(CveAndBugfixModel::getSigName).collect(Collectors.toSet());
    }

    public Map<String, Map<String, Long>> queryAllCveAndBugfixSigNameSum(List<String> reviewIds, Set<String> sigNameSet, Map<String, String> reviewIdToVersionMap) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIds);
        criteria.and("isDelete").is(0);
        criteria.and("type").is("bugfix");
        criteria.and("operations").is("accept");

        // 构建 sigName 的组合条件
        List<Criteria> sigCriteriaList = sigNameSet.stream()
                .map(sigName -> new Criteria("sigName").is(sigName))
                .collect(Collectors.toList());
        Criteria sigCriteria = new Criteria().orOperator(sigCriteriaList.toArray(new Criteria[0]));

        criteria.andOperator(sigCriteria);

        // 查询所有符合条件的数据
        Query query = new Query(criteria);
        List<CveAndBugfixModel> resultList = mongoTemplate.find(query, CveAndBugfixModel.class, PublishReviewCollectionName.CVE_AND_BUGFIXES);

        // 进行分组和汇总
        Map<String, Map<String, Long>> sumMap = new HashMap<>();
        for (CveAndBugfixModel entity : resultList) {
            String sigName = entity.getSigName();
            String reviewId = entity.getReviewId();
            String versionNumSub = reviewIdToVersionMap.get(reviewId); // 从 reviewIdToVersionMap 中获取 versionNumSub
            if (versionNumSub != null) {
                sumMap.computeIfAbsent(sigName, k -> new HashMap<>())
                        .merge(versionNumSub, 1L, Long::sum);
            }
        }

        return sumMap;
    }


}
