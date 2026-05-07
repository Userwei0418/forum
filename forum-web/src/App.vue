<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
if (userStore.token) {
  userStore.fetchUserInfo().catch(() => {})
}
</script>

<template>
  <router-view />
</template>
