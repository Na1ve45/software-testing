# Health Monitor 项目测试文档

## 1. 测试需求分析

### 1.1 项目概述
Health Monitor 是一个全栈健康监测系统，旨在帮助用户追踪每日饮食摄入、运动消耗、体重变化，并提供基于 AI 的食物热量估算功能。系统采用前后端分离架构，后端基于 Spring Boot，前端基于 Vue 3。

### 1.2 功能需求
- **用户模块**：注册、登录、个人信息管理。
- **饮食管理**：基础食物库维护（CRUD）、每日进食记录。
- **运动管理**：运动类型维护（CRUD）、每日运动记录。
- **日志统计**：每日摄入与消耗汇总、最近7天健康趋势统计。
- **AI 助手**：通过上传食物图片自动估算热量。
- **体重追踪**：记录并展示体重变化历史。

### 1.3 非功能需求
- **安全性**：基于 Token 的身份验证，保护用户隐私数据。
- **性能**：核心接口响应时间应在合理范围内。
- **易用性**：前端界面直观，操作便捷。

---

## 2. 测试计划

### 2.1 测试目标
确保 Health Monitor 系统各功能模块运行正常，数据计算准确，且具备一定的抗压能力和安全性。

### 2.2 测试范围
- **后端接口测试**：验证 API 的正确性、异常处理及数据持久化。
- **前端 UI 测试**：验证页面跳转、表单校验、数据展示。
- **性能测试**：关键接口的并发处理能力。
- **安全测试**：身份认证安全性、接口越权访问等。

### 2.3 测试环境
- **操作系统**：Windows / Linux
- **开发语言**：Java 17, JavaScript (Vue 3)
- **数据库**：H2 (开发/测试)
- **工具**：JUnit 5, MockMvc, Postman / JMeter

---

## 3. 测试用例设计

### 3.1 用户模块 (Auth)
| 用例编号 | 功能模块 | 测试场景 | 预期结果 |
| :--- | :--- | :--- | :--- |
| TC-AUTH-01 | 注册 | 输入有效的用户名、密码和个人信息 | 注册成功，跳转登录或自动登录 |
| TC-AUTH-02 | 注册 | 使用已存在的用户名注册 | 提示用户名已存在 |
| TC-AUTH-03 | 登录 | 输入正确的用户名和密码 | 登录成功，获取 Token 并进入仪表盘 |
| TC-AUTH-04 | 登录 | 输入错误的密码 | 登录失败，提示密码错误 |

### 3.2 食物管理模块 (Food)
| 用例编号 | 功能模块 | 测试场景 | 预期结果 |
| :--- | :--- | :--- | :--- |
| TC-FOOD-01 | 食物列表 | 获取所有基础食物数据 | 返回食物列表，数据准确 |
| TC-FOOD-02 | 新增食物 | 输入合法的食物名称、单位和热量 | 食物添加成功，列表更新 |
| TC-FOOD-03 | 修改食物 | 修改现有食物的热量信息 | 修改成功，再次查询显示新数据 |
| TC-FOOD-04 | 删除食物 | 删除一个不再需要的食物 | 删除成功，列表不再显示该项 |

### 3.3 每日日志模块 (Daily Log)
| 用例编号 | 功能模块 | 测试场景 | 预期结果 |
| :--- | :--- | :--- | :--- |
| TC-LOG-01 | 进食记录 | 记录一次午餐摄入 | 成功保存，当日摄入总量自动累加 |
| TC-LOG-02 | 运动记录 | 记录一次 30 分钟跑步 | 成功保存，当日消耗总量自动累加 |
| TC-LOG-03 | 汇总查询 | 查询指定日期的健康汇总 | 正确显示该日期的热量缺口及详情 |

### 3.4 AI 助手模块 (AI)
| 用例编号 | 功能模块 | 测试场景 | 预期结果 |
| :--- | :--- | :--- | :--- |
| TC-AI-01 | 热量估算 | 上传一张食物图片 | 系统返回估算的食物名称及热量值 |

---

## 4. 测试开发脚本

### 4.1 单元与集成测试 (JUnit 5 + MockMvc)
我们使用 Spring Boot 自带的测试框架进行后端接口测试。

#### 4.1.1 用户认证测试 (`AuthControllerTest`)
验证用户注册与登录流程，确保 Token 生成正确。
[AuthControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/AuthControllerTest.java)

#### 4.1.2 食物管理测试 (`FoodItemControllerTest`)
验证食物的 CRUD 操作，包含身份认证流程。
[FoodItemControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/FoodItemControllerTest.java)

#### 4.1.3 每日日志测试 (`DailyLogControllerTest`)
验证进食记录、运动记录的添加以及每日汇总数据的计算准确性。
[DailyLogControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/DailyLogControllerTest.java)

#### 4.1.4 运动类型测试 (`ExerciseTypeControllerTest`)
验证运动类型的增删改查功能。
[ExerciseTypeControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/ExerciseTypeControllerTest.java)

#### 4.1.5 认证服务单元测试 (`AuthServiceTest`)
使用 Mockito 模拟数据库操作，验证业务层的注册和登录逻辑。
[AuthServiceTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/service/AuthServiceTest.java)

#### 4.1.6 体重管理测试 (`WeightControllerTest`)
验证体重的记录、更新及按日期查询功能。
[WeightControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/WeightControllerTest.java)

#### 4.1.7 用户个人资料测试 (`ProfileControllerTest`)
验证获取个人信息、修改目标热量及当前体重的接口功能。
[ProfileControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/ProfileControllerTest.java)

#### 4.1.8 统计分析测试 (`StatsControllerTest`)
验证获取最近 7 天健康统计数据（摄入、消耗、体重趋势）的接口。
[StatsControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/StatsControllerTest.java)

#### 4.1.9 AI 识别模拟测试 (`AIControllerTest`)
验证图片上传后的模拟热量估算返回逻辑。
[AIControllerTest.java](file:///d:/%E6%96%87%E6%A1%A3/%E5%A4%A7%E5%AD%A6%E7%9B%B8%E5%85%B3/%E8%BD%AF%E6%B5%8B/%E6%9C%9F%E6%9C%AB/src/test/java/com/backmore/healthmonitor/web/AIControllerTest.java)

### 4.2 执行测试
在项目根目录下运行以下命令：
```bash
mvn test
```

---

## 5. 性能测试

### 5.1 测试目标
验证系统在多并发场景下的稳定性，特别是涉及复杂计算或外部调用的接口。

### 5.2 关键性能指标 (KPI)
- **并发用户数**：支持 100+ 并发用户。
- **平均响应时间**：
    - 基础 CRUD 接口 < 200ms
    - 统计报表接口 < 500ms
    - AI 热量估算接口 < 2s (依赖外部模型)
- **吞吐量 (TPS)**：目标 50 TPS。

### 5.3 性能测试场景分析
- **场景 A：日常高频记录**
    - 模拟 50 名用户同时记录午餐摄入，观察数据库写入延迟。
- **场景 B：AI 突发调用**
    - 模拟 10 名用户并发上传图片，观察服务器内存占用及响应是否超时。

---

## 6. 安全测试

### 6.1 身份验证与授权
- **测试发现**：系统通过 `TokenAuthInterceptor` 实现了强制鉴权。非注册路径的所有接口在未携带有效 `Bearer Token` 时均返回 `401 Unauthorized`。
- **改进建议**：目前 Token 存储在 `UserSession` 表中，建议增加过期机制（TTL）。

### 6.2 数据隐私
- **测试点**：越权访问测试。
- **结果分析**：系统在 `RequestUserHolder` 中存储当前用户 ID，并在 `Repository` 查询时应根据此 ID 过滤数据。需确保用户无法通过修改 URL 中的 ID 查看到他人的记录。

### 6.3 常见漏洞预防
- **SQL 注入**：系统使用 Spring Data JPA，默认采用预编译语句，有效预防了 SQL 注入。
- **XSS 攻击**：前端使用 Vue 3，默认对数据绑定进行转义，能防止大部分反射型 XSS。

---

## 7. 测试总结与建议

### 7.1 测试结论
Health Monitor 项目核心功能（注册、登录、食物管理）已通过自动化集成测试验证。系统具备基本的身份认证机制，代码结构清晰，易于扩展。

### 7.2 后续改进
1. **测试覆盖率**：增加对 AI 接口的 Mock 测试及前端单元测试。
2. **错误处理**：完善全局异常处理器，向用户返回更友好的错误信息。
3. **压力测试**：在生产环境部署前，建议使用 JMeter 进行大规模压力测试。
