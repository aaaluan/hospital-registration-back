# hospital-registration-back

医院挂号系统后端服务：科室、职称、医生、排班、号源、挂号、账号、认证、数据看板与 AI 智能导诊。

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 | Java 21 |
| 框架 | Spring Boot 3.5.16 |
| ORM | MyBatis-Flex（逻辑删除、分页、条件构造） |
| 数据库 | PostgreSQL（业务表 + pgvector 向量表） |
| 缓存 / 会话 | Redis（科室、职称缓存；Sa-Token 会话） |
| 认证鉴权 | Sa-Token 1.44（请求头 `satoken`） |
| AI | LangChain4j + 通义千问（对话 + 知识库向量检索） |
| 构建 | Maven Wrapper（`mvnw.cmd` / `./mvnw`） |

## 功能模块

| 模块 | 说明 |
| --- | --- |
| 认证 | 登录、退出、修改密码；密码使用「随机盐 + MD5」存储 |
| 科室 | 增删改查、启停、下拉列表；查询结果走 Redis 缓存 |
| 职称 | 增删改查、启停；决定挂号费 |
| 医生 | 增删改查、启停；关联科室与职称 |
| 排班 | 新增/修改/停诊/恢复；创建排班时批量生成号源 |
| 挂号 | 锁号 → 确认 → 取消；超时锁由定时任务自动释放 |
| 账号 | 管理员开通医生/患者账号、启停、重置密码 |
| 数据看板 | 首页统计，按登录角色隔离数据范围 |
| AI 导诊 | 对话问答 + 知识库向量检索（pgvector） |

## 数据隔离

| 角色 | 可见范围 |
| --- | --- |
| `ADMIN` | 全部科室、医生、排班、挂号、账号 |
| `DOCTOR` | 只能查看自己的排班、自己名下的挂号单 |
| `PATIENT` | 只能查看自己的挂号单；只能给自己挂号 |

写操作统一由 `@SaCheckRole("ADMIN")` 控制；越权访问业务数据返回 `code=403`。

## 目录结构

```
src/main/java/com/neuedu/hospital
├── common/        # 统一响应、状态码、MD5、业务异常
├── config/        # Sa-Token 拦截器、跨域、Redis 序列化
├── controller/    # 接口层：只做参数接收与响应包装
├── entity/        # 与数据库表对应的实体
├── mapper/        # MyBatis-Flex Mapper
├── service/       # 业务接口与实现（事务边界在这里）
└── vo/            # 对前端输出的视图对象
src/main/resources/application.yml
sql/init.sql       # 建表 + 演示数据（可在空库一键导入）
```

## 环境变量

敏感信息不写进仓库，启动前请设置：

| 环境变量 | 必填 | 说明 |
| --- | --- | --- |
| `DB_PASSWORD` | 是 | PostgreSQL 密码 |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | 否 | 默认 `192.168.26.132:5432/hrb` |
| `DB_USERNAME` | 否 | 默认 `postgres` |
| `REDIS_HOST` / `REDIS_PORT` | 否 | 默认 `192.168.26.132:6379` |
| `DASHSCOPE_API_KEY` | AI 功能需要 | 通义千问 API Key |
| `DASHSCOPE_BASE_URL` / `CHAT_MODEL_NAME` / `EMBEDDING_MODEL_NAME` | 否 | 大模型地址与模型名 |

Windows PowerShell 示例：

```powershell
$env:DB_PASSWORD = '123456789'
$env:DASHSCOPE_API_KEY = '你的 Key'
.\mvnw.cmd spring-boot:run
```

## 初始化数据库（可选）

空库或需要重置演示数据时执行（**会先删除并重建 8 张业务表，仅限开发/演示环境**）：

```bash
psql -h 192.168.26.132 -p 5432 -U postgres -d hrb -f sql/init.sql
```

脚本会写入 3 个科室、4 个职称、6 位医生、6 条排班、110 个号源、2 条挂号记录和 3 个账号。

## 演示账号

| 用户名 | 密码 | 角色 | 绑定 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 管理员 | - |
| `doctor1` | `doctor123` | 医生 | 张伟 |
| `patient1` | `patient123` | 患者 | 张小明 |

## 接口清单

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 登录 | 公开 |
| POST | `/api/auth/logout` | 退出登录 | 登录 |
| POST | `/api/auth/change-password` | 修改自己的密码 | 登录 |
| GET | `/api/stats/summary` | 首页统计（按角色隔离） | 登录 |
| GET | `/api/dept/page` `/api/dept/list` | 科室分页 / 下拉 | 登录 |
| POST/PUT/DELETE | `/api/dept/**` | 科室增删改、启停 | ADMIN |
| GET | `/api/title/page` `/api/title/list` | 职称分页 / 下拉 | 登录 |
| POST/PUT/DELETE | `/api/title/**` | 职称增删改、启停 | ADMIN |
| GET | `/api/doctor/page` | 医生分页 | 登录 |
| POST/PUT/DELETE | `/api/doctor/**` | 医生增删改、启停 | ADMIN |
| GET | `/api/schedule/page` `/{id}` `/{id}/slots` | 排班分页、详情、号源 | 登录（医生只看到自己） |
| POST/PUT | `/api/schedule/**` | 新增、修改、停诊、恢复 | ADMIN |
| POST | `/api/registration/lock` | 锁号 | 登录 |
| POST | `/api/registration/{id}/confirm` `/{id}/cancel` | 确认 / 取消 | 登录（按数据权限校验） |
| GET | `/api/registration/page` `/{id}` | 挂号分页 / 详情 | 登录（按数据权限过滤） |
| GET | `/api/user/page` | 账号分页 | ADMIN |
| POST/PUT | `/api/user/**` | 开通账号、启停、重置密码 | ADMIN |
| POST | `/api/ai/chat` | AI 导诊对话 | 登录 |
| DELETE | `/api/ai/chat/{sessionId}` | 清空会话记忆 | 登录 |
| POST | `/api/ai/kb/rebuild` | 重建知识库 | ADMIN |
| GET | `/api/health` | 健康检查 | 公开 |

> 所有接口 HTTP 状态码固定为 200，业务结果看响应体 `code`：`200` 成功、`401` 未登录、`403` 无权限、`1000` 业务失败。

## 关键实现说明

- **抢号不用悲观锁**：锁号时执行 `update sys_slot set status=1 where id=? and status=0`，按受影响行数判断是否抢到，避免长事务行锁。
- **超时释放**：每 60 秒扫描一次锁定超时的号源，把号放回可挂状态，对应挂号单标记为已过期。
- **挂号费快照**：下单时把「医生 → 职称 → 挂号费」写入 `sys_registration`，之后调价不影响历史单。
- **缓存**：科室、职称查询走 Redis（30 分钟），写操作后主动清理缓存。

## 面试可讲的技术点

- **抢号并发**：`update ... where id=? and status=0` + 受影响行数判断，避免 `select for update` 长时间占行锁，也避免 JVM 单机锁在多实例下失效。
- **事务边界**：锁号、扣减剩余号数、患者建档、写挂号单在同一事务内，任一步失败整体回滚，不会出现“号被锁但没有挂号单”。
- **超时释放**：`@Scheduled` 每 60 秒扫描锁定超时号源，条件更新保证“扫描到执行之间用户刚好确认”也不会误释放。
- **数据隔离**：会话里保存 `role/doctorId/patientId`，医生分页查询强制覆盖 `doctorId`，单条详情用 `checkDataScope` 校验，越权返回 403。
- **挂号费快照**：下单时把职称价格写入挂号流水，后续调价不影响历史单。
- **AI 导诊**：LangChain4j + pgvector，文档切分后写入向量表，对话时先检索再回答；会话记忆存 Redis。
- **缓存一致性**：字典类数据用 Spring Cache，写操作 `@CacheEvict` 主动失效，避免“改了科室但下拉还是旧数据”。

## 已知取舍（面试可聊）

- 密码使用「随机盐 + MD5」是为了课程演示简单；生产环境应改为 BCrypt / Argon2 并加登录限流。
- Sa-Token 会话存 Redis，适合多实例；示例未做 refresh token 与单点登录。
- 号源用“条件更新”抢号，适合中小规模；更高并发可引入消息队列削峰或分段号池。
- 演示数据脚本 `sql/init.sql` 会重建表，只用于开发/演示环境。

