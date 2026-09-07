<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productApi, orderApi } from '@/api'
import { isLoggedIn } from '@/store/auth'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

const filters = reactive({ keyword: '', category: '' })
const products = ref([])
const loading = ref(false)
const page = ref(1)
const size = 12
const mine = ref(new Set()) // 我发布的商品 id（登录后用于隐藏“购买”）

const STATUS_TEXT = { 0: '在售', 1: '已售', 2: '已下架' }

async function loadMine() {
  if (!isLoggedIn()) {
    mine.value = new Set()
    return
  }
  try {
    const list = await productApi.my()
    mine.value = new Set(list.map((p) => p.id))
  } catch {
    mine.value = new Set()
  }
}

async function loadProducts(resetPage = false) {
  if (resetPage) page.value = 1
  loading.value = true
  try {
    const params = {
      page: page.value,
      size,
      keyword: filters.keyword.trim(),
      category: filters.category.trim()
    }
    const hasFilter = params.keyword || params.category
    const list = hasFilter ? await productApi.search(params) : await productApi.list(page.value, size)
    products.value = list || []
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
    await loadMine()
  }
}

function prevPage() {
  if (page.value <= 1) return
  page.value -= 1
  loadProducts()
}

async function nextPage() {
  page.value += 1
  const before = products.value.length
  await loadProducts()
  // 后端不返回 total：翻到空页视为已到最后一页，回退
  if (products.value.length === 0 && before > 0) {
    page.value -= 1
    loadProducts()
    ElMessage.info('已经是最后一页了')
  }
}

function doSearch() {
  loadProducts(true)
}

onMounted(() => {
  loadProducts(true)
})

async function buy(product) {
  if (!isLoggedIn()) {
    ElMessage.warning('请先登录再购买')
    router.push({ path: '/login', query: { redirect: '/' } })
    return
  }
  if (mine.value.has(product.id)) {
    ElMessage.warning('不能购买自己发布的商品')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认购买「${product.title}」，价格 ¥${product.price}？`,
      '下单确认',
      { confirmButtonText: '确认下单', cancelButtonText: '再想想', type: 'warning' }
    )
  } catch {
    return // 用户取消
  }
  try {
    await orderApi.place(product.id)
    ElMessage.success('下单成功，等待卖家确认')
    loadProducts()
  } catch (e) {
    ElMessage.error(e.message || '下单失败')
  }
}
</script>

<template>
  <div class="page">
    <div class="page-title">商品市场</div>

    <el-card shadow="never" class="filter-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称 / 描述"
                  clearable style="width: 260px" @keyup.enter="doSearch" />
        <el-input v-model="filters.category" placeholder="分类筛选（数码 / 教材 / 生活…）"
                  clearable style="width: 200px" @keyup.enter="doSearch" />
        <el-button type="primary" :icon="Search" @click="doSearch">查询</el-button>
      </div>
    </el-card>

    <el-row :gutter="16" v-loading="loading" class="product-grid">
      <el-col v-for="p in products" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card shadow="hover" class="product-card">
          <div class="p-title">{{ p.title }}</div>
          <div class="p-desc">{{ p.description || '（暂无描述）' }}</div>
          <div class="p-meta muted">
            分类：{{ p.category || '无' }}
            <el-tag v-if="mine.has(p.id)" size="small" type="warning">我的商品</el-tag>
            <el-tag v-else-if="p.status !== 0" size="small" type="info">{{ STATUS_TEXT[p.status] }}</el-tag>
          </div>
          <div class="p-bottom">
            <span class="price-text">¥{{ p.price }}</span>
            <el-button v-if="!mine.has(p.id) && p.status === 0" type="primary" size="small"
                       @click="buy(p)">购买</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && products.length === 0" description="暂无商品，换个关键词试试" />

    <div class="pager" v-if="products.length > 0">
      <el-button :disabled="page <= 1" @click="prevPage">上一页</el-button>
      <span class="muted">第 {{ page }} 页</span>
      <el-button @click="nextPage">下一页</el-button>
    </div>
  </div>
</template>

<style scoped>
.filter-card {
  margin-bottom: 16px;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.product-grid {
  row-gap: 16px;
}

.product-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.p-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.p-desc {
  color: #909399;
  font-size: 13px;
  margin: 8px 0;
  min-height: 36px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.p-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
}

.p-bottom {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pager {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
}
</style>
