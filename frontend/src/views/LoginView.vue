<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api'
import { setAuth } from '@/store/auth'

const route = useRoute()
const router = useRouter()

const mode = ref('login') // login | register
const formRef = ref()
const form = reactive({
  username: '',
  password: '',
  phone: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  phone: [
    {
      validator: (_, value, callback) => {
        if (mode.value === 'register' && !value) {
          callback(new Error('请输入手机号'))
        } else if (mode.value === 'register' && !/^1\d{10}$/.test(value)) {
          callback(new Error('手机号格式不正确'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const payload = { username: form.username.trim(), password: form.password }

  if (mode.value === 'register') {
    try {
      await userApi.register({ ...payload, phone: form.phone.trim() })
      ElMessage.success('注册成功，正在自动登录…')
    } catch (e) {
      ElMessage.error(e.message || '注册失败')
      return
    }
  }

  try {
    // 注意：http 拦截器已解包 Result<T>，login 返回的是 { token, tokenType } 对象
    const data = await userApi.login(payload)
    setAuth(data.token, payload.username)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  }
}

function switchMode(m) {
  mode.value = m
  formRef.value?.clearValidate()
}
</script>

<template>
  <div class="page login-page">
    <el-card shadow="never" class="login-card">
      <h2 class="login-title">{{ mode === 'login' ? '登录' : '注册' }}</h2>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" @keyup.enter="submit" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password
                    placeholder="请输入密码" @keyup.enter="submit" />
        </el-form-item>
        <el-form-item v-if="mode === 'register'" label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号（选填建议填写）" @keyup.enter="submit" />
        </el-form-item>

        <el-button type="primary" class="submit-btn" @click="submit">
          {{ mode === 'login' ? '登 录' : '注 册' }}
        </el-button>
      </el-form>

      <div class="switch-line">
        <template v-if="mode === 'login'">
          还没有账号？
          <el-link type="primary" @click="switchMode('register')">去注册</el-link>
        </template>
        <template v-else>
          已有账号？
          <el-link type="primary" @click="switchMode('login')">去登录</el-link>
        </template>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  padding-top: 60px;
}

.login-card {
  width: 380px;
  max-width: 100%;
}

.login-title {
  text-align: center;
  margin: 4px 0 20px;
  color: #303133;
}

.submit-btn {
  width: 100%;
}

.switch-line {
  margin-top: 14px;
  text-align: center;
  font-size: 14px;
  color: #909399;
}
</style>
