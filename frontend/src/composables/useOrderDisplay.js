import { productApi } from '@/api'

/**
 * 订单接口只返回 productId / sellerId / buyerId，不含商品名与价格。
 * 这里为每条订单补充商品标题、价格、卖家用户名（尽力而为，失败不影响列表）。
 */
export async function enrichOrders(orders) {
  if (!orders || orders.length === 0) return []

  const details = await Promise.all(
    orders.map(async (o) => {
      try {
        return await productApi.detail(o.productId)
      } catch {
        return null
      }
    })
  )

  return orders.map((o, i) => {
    const p = details[i]
    return {
      ...o,
      goodsTitle: p?.title || `商品 #${o.productId}`,
      goodsPrice: p?.price,
      goodsCategory: p?.category || ''
    }
  })
}

export function formatTime(iso) {
  if (!iso) return '-'
  return iso.replace('T', ' ').slice(0, 19)
}

export const ORDER_STATUS = {
  PENDING: { text: '待确认', type: 'warning' },
  CONFIRMED: { text: '已确认', type: 'primary' },
  COMPLETED: { text: '已完成', type: 'success' },
  CANCELLED: { text: '已取消', type: 'info' }
}

export const PRODUCT_STATUS = {
  0: { text: '在售', type: 'success' },
  1: { text: '已售出', type: 'info' },
  2: { text: '已下架', type: 'warning' }
}
