import { defineConfig } from '@hey-api/openapi-ts'

export default defineConfig({
  input: 'http://localhost:8080/api/v3/api-docs',
  output: {
    path: 'src/api/generated',
    format: 'prettier',
  },
  client: '@hey-api/client-axios',
  plugins: [
    {
      name: '@hey-api/typescript',
    },
    {
      name: '@hey-api/sdk',
    },
  ],
})
