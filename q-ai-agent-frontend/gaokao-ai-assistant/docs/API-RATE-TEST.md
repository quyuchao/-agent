# 高考志愿AI助手 - 测试录取率功能 API 接口文档

> 本文档为高考志愿AI助手前端与后端Java服务的接口规范，供后端开发人员参考实现。

---

## 📌 接口概述

### 基础信息
- **基础URL**: `http://api.gaokao-ai.com/v1`（开发环境：`http://localhost:8080/v1`）
- **数据格式**: JSON
- **字符编码**: UTF-8
- **认证方式**: Bearer Token（在请求头中携带）

### 通用请求头
```http
Content-Type: application/json
Authorization: Bearer {token}
```

### 通用响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

---

## 🎯 接口列表

### 1. 提交录取率测试（核心接口）

**接口描述**: 根据用户输入的考试信息，智能匹配并返回推荐院校列表

**请求路径**: `POST /api/v1/rate/submit`

**请求示例**:
```json
{
  "year": 2024,
  "province": "北京",
  "subjectFirst": "physics",
  "subjectSecond": ["chemistry", "biology"],
  "score": 680,
  "area": "outside",
  "selectedProvinces": ["上海", "浙江", "江苏"],
  "selectedCities": ["上海", "杭州", "南京", "苏州"],
  "specialRequirements": ["一线城市", "沿海城市"],
  "schoolLevels": ["985工程", "211工程", "双一流"],
  "schoolTypes": ["综合类", "理工类"],
  "majorDirections": ["计算机", "电子信息", "人工智能"]
}
```

**请求参数说明**:

| 参数名 | 类型 | 必填 | 说明 | 示例 |
|--------|------|------|------|------|
| year | Integer | ✅ | 高考年份 | 2024 |
| province | String | ✅ | 高考省份 | "北京" |
| subjectFirst | String | ✅ | 首选科目 | "physics"(物理), "history"(历史), "liberal"(文科), "science"(理科) |
| subjectSecond | String[] | ❌ | 次选科目数组 | ["chemistry", "biology"] |
| score | Integer | ✅ | 高考分数（0-750） | 680 |
| area | String | ❌ | 意向区域：province(本省)/outside(外省)/all(全国) | "outside" |
| selectedProvinces | String[] | ❌ | 选择的省份（area=outside时必填） | ["上海", "浙江"] |
| selectedCities | String[] | ❌ | 选择的城市 | ["上海", "杭州"] |
| specialRequirements | String[] | ❌ | 特殊要求 | ["一线城市", "沿海城市"] |
| schoolLevels | String[] | ❌ | 院校层次 | ["985工程", "211工程"] |
| schoolTypes | String[] | ❌ | 院校类型 | ["综合类", "理工类"] |
| majorDirections | String[] | ❌ | 专业方向 | ["计算机", "人工智能"] |

**次选科目枚举**:
- `chemistry` - 化学
- `biology` - 生物
- `geography` - 地理
- `politics` - 政治

**特殊要求枚举**:
- `一线城市` - 北京、上海、广州、深圳
- `新一线城市` - 成都、杭州、重庆、西安、苏州等
- `沿海城市` - 天津、青岛、宁波、厦门、大连等
- `省会城市` - 各省省会
- `直辖市` - 北京、上海、天津、重庆

**院校层次枚举**:
- `985工程`
- `211工程`
- `双一流`
- `普通本科`
- `重点本科`

**院校类型枚举**:
- `综合类`
- `理工类`
- `师范类`
- `医学类`
- `农林类`
- `财经类`
- `语言类`
- `政法类`

**专业方向枚举**:
- `计算机`
- `电子信息`
- `机械工程`
- `金融学`
- `临床医学`
- `师范教育`
- `人工智能`
- `自动化`
- `土木工程`
- `化工与制药`
- `数学`
- `物理学`
- `化学`
- `生物科学`
- `经济学`
- `管理学`
- `法学`
- `新闻传播`

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalCount": 128,
    "statistics": {
      "rushCount": 26,
      "safeCount": 64,
      "stableCount": 38
    },
    "schools": [
      {
        "id": 1,
        "name": "清华大学",
        "province": "北京",
        "city": "北京市",
        "type": "rush",
        "tags": ["985", "211", "双一流"],
        "typeName": "综合类",
        "probability": 35,
        "lastYearScore": 705,
        "lastYearRank": 100,
        "scoreDiff": -25,
        "majors": ["计算机科学与技术", "人工智能", "电子信息"]
      }
    ]
  }
}
```

**响应参数说明**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| totalCount | Integer | 推荐的院校总数 |
| statistics | Object | 统计信息 |
| statistics.rushCount | Integer | 冲刺型院校数量 |
| statistics.safeCount | Integer | 稳妥型院校数量 |
| statistics.stableCount | Integer | 保底型院校数量 |
| schools | Array | 院校列表 |
| schools[].id | Long | 院校ID |
| schools[].name | String | 院校名称 |
| schools[].province | String | 所在省份 |
| schools[].city | String | 所在城市 |
| schools[].type | String | 推荐类型：rush(冲刺)/safe(稳妥)/stable(保底) |
| schools[].tags | String[] | 院校标签 |
| schools[].typeName | String | 院校类型名称 |
| schools[].probability | Integer | 录取概率（0-100） |
| schools[].lastYearScore | Integer | 去年录取分数线 |
| schools[].lastYearRank | Integer | 去年最低录取位次 |
| schools[].scoreDiff | Integer | 分数差值（用户分数 - 录取线） |
| schools[].majors | String[] | 特色专业列表 |

---

### 2. 获取院校详情

**接口描述**: 获取单个院校的详细信息

**请求路径**: `GET /api/v1/school/{id}`

**路径参数**:
- `id` - 院校ID（Long）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "清华大学",
    "logo": "https://xxx.com/logo.png",
    "province": "北京",
    "city": "北京市",
    "typeName": "综合类",
    "level": ["985", "211", "双一流"],
    "foundedYear": 1911,
    "website": "https://www.tsinghua.edu.cn",
    "description": "清华大学是中国著名高等学府...",
    "enrollmentCount": 3800,
    "tuition": "5000-10000元/年",
    "宿舍": "4人间",
    "features": ["师资力量雄厚", "科研实力强大", "就业前景广阔"],
    "majors": [
      {
        "name": "计算机科学与技术",
        "code": "081201",
        "category": "工科",
        "enrollmentScore": 705,
        "employmentRate": 98
      }
    ],
    "historicalScores": [
      {"year": 2023, "score": 705, "rank": 100},
      {"year": 2022, "score": 698, "rank": 120},
      {"year": 2021, "score": 693, "rank": 150}
    ]
  }
}
```

---

### 3. 收藏/取消收藏院校

**接口描述**: 收藏或取消收藏指定院校

**请求路径**: `POST /api/v1/school/{id}/collect`

**路径参数**:
- `id` - 院校ID（Long）

**请求示例**:
```json
{
  "collected": true
}
```

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| collected | Boolean | ✅ | true-收藏，false-取消收藏 |

**响应示例**:
```json
{
  "code": 200,
  "message": "收藏成功"
}
```

---

### 4. 获取收藏列表

**接口描述**: 获取用户收藏的院校列表

**请求路径**: `GET /api/v1/user/collections`

**查询参数**:
- `page` - 页码（默认：0）
- `size` - 每页数量（默认：10）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [...],
    "totalElements": 12,
    "totalPages": 2,
    "currentPage": 0
  }
}
```

---

### 5. 获取历年分数线

**接口描述**: 获取指定院校的历年录取分数线

**请求路径**: `GET /api/v1/school/{id}/scores`

**路径参数**:
- `id` - 院校ID（Long）

**查询参数**:
- `subjectType` - 科类（physics/history/liberal/science）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "schoolName": "清华大学",
    "scores": [
      {"year": 2024, "score": 708, "rank": 95, "batch": "本科一批"},
      {"year": 2023, "score": 705, "rank": 100, "batch": "本科一批"},
      {"year": 2022, "score": 698, "rank": 120, "batch": "本科一批"}
    ]
  }
}
```

---

### 6. 获取省份列表

**接口描述**: 获取所有可选择的省份列表

**请求路径**: `GET /api/v1/dict/provinces`

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"code": "BJ", "name": "北京", "pinyin": "beijing"},
    {"code": "TJ", "name": "天津", "pinyin": "tianjin"}
  ]
}
```

---

### 7. 获取城市列表

**接口描述**: 根据省份获取城市列表

**请求路径**: `GET /api/v1/dict/cities`

**查询参数**:
- `province` - 省份名称

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"code": "310000", "name": "上海"},
    {"code": "310100", "name": "黄浦区"},
    {"code": "310100", "name": "徐汇区"}
  ]
}
```

---

## 📊 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（token无效或过期） |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 🔄 业务流程

### 测试录取率完整流程

```
用户录入信息 → 提交测试请求 → 后端计算录取概率 → 返回推荐列表 → 用户查看详情/收藏/对比
```

1. **用户录入信息**（Step1-3）
   - 填写基础信息（年份、省份、科目、分数）
   - 选择地域意向
   - 设置偏好

2. **提交测试**（POST /api/v1/rate/submit）
   - 前端将表单数据发送到后端
   - 后端根据算法计算录取概率

3. **后端计算逻辑**
   - 根据省份、年份、科目获取位次
   - 查询历年录取数据
   - 按地域、偏好筛选院校
   - 计算每所院校的录取概率
   - 分类：冲刺（20-40%）/稳妥（60-90%）/保底（95%+）
   - 按概率排序返回

4. **展示结果**
   - 显示统计卡片（冲刺/稳妥/保底数量）
   - 展示院校卡片列表
   - 支持筛选和排序

5. **后续操作**
   - 查看院校详情
   - 收藏院校
   - 加入对比

---

## 💾 数据存储说明

### 建议的数据库表结构

#### 1. 院校基础信息表 (school)
```sql
CREATE TABLE school (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    type_name VARCHAR(50),
    level VARCHAR(100),
    logo_url VARCHAR(255),
    description TEXT,
    tuition VARCHAR(50),
    dormitory VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### 2. 院校历年录取分数字 (school_score)
```sql
CREATE TABLE school_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    school_id BIGINT NOT NULL,
    year INT NOT NULL,
    subject_type VARCHAR(20),
    batch VARCHAR(50),
    min_score INT,
    max_score INT,
    avg_score INT,
    min_rank INT,
    FOREIGN KEY (school_id) REFERENCES school(id)
);
```

#### 3. 院校专业表 (school_major)
```sql
CREATE TABLE school_major (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    school_id BIGINT NOT NULL,
    major_name VARCHAR(100),
    major_code VARCHAR(20),
    category VARCHAR(50),
    enrollment_score INT,
    employment_rate DECIMAL(5,2),
    FOREIGN KEY (school_id) REFERENCES school(id)
);
```

#### 4. 用户收藏表 (user_collection)
```sql
CREATE TABLE user_collection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    school_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY (user_id, school_id)
);
```

---

## ⚙️ 智能推荐算法建议

### 1. 分数转位次
```java
// 根据省份年份科目，获取分数对应的位次
public Integer scoreToRank(Integer score, String province, Integer year, String subjectType) {
    // 查询当年的一分一段表
    // 返回该分数对应的位次
}
```

### 2. 录取概率计算
```java
public Integer calculateProbability(Integer userRank, Integer schoolMinRank) {
    // 计算位次差值
    Integer rankDiff = schoolMinRank - userRank;
    
    // 根据差值计算概率
    if (rankDiff > 5000) return 95;  // 非常稳
    else if (rankDiff > 2000) return 85;
    else if (rankDiff > 500) return 75;
    else if (rankDiff > 0) return 65;
    else if (rankDiff > -500) return 50;  // 稳妥
    else if (rankDiff > -1000) return 35;  // 冲刺
    else return 20;  // 较高风险
}
```

### 3. 推荐分类
```java
public String classifyType(Integer probability) {
    if (probability >= 95) return "stable";      // 保底
    else if (probability >= 60) return "safe";   // 稳妥
    else return "rush";                          // 冲刺
}
```

---

## 📝 备注

1. **数据来源**: 建议从各省教育考试院获取官方数据
2. **数据更新**: 录取分数线数据建议在每年高考后及时更新
3. **算法优化**: 实际生产中需要考虑更多因素，如招生计划变化、试题难度等
4. **缓存策略**: 建议对院校基础信息、历年分数进行Redis缓存，提高查询性能
5. **接口限流**: 建议对核心接口进行限流，防止恶意请求

---

## 📞 联系方式

如有问题，请联系：
- 技术支持邮箱：tech@gaokao-ai.com
- 技术交流群：123456789

---

**文档版本**: v1.0  
**最后更新**: 2024-05-13  
**维护人员**: 前端开发组
