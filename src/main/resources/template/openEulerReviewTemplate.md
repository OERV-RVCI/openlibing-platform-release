## {versionNum} 发布评审详情

- 版本目标: CVE、软件包引入升级和Bugfix修复
- 版本: {branch}
- 评审单创建人: {creatorName}

#### 版本发布负责人

- 版本经理：mdche、zhangtao2020
- 开发人员：mdche、zhangtao2020、caodongxia、yaoxin
- 安全委员会：yanxiaobing2020、mdche、zhangtao2020
- 测试人员：mdche、zhangtao2020、DisNight

### 1.发布范围

#### 1.cve

| cve           | issueId | 评分 | 软件包 | abi变化 | 状态 | 版本状态 | 操作 |
|---------------| -------------| -------------| -------------| -------------| -------------| -------------| -------------|
{cveList}

#### 2.bugfix

| bugfix | issueId | 软件包 | 状态 | 版本状态 | 操作 |
| -------------| -------------| -------------| -------------| -------------| -------------|
{bugfixList}

### 2.测试repo源

| repo_type | repo_url |
| -------------| -------------|
{repoList}

### 3.radiaTest测试

| test_type | test_url |
| -------------| -------------|
{radiaTestList}

### 4.评审
{reviewList}

#### 仲裁人（{mainReviewer}）意见:
{reviewContent}