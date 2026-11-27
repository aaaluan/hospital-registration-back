# hospital-registration-back

医院挂号系统 - 后端服务。当前为可启动的项目骨架，供后续按模块迭代功能。

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 | Java 21 |
| 框架 | Spring Boot 3.5.16 |
| 构建 | Maven（单模块，内置 Maven Wrapper 3.10.0） |
| 分组 | groupId `com.neuedu`，包根 `com.neuedu.hospital` |
| 端口 | 8080 |

## 分层约定

```
controller → service → mapper → 数据库
```

- `controller`：只负责参数接收与响应返回，不写业务逻辑
- `service`：业务逻辑与事务边界
- `mapper`：数据访问接口（后续接入 MyBatis）
- `entity`：与数据库表对应的实体
- `vo`：对外返回的视图对象
- `config`：全局配置（跨域、拦截器、序列化等）
- `common`：统一返回、状态码、异常等公共能力

## 目录结构

```
hospital-registration-back
├── .mvn/wrapper/                 # Maven Wrapper 配置
├── mvnw                          # Maven Wrapper（Linux / macOS）
├── mvnw.cmd                      # Maven Wrapper（Windows）
├── pom.xml
├── .gitignore
└── src/main
    ├── java/com/neuedu/hospital
    │   ├── HospitalRegistrationApplication.java   # 启动类
    │   ├── common
    │   │   ├── Result.java                        # 统一响应
    │   │   ├── ResultCode.java                    # 状态码枚举
    │   │   └── exception
    │   │       ├── BusinessException.java         # 业务异常
    │   │       └── GlobalExceptionHandler.java    # 全局异常处理
    │   ├── config/                                # 全局配置
    │   ├── controller/HealthController.java       # 健康检查接口
    │   ├── entity/                                # 实体
    │   ├── mapper/                                # 数据访问
    │   ├── service/HealthService.java             # 业务逻辑
    │   └── vo/HealthVO.java                       # 视图对象
    └── resources/application.yml                  # 配置文件（占位）
```

## 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/health` | 健康检查 |

返回示例：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "application": "hospital-registration-back",
    "version": "0.0.1-SNAPSHOT",
    "status": "UP",
    "serverTime": "2026-11-27T09:46:24"
  },
  "timestamp": 1795743984479
}
```

## 本地启动

环境要求：JDK 21；Maven 可选（推荐直接用内置 Wrapper）。

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

打包并运行：

```bash
mvnw.cmd clean package
java -jar target/hospital-registration-back-0.0.1-SNAPSHOT.jar
```

启动后访问 <http://localhost:8080/api/health> 验证。

## 配置说明

`application.yml` 中的数据库与大模型配置均为**占位**，敏感信息通过环境变量注入，不写死在仓库里：

| 环境变量 | 说明 |
| --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | 数据库地址、端口、库名 |
| `DB_USERNAME` / `DB_PASSWORD` | 数据库账号、密码 |
| `MODEL_API_KEY` | 大模型 API Key |
| `MODEL_BASE_URL` / `MODEL_NAME` | 大模型地址与模型名 |

本地调试时建议配合 `application-local.yml`（已在 `.gitignore` 中排除），或直接在 IDE 运行配置里设置环境变量。
