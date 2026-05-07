# 配置管理完整指南

## 概览

本项目采用**三层配置管理机制**：

```
┌─────────────────────────────────────┐
│  .env.dev / .env.prod               │  ← 敏感信息（不提交 Git）
│  (环境变量文件)                      │
└──────────────┬──────────────────────┘
               ↓ 最高优先级
┌─────────────────────────────────────┐
│  application-{profile}.yml          │  ← 环境特定配置（提交 Git）
│  (dev/test/prod)                    │
└──────────────┬──────────────────────┘
               ↓ 中等优先级
┌─────────────────────────────────────┐
│  application.yml                    │  ← 主配置+默认值（提交 Git）
│  (所有环境通用)                      │
└─────────────────────────────────────┘
               ↑ 最低优先级
```

## 文件结构

```
src/main/resources/
├── application.yml              # 主配置（所有默认值）
├── application-dev.yml          # 开发环境覆盖
├── application-test.yml         # 测试环境覆盖
├── application-prod.yml         # 生产环境覆盖

.env.dev                          # 本地开发环境变量 (.gitignore)
.env.test                         # 测试环境变量 (.gitignore)
.env.prod                         # 生产环境变量 (.gitignore)

src/main/java/.../config/
├── AppProperties.java           # 配置属性类
├── WebMvcConfig.java            # CORS 配置
└── Knife4jConfig.java           # Swagger 配置
```

## 配置加载流程

### 1. 启动时加载 YAML 配置

**第一步**：加载 `application.yml` 中的所有默认配置

```yaml
# application.yml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}  # 默认 dev
app:
  name: ${APP_NAME:DefaultName}
```

**第二步**：根据 `spring.profiles.active` 加载对应的 `application-{profile}.yml`，覆盖默认值

```yaml
# application-prod.yml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:...  # 覆盖 application.yml
```

**第三步**：系统环境变量或 `.env` 文件中的值最终覆盖所有 YAML 配置

### 2. 环境变量注入

在 YAML 中使用 `${}` 语法引用环境变量：

```yaml
spring:
  datasource:
    username: ${DB_USERNAME:root}  # 从环境变量读取，默认值为 root
    password: ${DB_PASSWORD:}      # 从环境变量读取，默认为空
```

环境变量可来自：
- 系统环境变量
- `.env` 文件（需要额外配置）
- IDE 的 Run Configuration
- Docker 环境变量

## 使用场景

### 场景一：本地开发（使用 .env.dev）

**步骤1**：配置 IDE 读取 .env.dev

在 IntelliJ IDEA 中：
- 右键项目 → Edit Configurations
- 选择 "ZwwwSpringBootBaseTemplateApplication"
- 在 "Enviroment variables" 中添加：
  ```
  SPRING_PROFILES_ACTIVE=dev
  ```
- 或者在 "VM options" 中添加：
  ```
  -Dspring.config.additional-location=file:.env.dev
  ```

**步骤2**：启动应用

应用会按优先级加载配置：
1. `application.yml` 默认值
2. `application-dev.yml` 覆盖
3. `.env.dev` 最终覆盖

**步骤3**：使用 AppProperties 访问配置

```java
@RestController
public class ConfigController {
    private final AppProperties appProperties;

    public ConfigController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping("/config")
    public ResponseEntity<?> getConfig() {
        return ResponseEntity.ok(Map.of(
            "appName", appProperties.getName(),
            "jwtExpiration", appProperties.getJwt().getExpirationMs(),
            "maxFileSize", appProperties.getFile().getMaxSizeMB()
        ));
    }
}
```

### 场景二：生产环境部署

**步骤1**：在服务器上创建 .env.prod（不提交 Git）

```bash
# 服务器上：/opt/myapp/.env.prod
SPRING_PROFILES_ACTIVE=prod
DB_HOST=prod-mysql.internal
DB_USERNAME=app_user
DB_PASSWORD=secure_password_here
JWT_SECRET=very_long_secure_secret_key_here
REDIS_HOST=prod-redis.internal
REDIS_PASSWORD=redis_password_here
CORS_ORIGINS=https://www.example.com,https://admin.example.com
KNIFE4J_ENABLE=false
```

**步骤2**：启动应用时加载环境变量

```bash
# 方式一：加载 .env.prod 然后启动
export $(cat /opt/myapp/.env.prod | xargs)
java -jar app.jar

# 方式二：直接指定环境变量
java -jar app.jar \
  --spring.profiles.active=prod \
  --db.host=prod-mysql.internal \
  --jwt.secret=very_long_secure_secret_key_here
```

**步骤3**：验证配置

```bash
# 查看应用是否使用了正确的配置
curl http://localhost:8080/api/config
# 应该看到 knife4j.enable: false 和其他生产配置
```

### 场景三：Docker 部署

**Dockerfile**

```dockerfile
FROM openjdk:8-jre-slim

WORKDIR /app

COPY target/app.jar ./app.jar

# 通过环境变量注入配置
ENV SPRING_PROFILES_ACTIVE=prod

CMD ["java", "-jar", "app.jar"]
```

**docker-compose.yml**

```yaml
version: '3'
services:
  app:
    image: myapp:latest
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: mysql
      DB_USERNAME: app_user
      DB_PASSWORD: secure_password
      REDIS_HOST: redis
      JWT_SECRET: very_long_secure_secret_key_here
    depends_on:
      - mysql
      - redis
```

## 配置优先级详解

从低到高：

| 优先级 | 来源 | 例子 | 覆盖范围 |
|--------|------|------|---------|
| 1 | application.yml | `app.name: default` | 所有 YAML 默认值 |
| 2 | application-{profile}.yml | `application-prod.yml` | 特定环境值 |
| 3 | 系统环境变量 | `APP_NAME=prod-app` | YAML 中 `${VAR_NAME}` 的值 |
| 4 | .env 文件 | `.env.prod` | 通过 `-D` 参数传入的环境变量 |

## 敏感信息保护

### 敏感信息列表

| 信息 | 存放位置 | 生产环境 |
|------|--------|--------|
| 数据库密码 | `.env.prod` | 从 K8s Secret 或 Vault 注入 |
| Redis 密码 | `.env.prod` | 从 K8s Secret 或 Vault 注入 |
| JWT 密钥 | `.env.prod` | 从 K8s Secret 或 Vault 注入 |
| API 密钥 | `.env.prod` | 从 K8s Secret 或 Vault 注入 |

### .gitignore 配置

```
# 忽略所有本地环境变量文件
.env.dev
.env.test
.env.prod
.env.local

# 忽略 IDE 配置
.idea/
*.iml
```

## AppProperties 使用示例

### 在 Service 中使用

```java
@Service
@Slf4j
public class UserService {
    private final AppProperties appProperties;

    public UserService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public void validatePasswordRetry(String userId) {
        int maxRetry = appProperties.getUser().getMaxPasswordRetry();
        int lockMinutes = appProperties.getUser().getLockMinutes();
        
        // 业务逻辑...
        log.info("密码最大重试次数: {}, 锁定时间: {}分钟", maxRetry, lockMinutes);
    }
}
```

### 在 Controller 中使用

```java
@RestController
@RequestMapping("/api/files")
public class FileController {
    private final AppProperties appProperties;

    public FileController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        long maxSize = appProperties.getFile().getMaxSize();
        
        if (file.getSize() > maxSize) {
            return ResponseEntity.badRequest()
                .body("文件大小超过限制: " + appProperties.getFile().getMaxSizeMB() + "MB");
        }
        
        return ResponseEntity.ok("上传成功");
    }
}
```

### 环境判断

```java
@Component
@Slf4j
public class EnvironmentInitializer implements InitializingBean {
    private final AppProperties appProperties;

    public EnvironmentInitializer(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (appProperties.isProduction()) {
            log.warn("⚠️ 生产环境启动");
        } else if (appProperties.isDevelopment()) {
            log.info("✓ 开发环境启动，调试模式已启用");
        }
    }
}
```

## 常见问题

### Q1：如何在本地测试生产配置？

```bash
# 方法一：通过环境变量切换到 prod
export SPRING_PROFILES_ACTIVE=prod
java -jar target/app.jar

# 方法二：在 IDE 中配置
# Run → Edit Configurations → VM options
# -Dspring.profiles.active=prod
```

### Q2：如何快速验证配置是否正确加载？

```bash
curl http://localhost:8080/api/config
# 查看返回的 JSON，确认各个配置值是否正确
```

### Q3：生产环境如何安全传递 JWT 密钥？

推荐方式：
- **K8s**: 使用 Secret
- **Docker**: 使用环境变量或 Secret
- **传统服务器**: 使用专用密钥管理服务（如 HashiCorp Vault）

示例（K8s）：
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: app-secrets
type: Opaque
stringData:
  JWT_SECRET: very_long_secure_secret_key_here
  DB_PASSWORD: secure_password_here
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: myapp
spec:
  template:
    spec:
      containers:
      - name: app
        env:
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: JWT_SECRET
```

## 最佳实践

✅ **DO**（该做的）
- 在 `application.yml` 中定义所有配置项的默认值
- 在 `application-{profile}.yml` 中覆盖环境特定的值
- 将敏感信息（密码、密钥）放在 `.env` 文件中
- 使用环境变量引用敏感信息：`${VAR_NAME}`
- 提供默认值防止启动失败：`${VAR_NAME:default}`
- 使用 `@Value` 或 AppProperties 访问配置

❌ **DON'T**（不该做的）
- 不要在代码中硬编码敏感信息
- 不要提交 `.env` 文件到 Git
- 不要在生产环境启用调试模式和接口文档
- 不要使用相同的数据库/Redis 实例在多个环境中
- 不要忽视配置验证错误

## 检查清单

部署前必读：

- [ ] 已在 `application.yml` 中设置所有默认值
- [ ] 已创建 `application-dev.yml`、`application-test.yml`、`application-prod.yml`
- [ ] 已创建 `.env.dev` 并添加到 `.gitignore`
- [ ] 已创建 `.env.prod`（仅在生产服务器上）
- [ ] 已配置 AppProperties 读取所有关键配置
- [ ] 已在生产环境 `application-prod.yml` 中禁用 Knife4j
- [ ] 已验证生产环境的敏感信息来自环境变量，不是默认值
- [ ] 已测试配置在各环境中是否正确加载