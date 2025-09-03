package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.po.ProjectDomainPO;
import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 下拉列表查询
 *
 * @author chentao
 * @since 2021-6-4
 */
@Component
public class SelectionOperation {
    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    public List<ProjectDomainPO> queryAllProjectDomain() {
        // 获取当前所有的区域信息
        Query query = Query.query(new Criteria()).with(Sort.by(Sort.Direction.ASC, "community_num"));
        return mongoTemplate.find(query, ProjectDomainPO.class,
            CommonCollectionName.PROJECT_DOMAIN);
    }
}
