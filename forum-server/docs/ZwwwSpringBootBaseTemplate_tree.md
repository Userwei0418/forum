# 📂 ZwwwSpringBootBaseTemplate

> 路径: `D:\project\ZwwwSpringBootBaseTemplate\ZwwwSpringBootBaseTemplate`  
> 生成时间: 2025-12-05 18:26:05

```
📂 ZwwwSpringBootBaseTemplate/
├── 📁 db
│   └── 🗃️ init.sql
├── 📁 docs
├── 📁 src
│   ├── 📁 main
│   │   ├── 📁 java
│   │   │   └── 📁 com
│   │   │       └── 📁 zwnsyw
│   │   │           └── 📁 zwwwspringbootbasetemplate
│   │   │               ├── 📁 common
│   │   │               │   ├── 📁 request
│   │   │               │   │   └── ☕ PageRequest.java
│   │   │               │   └── 📁 response
│   │   │               │       ├── ☕ BaseResponse.java
│   │   │               │       ├── ☕ PageResult.java
│   │   │               │       └── ☕ ResultUtils.java
│   │   │               ├── 📁 config
│   │   │               │   ├── ☕ AppProperties.java
│   │   │               │   ├── ☕ CacheConfig.java
│   │   │               │   ├── ☕ CorsConfig.java
│   │   │               │   ├── ☕ JsonConfig.java
│   │   │               │   ├── ☕ Knife4jConfig.java
│   │   │               │   ├── ☕ MyBatisPlusConfig.java
│   │   │               │   ├── ☕ RedisConfig.java
│   │   │               │   ├── ☕ SessionConfig.java
│   │   │               │   └── ☕ ThreadPoolConfig.java
│   │   │               ├── 📁 constant
│   │   │               │   └── ☕ UserConstant.java
│   │   │               ├── 📁 controller
│   │   │               │   ├── ☕ AuthController.java
│   │   │               │   ├── ☕ AuthDebugController.java
│   │   │               │   ├── ☕ ConfigController.java
│   │   │               │   └── ☕ UserController.java
│   │   │               ├── 📁 exception
│   │   │               │   ├── ☕ BusinessException.java
│   │   │               │   ├── ☕ ErrorCode.java
│   │   │               │   ├── ☕ GlobalExceptionHandler.java
│   │   │               │   └── ☕ ThrowUtils.java
│   │   │               ├── 📁 mapper
│   │   │               │   ├── ☕ PermissionMapper.java
│   │   │               │   ├── ☕ RoleMapper.java
│   │   │               │   ├── ☕ RolePermissionMapper.java
│   │   │               │   ├── ☕ UserMapper.java
│   │   │               │   └── ☕ UserRoleMapper.java
│   │   │               ├── 📁 model
│   │   │               │   ├── 📁 dto
│   │   │               │   │   ├── ☕ InviteQueryDTO.java
│   │   │               │   │   ├── ☕ RefreshTokenDTO.java
│   │   │               │   │   ├── ☕ UserAddDTO.java
│   │   │               │   │   ├── ☕ UserLoginDTO.java
│   │   │               │   │   ├── ☕ UserPageQueryDTO.java
│   │   │               │   │   ├── ☕ UserQueryDTO.java
│   │   │               │   │   ├── ☕ UserRegisterDTO.java
│   │   │               │   │   ├── ☕ UserRoleUpdateDTO.java
│   │   │               │   │   ├── ☕ UserStatusUpdateDTO.java
│   │   │               │   │   └── ☕ UserUpdateDTO.java
│   │   │               │   ├── 📁 entity
│   │   │               │   │   ├── ☕ Permission.java
│   │   │               │   │   ├── ☕ Role.java
│   │   │               │   │   ├── ☕ RolePermission.java
│   │   │               │   │   ├── ☕ User.java
│   │   │               │   │   └── ☕ UserRole.java
│   │   │               │   ├── 📁 enums
│   │   │               │   │   ├── ☕ UserGenderEnum.java
│   │   │               │   │   ├── ☕ UserRoleEnum.java
│   │   │               │   │   └── ☕ UserStatusEnum.java
│   │   │               │   └── 📁 vo
│   │   │               │       ├── ☕ AuthResponseVO.java
│   │   │               │       ├── ☕ InviteStatisticsVO.java
│   │   │               │       ├── ☕ InviteUserVO.java
│   │   │               │       ├── ☕ JwtTokenVO.java
│   │   │               │       ├── ☕ LoginUserVO.java
│   │   │               │       ├── ☕ MaskUtils.java
│   │   │               │       ├── ☕ SessionInfoVO.java
│   │   │               │       └── ☕ UserVO.java
│   │   │               ├── 📁 security
│   │   │               │   ├── 📁 annotation
│   │   │               │   │   ├── ☕ Anonymous.java
│   │   │               │   │   ├── ☕ RequiresPermission.java
│   │   │               │   │   └── ☕ RequiresRole.java
│   │   │               │   ├── 📁 condition
│   │   │               │   │   ├── ☕ ConditionalOnJwtMode.java
│   │   │               │   │   ├── ☕ ConditionalOnSessionMode.java
│   │   │               │   │   ├── ☕ JwtModeCondition.java
│   │   │               │   │   └── ☕ SessionModeCondition.java
│   │   │               │   ├── 📁 config
│   │   │               │   │   ├── ☕ AnonymousUrlConfig.java
│   │   │               │   │   ├── ☕ AuthAutoConfiguration.java
│   │   │               │   │   └── ☕ SecurityConfig.java
│   │   │               │   ├── 📁 context
│   │   │               │   │   └── ☕ SecurityContext.java
│   │   │               │   ├── 📁 enums
│   │   │               │   │   ├── ☕ AuthMode.java
│   │   │               │   │   └── ☕ Logical.java
│   │   │               │   ├── 📁 handler
│   │   │               │   │   └── ☕ PermissionHandler.java
│   │   │               │   ├── 📁 interceptor
│   │   │               │   │   ├── ☕ AuthorizationInterceptor.java
│   │   │               │   │   └── ☕ SessionRefreshInterceptor.java
│   │   │               │   ├── 📁 jwt
│   │   │               │   │   ├── ☕ JwtTokenBlacklist.java
│   │   │               │   │   ├── ☕ JwtTokenFilter.java
│   │   │               │   │   └── ☕ JwtTokenProvider.java
│   │   │               │   ├── 📁 session
│   │   │               │   │   ├── ☕ InMemorySessionStore.java
│   │   │               │   │   ├── ☕ RedisSessionStore.java
│   │   │               │   │   ├── ☕ SessionCookieManager.java
│   │   │               │   │   └── ☕ SessionStore.java
│   │   │               │   ├── 📁 utils
│   │   │               │   │   └── ☕ SecurityUtils.java
│   │   │               │   └── ☕ AuthenticationManager.java
│   │   │               ├── 📁 service
│   │   │               │   ├── 📁 serviceimpl
│   │   │               │   │   ├── ☕ AuthServiceImpl.java
│   │   │               │   │   ├── ☕ LoginRetryServiceImpl.java
│   │   │               │   │   ├── ☕ PermissionCacheServiceImpl.java
│   │   │               │   │   ├── ☕ RoleServiceImpl.java
│   │   │               │   │   └── ☕ UserServiceImpl.java
│   │   │               │   ├── ☕ AuthService.java
│   │   │               │   ├── ☕ LoginRetryService.java
│   │   │               │   ├── ☕ PermissionCacheService.java
│   │   │               │   ├── ☕ RoleService.java
│   │   │               │   └── ☕ UserService.java
│   │   │               ├── 📁 utils
│   │   │               │   ├── ☕ InviteCodeUtils.java
│   │   │               │   └── ☕ PasswordUtils.java
│   │   │               ├── 📁 validation
│   │   │               │   └── 📁 groups
│   │   │               │       ├── ☕ CreateGroup.java
│   │   │               │       └── ☕ UpdateGroup.java
│   │   │               └── ☕ ZwwwSpringBootBaseTemplateApplication.java
│   │   └── 📁 resources
│   │       ├── 📁 mapper
│   │       │   └── 📋 UserMapper.xml
│   │       ├── 📁 static
│   │       │   └── 🌐 index.html
│   │       ├── 📋 application-dev.yml
│   │       ├── 📋 application-prod.yml
│   │       └── 📋 application.yml
│   └── 📁 test
│       └── 📁 java
│           └── 📁 com
│               └── 📁 zwnsyw
│                   └── 📁 zwwwspringbootbasetemplate
│                       └── ☕ ZwwwSpringBootBaseTemplateApplicationTests.java
├── 📁 target
│   ├── 📁 classes
│   │   ├── 📁 com
│   │   │   └── 📁 zwnsyw
│   │   │       └── 📁 zwwwspringbootbasetemplate
│   │   │           ├── 📁 common
│   │   │           │   ├── 📁 request
│   │   │           │   │   └── 📄 PageRequest.class
│   │   │           │   └── 📁 response
│   │   │           │       ├── 📄 BaseResponse$BaseResponseBuilder.class
│   │   │           │       ├── 📄 BaseResponse.class
│   │   │           │       ├── 📄 PageResult.class
│   │   │           │       └── 📄 ResultUtils.class
│   │   │           ├── 📁 config
│   │   │           │   ├── 📄 AppProperties$AuthConfig$AuthMode.class
│   │   │           │   ├── 📄 AppProperties$AuthConfig.class
│   │   │           │   ├── 📄 AppProperties$CorsConfig.class
│   │   │           │   ├── 📄 AppProperties$FileConfig.class
│   │   │           │   ├── 📄 AppProperties$JwtConfig.class
│   │   │           │   ├── 📄 AppProperties$SecurityConfig.class
│   │   │           │   ├── 📄 AppProperties$SessionConfig$StoreType.class
│   │   │           │   ├── 📄 AppProperties$SessionConfig.class
│   │   │           │   ├── 📄 AppProperties$UserConfig.class
│   │   │           │   ├── 📄 AppProperties.class
│   │   │           │   ├── 📄 CacheConfig.class
│   │   │           │   ├── 📄 CorsConfig.class
│   │   │           │   ├── 📄 JsonConfig.class
│   │   │           │   ├── 📄 Knife4jConfig.class
│   │   │           │   ├── 📄 MyBatisPlusConfig$1.class
│   │   │           │   ├── 📄 MyBatisPlusConfig.class
│   │   │           │   ├── 📄 RedisConfig.class
│   │   │           │   ├── 📄 SessionConfig.class
│   │   │           │   └── 📄 ThreadPoolConfig.class
│   │   │           ├── 📁 constant
│   │   │           │   └── 📄 UserConstant.class
│   │   │           ├── 📁 controller
│   │   │           │   ├── 📄 AuthController.class
│   │   │           │   ├── 📄 AuthDebugController$1.class
│   │   │           │   ├── 📄 AuthDebugController$2.class
│   │   │           │   ├── 📄 AuthDebugController.class
│   │   │           │   ├── 📄 ConfigController.class
│   │   │           │   └── 📄 UserController.class
│   │   │           ├── 📁 exception
│   │   │           │   ├── 📄 BusinessException.class
│   │   │           │   ├── 📄 ErrorCode$ErrorType.class
│   │   │           │   ├── 📄 ErrorCode.class
│   │   │           │   ├── 📄 GlobalExceptionHandler.class
│   │   │           │   └── 📄 ThrowUtils.class
│   │   │           ├── 📁 mapper
│   │   │           │   ├── 📄 PermissionMapper.class
│   │   │           │   ├── 📄 RoleMapper.class
│   │   │           │   ├── 📄 RolePermissionMapper.class
│   │   │           │   ├── 📄 UserMapper.class
│   │   │           │   └── 📄 UserRoleMapper.class
│   │   │           ├── 📁 model
│   │   │           │   ├── 📁 dto
│   │   │           │   │   ├── 📄 InviteQueryDTO.class
│   │   │           │   │   ├── 📄 RefreshTokenDTO.class
│   │   │           │   │   ├── 📄 UserAddDTO.class
│   │   │           │   │   ├── 📄 UserLoginDTO.class
│   │   │           │   │   ├── 📄 UserPageQueryDTO.class
│   │   │           │   │   ├── 📄 UserQueryDTO.class
│   │   │           │   │   ├── 📄 UserRegisterDTO.class
│   │   │           │   │   ├── 📄 UserRoleUpdateDTO.class
│   │   │           │   │   ├── 📄 UserStatusUpdateDTO.class
│   │   │           │   │   └── 📄 UserUpdateDTO.class
│   │   │           │   ├── 📁 entity
│   │   │           │   │   ├── 📄 Permission.class
│   │   │           │   │   ├── 📄 Role.class
│   │   │           │   │   ├── 📄 RolePermission.class
│   │   │           │   │   ├── 📄 User$UserBuilder.class
│   │   │           │   │   ├── 📄 User.class
│   │   │           │   │   └── 📄 UserRole.class
│   │   │           │   ├── 📁 enums
│   │   │           │   │   ├── 📄 UserGenderEnum.class
│   │   │           │   │   ├── 📄 UserRoleEnum.class
│   │   │           │   │   └── 📄 UserStatusEnum.class
│   │   │           │   └── 📁 vo
│   │   │           │       ├── 📄 AuthResponseVO.class
│   │   │           │       ├── 📄 InviteStatisticsVO.class
│   │   │           │       ├── 📄 InviteUserVO.class
│   │   │           │       ├── 📄 JwtTokenVO$JwtTokenVOBuilder.class
│   │   │           │       ├── 📄 JwtTokenVO.class
│   │   │           │       ├── 📄 LoginUserVO$LoginUserVOBuilder.class
│   │   │           │       ├── 📄 LoginUserVO.class
│   │   │           │       ├── 📄 MaskUtils.class
│   │   │           │       ├── 📄 SessionInfoVO$SessionInfoVOBuilder.class
│   │   │           │       ├── 📄 SessionInfoVO.class
│   │   │           │       ├── 📄 UserVO$UserVOBuilder.class
│   │   │           │       └── 📄 UserVO.class
│   │   │           ├── 📁 security
│   │   │           │   ├── 📁 annotation
│   │   │           │   │   ├── 📄 Anonymous.class
│   │   │           │   │   ├── 📄 RequiresPermission.class
│   │   │           │   │   └── 📄 RequiresRole.class
│   │   │           │   ├── 📁 condition
│   │   │           │   │   ├── 📄 ConditionalOnJwtMode.class
│   │   │           │   │   ├── 📄 ConditionalOnSessionMode.class
│   │   │           │   │   ├── 📄 JwtModeCondition.class
│   │   │           │   │   └── 📄 SessionModeCondition.class
│   │   │           │   ├── 📁 config
│   │   │           │   │   ├── 📄 AnonymousUrlConfig.class
│   │   │           │   │   ├── 📄 AuthAutoConfiguration.class
│   │   │           │   │   └── 📄 SecurityConfig.class
│   │   │           │   ├── 📁 context
│   │   │           │   │   └── 📄 SecurityContext.class
│   │   │           │   ├── 📁 enums
│   │   │           │   │   ├── 📄 AuthMode.class
│   │   │           │   │   └── 📄 Logical.class
│   │   │           │   ├── 📁 handler
│   │   │           │   │   └── 📄 PermissionHandler.class
│   │   │           │   ├── 📁 interceptor
│   │   │           │   │   ├── 📄 AuthorizationInterceptor.class
│   │   │           │   │   └── 📄 SessionRefreshInterceptor.class
│   │   │           │   ├── 📁 jwt
│   │   │           │   │   ├── 📄 JwtTokenBlacklist.class
│   │   │           │   │   ├── 📄 JwtTokenFilter.class
│   │   │           │   │   └── 📄 JwtTokenProvider.class
│   │   │           │   ├── 📁 session
│   │   │           │   │   ├── 📄 InMemorySessionStore$SessionData.class
│   │   │           │   │   ├── 📄 InMemorySessionStore.class
│   │   │           │   │   ├── 📄 RedisSessionStore.class
│   │   │           │   │   ├── 📄 SessionCookieManager.class
│   │   │           │   │   └── 📄 SessionStore.class
│   │   │           │   ├── 📁 utils
│   │   │           │   │   └── 📄 SecurityUtils.class
│   │   │           │   ├── 📄 AuthenticationManager$AuthResult.class
│   │   │           │   └── 📄 AuthenticationManager.class
│   │   │           ├── 📁 service
│   │   │           │   ├── 📁 serviceimpl
│   │   │           │   │   ├── 📄 AuthServiceImpl.class
│   │   │           │   │   ├── 📄 LoginRetryServiceImpl.class
│   │   │           │   │   ├── 📄 PermissionCacheServiceImpl.class
│   │   │           │   │   ├── 📄 RoleServiceImpl.class
│   │   │           │   │   └── 📄 UserServiceImpl.class
│   │   │           │   ├── 📄 AuthService.class
│   │   │           │   ├── 📄 LoginRetryService.class
│   │   │           │   ├── 📄 PermissionCacheService.class
│   │   │           │   ├── 📄 RoleService.class
│   │   │           │   └── 📄 UserService.class
│   │   │           ├── 📁 utils
│   │   │           │   ├── 📄 InviteCodeUtils.class
│   │   │           │   └── 📄 PasswordUtils.class
│   │   │           ├── 📁 validation
│   │   │           │   └── 📁 groups
│   │   │           │       ├── 📄 CreateGroup.class
│   │   │           │       └── 📄 UpdateGroup.class
│   │   │           └── 📄 ZwwwSpringBootBaseTemplateApplication.class
│   │   ├── 📁 mapper
│   │   │   └── 📋 UserMapper.xml
│   │   ├── 📁 static
│   │   │   └── 🌐 index.html
│   │   ├── 📋 application-dev.yml
│   │   ├── 📋 application-prod.yml
│   │   └── 📋 application.yml
│   ├── 📁 generated-sources
│   │   └── 📁 annotations
│   ├── 📁 generated-test-sources
│   │   └── 📁 test-annotations
│   ├── 📁 maven-status
│   │   └── 📁 maven-compiler-plugin
│   │       ├── 📁 compile
│   │       │   └── 📁 default-compile
│   │       │       └── 📄 inputFiles.lst
│   │       └── 📁 testCompile
│   │           └── 📁 default-testCompile
│   │               ├── 📄 createdFiles.lst
│   │               └── 📄 inputFiles.lst
│   └── 📁 test-classes
│       └── 📁 com
│           └── 📁 zwnsyw
│               └── 📁 zwwwspringbootbasetemplate
│                   └── 📄 ZwwwSpringBootBaseTemplateApplicationTests.class
├── 📝 HELP.md
├── 📄 mvnw
├── 📄 mvnw.cmd
├── 📋 pom.xml
├── ⚡ start-dev.bat
└── ⚡ start-prod.bat
```

## 统计

| 项目 | 数量 |
|------|------|
| 文件夹 | 95 |
| 文件 | 229 |
| 总大小 | 969.13 KB |
