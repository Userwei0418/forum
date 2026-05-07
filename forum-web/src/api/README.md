# API 代码生成说明

## 使用方式

后端启动后（默认 http://localhost:8080），运行：

```bash
npm run generate-api
```

会从 `http://localhost:8080/api/v3/api-docs` 拉取 OpenAPI 3.0 规范，
自动生成 TypeScript 类型和 SDK 到 `src/api/generated/`。

## 生成内容

- `src/api/generated/types.gen.ts` — 所有请求/响应的 TypeScript 类型
- `src/api/generated/sdk.gen.ts` — 各接口的调用函数

## 在组件中使用

```ts
import { AuthControllerService } from '@/api/generated'

// 登录
const res = await AuthControllerService.login({ body: { userAccount, userPassword } })
```

生成的 SDK 自动使用 `src/api/client.ts` 中配置的 axios 实例，
无需手动处理 token 和错误拦截。

## 重新生成

每次后端新增或修改接口后，重新运行 `npm run generate-api` 即可同步。
