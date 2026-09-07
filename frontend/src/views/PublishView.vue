<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { productApi } from '@/api'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  title: '',
  category: '',
  price: null,
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value !== null && value !== '' && Number(value) <= 0) {
          callback(new Error('价格必须大于 0'))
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
  submitting.value = true
  try {
    await productApi.publish({
      title: form.title.trim(),
      category: form.category.trim(),
      price: Number(form.price),
      description: form.description.trim()
    })
    ElMessage.success('发布成功！')
    router.push('/mine/products')
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page publish-page">
    <el-card shadow="never" class="publish-card">
      <template #header><b>📝 发布商品</b></template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商品名称" prop="title">
          <el-input v-model="form.title" placeholder="例如：九成新高等数学教材" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="数码" value="数码" />
            <el-option label="教材" value="教材" />
            <el-option label="生活" value="生活" />
            <el-option label="家电" value="家电" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="价格（元）" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1"
                           placeholder="请输入价格" style="width: 220px" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4"
                    placeholder="成色、入手渠道、面交地点等（选填）" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">发布</el-button>
          <el-button @click="router.push('/')">返回市场</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.publish-page {
  display: flex;
  justify-content: center;
  padding-top: 30px;
}

.publish-card {
  width: 640px;
  max-width: 100%;
}
</style>
