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
    const orders = await orderApi.myOrders()
    rows.value = await enrichOrders(orders)
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm(`确认取消订单 #${order.id}（${order.goodsTitle}）？`, '取消订单', {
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

async function completeOrder(order) {
  try {
    await ElMessageBox.confirm(`确认已收到「${order.goodsTitle}」？确认后交易完成。`, '确认收货', {
      type: 'info', confirmButtonText: '确认收货', cancelButtonText: '再等等'
    })
  } catch {
    return
  }
  try {
    await orderApi.complete(order.id)
    ElMessage.success('交易完成！')
    load()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-title">📋 我买到的</div>

    <el-card shadow="never">
      <div v-loading="loading">
        <el-table :data="rows" empty-text="暂无购买记录">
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
          <el-table-column label="卖家" width="100">
            <template #default="{ row }">ID {{ row.sellerId }}</template>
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
          <el-table-column label="操作" width="130">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PENDING'" size="small" type="danger"
                         @click="cancelOrder(row)">取消</el-button>
              <el-button v-if="row.status === 'CONFIRMED'" size="small" type="primary"
                         @click="completeOrder(row)">确认收货</el-button>
              <span v-if="row.status !== 'PENDING' && row.status !== 'CONFIRMED'" class="muted">-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>
