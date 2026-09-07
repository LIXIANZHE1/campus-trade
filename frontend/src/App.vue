<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import auth, { clearAuth } from '@/store/auth'

const router = useRouter()

function handleCommand(command) {
  if (command === 'logout') {
    clearAuth()
    ElMessage.success('已退出登录')
    router.push('/')
  } else if (command === 'mine') {
    router.push('/mine/products')
  }
}
</script>

<template>
  <el-container>
    <el-header class="app-header">
      <div class="header-inner">
        <router-link to="/" class="brand">📦 校园二手交易平台</router-link>
        <el-menu mode="horizontal" :router="true" :default-active="$route.path"
                 class="nav-menu" :ellipsis="false">
          <el-menu-item index="/">商品市场</el-menu-item>
          <el-menu-item index="/publish">发布商品</el-menu-item>
          <el-menu-item index="/mine/products">我发布的</el-menu-item>
          <el-menu-item index="/mine/orders">我买到的</el-menu-item>
          <el-menu-item index="/mine/sales">我卖出的</el-menu-item>
        </el-menu>
        <div class="header-right">
          <template v-if="auth.token">
            <el-dropdown @command="handleCommand">
              <span class="user-entry">
                <el-icon><User /></el-icon>
                {{ auth.username || '我的账户' }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="mine">我发布的商品</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.app-header {
  padding: 0;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.header-inner {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 12px;
  height: 60px;
  padding: 0 16px;
}

.brand {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
  text-decoration: none;
  white-space: nowrap;
}

.nav-menu {
  flex: 1;
  border-bottom: none !important;
}

.header-right {
  white-space: nowrap;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #303133;
  outline: none;
}

.app-main {
  padding: 0;
}
</style>
