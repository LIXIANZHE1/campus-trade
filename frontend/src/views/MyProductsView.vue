<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productApi } from '@/api'
import { formatTime, PRODUCT_STATUS } from '@/composables/useOrderDisplay'

const router = useRouter()
const rows = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = (await productApi.my()) || []
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function offShelf(product) {
  try {
    await ElMessageBox.confirm(`确认下架「${product.title}」？下架后其他同学将无法购买。`, '下架商品', {
      type: 'warning', confirmButtonText: '确认下架', cancelButtonText: '再想想'
    })
  } catch {
    return
  }
  try {
    await productApi.offShelf(product.id)
    ElMessage.success('已下架')
    load()
  } catch (e) {
    ElMessage.error(e.message || '下架失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-title-row">
      <div class="page-title" style="margin:0">📦 我发布的</div>
      <el-button type="primary" @click="router.push('/publish')">＋ 发布新商品</el-button>
    </div>

    <el-card shadow="never">
      <div v-loading="loading">
        <el-table :data="rows" empty-text="你还没有发布过商品">
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <div>{{ row.title }}</div>
              <div class="muted">{{ row.description || '（暂无描述）' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="110">
            <template #default="{ row }">
              <span class="price-text" v-if="row.price !== undefined && row.price !== null">¥{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="90">
            <template #default="{ row }">{{ row.category || '无' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="PRODUCT_STATUS[row.status]?.type || 'info'">
                {{ PRODUCT_STATUS[row.status]?.text || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" width="170">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="110">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" size="small" type="danger"
                         @click="offShelf(row)">下架</el-button>
              <span v-else class="muted">-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.page-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
