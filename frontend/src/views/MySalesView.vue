<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api'
import { enrichOrders, formatTime, ORDER_STATUS } from '@/composables/useOrderDisplay'

const rows = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const orders = await orderApi.mySales()
    rows.value = await enrichOrders(orders)
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function confirmOrder(order) {
  try {
    await ElMessageBox.confirm(
      `确认卖出「${order.goodsTitle}」给买家 ID ${order.buyerId}？`,
      '卖家确认',
      { type: 'warning', confirmButtonText: '确认成交', cancelButtonText: '再想想' }
    )
  } catch {
    return
  }
  try {
    await orderApi.confirm(order.id)
    ElMessage.success('已确认，等待买家收货')
    load()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm(`确认取消订单 #${order.id}（${order.goodsTitle}）？商品将恢复在售。`, '取消订单', {
      type: 'warning', confirmButtonText: '确认取消', cancelButtonText: '再想想'
    })
  } catch {
    return
  }
  try {
    await orderApi.cancel(order.id)
    ElMessage.success('订单已取消，商品恢复在售')
    load()
  } catch (e) {
    ElMessage.error(e.message || '取消失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-title">💰 我卖出的</div>

    <el-card shadow="never">
      <div v-loading="loading">
        <el-table :data="rows" empty-text="暂无出售记录">
          <el-table-column label="订单号" width="90">
            <template #default="{ row }">#{{ row.id }}</template>
          </el-table-column>
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <div>{{ row.goodsTitle }}</div>
              <div class="muted" v-if="row.goodsCategory">分类：{{ row.goodsCategory }}</div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="100">
            <template #default="{ row }">
              <span class="price-text" v-if="row.goodsPrice !== undefined && row.goodsPrice !== null">¥{{ row.goodsPrice }}</span>
              <span v-else class="muted">-</span>
            </template>
          </el-table-column>
          <el-table-column label="买家" width="100">
            <template #default="{ row }">ID {{ row.buyerId }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="ORDER_STATUS[row.status]?.type || 'info'">
                {{ ORDER_STATUS[row.status]?.text || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="下单时间" width="170">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="170">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button size="small" type="primary" @click="confirmOrder(row)">确认成交</el-button>
                <el-button size="small" type="danger" @click="cancelOrder(row)">取消</el-button>
              </template>
              <span v-else class="muted">-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>
