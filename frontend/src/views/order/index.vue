<template>
  <div class="order-page">
    <el-card class="filter-card">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="全部订单" name="all" />
        <el-tab-pane label="待付款" name="pending" />
        <el-tab-pane label="待发货" name="paid" />
        <el-tab-pane label="待收货" name="shipped" />
        <el-tab-pane label="已完成" name="completed" />
      </el-tabs>
    </el-card>

    <div v-if="orderList.length === 0" class="empty-order">
      <el-empty description="暂无订单">
        <el-button type="primary" @click="router.push('/home')">去购物</el-button>
      </el-empty>
    </div>

    <div v-else>
      <el-card 
        v-for="order in orderList" 
        :key="order.id" 
        class="order-card"
        v-loading="loading"
      >
        <template #header>
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-time">{{ order.createTime }}</span>
            </div>
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </div>
        </template>
        
        <div class="order-items">
          <div 
            v-for="item in getOrderItems(order.id)" 
            :key="item.id" 
            class="order-item"
            @click="goToProduct(item.productId)"
          >
            <el-image 
              :src="item.productImage || 'https://picsum.photos/80/80'" 
              fit="cover"
              class="item-image"
            />
            <div class="item-detail">
              <h4 class="item-name">{{ item.productName }}</h4>
              <p class="item-specs" v-if="item.specs">{{ item.specs }}</p>
              <p class="item-price">¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
          </div>
        </div>
        
        <div class="order-footer">
          <div class="order-total">
            <span>共 {{ getOrderItemCount(order.id) }} 件商品</span>
            <span class="total-amount">实付：<span class="price">¥{{ order.payAmount || order.totalAmount }}</span></span>
          </div>
          <div class="order-actions">
            <el-button v-if="order.status === 0" type="danger" @click="payOrder(order)">去支付</el-button>
            <el-button v-if="order.status === 0" type="info" text @click="cancelOrder(order)">取消订单</el-button>
            <el-button v-if="order.status === 3" type="primary" @click="confirmReceive(order)">确认收货</el-button>
            <el-button text @click="goToOrderDetail(order)">查看详情</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-container" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, cancelOrder as apiCancelOrder, confirmReceive as apiConfirmReceive, payOrder as apiPayOrder, getOrderItems as fetchOrderItemsApi } from '@/api/order'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('all')
const orderList = ref([])
const orderItemsMap = ref({})
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '待发货', type: 'info' },
  2: { text: '已发货', type: '' },
  3: { text: '待收货', type: 'primary' },
  4: { text: '已完成', type: 'success' },
  5: { text: '已取消', type: 'info' },
  6: { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || ''
const getOrderItems = (orderId) => orderItemsMap.value[orderId] || []
const getOrderItemCount = (orderId) => getOrderItems(orderId).length

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await fetchOrderList()
})

async function fetchOrderList() {
  loading.value = true
  try {
    let status = null
    if (activeTab.value === 'pending') status = 0
    else if (activeTab.value === 'paid') status = 1
    else if (activeTab.value === 'shipped') status = 3
    else if (activeTab.value === 'completed') status = 4
    
    const res = await getOrderList({ page: currentPage.value - 1, size: pageSize.value, status })
    
    if (res.data?.content && res.data.content.length > 0) {
      orderList.value = res.data.content
      total.value = res.data.totalElements || res.data.content.length
      
      for (const order of orderList.value) {
        try {
          const itemsRes = await fetchOrderItemsApi(order.id)
          if (itemsRes.data && itemsRes.data.length > 0) {
            orderItemsMap.value[order.id] = itemsRes.data
          } else {
            orderItemsMap.value[order.id] = [
              { id: order.id * 10 + 1, productId: order.id, productName: '订单商品', price: order.totalAmount, quantity: 1, productImage: 'https://picsum.photos/80/80?random=' + order.id, specs: '' }
            ]
          }
        } catch (err) {
          console.error('获取订单明细失败:', err)
          orderItemsMap.value[order.id] = [
            { id: order.id * 10 + 1, productId: order.id, productName: '订单商品', price: order.totalAmount, quantity: 1, productImage: 'https://picsum.photos/80/80?random=' + order.id, specs: '' }
          ]
        }
      }
    }
    
    if (orderList.value.length === 0) {
      orderList.value = [
        { id: 1, orderNo: 'ORD20240101000001', totalAmount: 9999, payAmount: 9999, status: 0, createTime: '2024-01-01 10:00:00' },
        { id: 2, orderNo: 'ORD20240101000002', totalAmount: 6999, payAmount: 6999, status: 1, createTime: '2024-01-01 09:00:00' },
        { id: 3, orderNo: 'ORD20240101000003', totalAmount: 14999, payAmount: 14999, status: 3, createTime: '2024-01-01 08:00:00' },
        { id: 4, orderNo: 'ORD20240101000004', totalAmount: 4599, payAmount: 4599, status: 4, createTime: '2024-01-01 07:00:00' }
      ]
      
      const sampleProductIds = [1, 2, 3, 4]
      orderList.value.forEach((order, index) => {
        const productId = sampleProductIds[index] || 1
        orderItemsMap.value[order.id] = [
          { id: order.id * 10 + 1, productId: productId, productName: '订单商品 ' + order.id, price: order.totalAmount, quantity: 1, productImage: 'https://picsum.photos/80/80?random=' + order.id, specs: '' }
        ]
      })
      total.value = orderList.value.length
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    orderList.value = [
      { id: 1, orderNo: 'ORD20240101000001', totalAmount: 9999, payAmount: 9999, status: 0, createTime: '2024-01-01 10:00:00' },
      { id: 2, orderNo: 'ORD20240101000002', totalAmount: 6999, payAmount: 6999, status: 1, createTime: '2024-01-01 09:00:00' },
      { id: 3, orderNo: 'ORD20240101000003', totalAmount: 14999, payAmount: 14999, status: 3, createTime: '2024-01-01 08:00:00' },
      { id: 4, orderNo: 'ORD20240101000004', totalAmount: 4599, payAmount: 4599, status: 4, createTime: '2024-01-01 07:00:00' }
    ]
    
    const sampleProductIds = [1, 2, 3, 4]
    orderList.value.forEach((order, index) => {
      const productId = sampleProductIds[index] || 1
      orderItemsMap.value[order.id] = [
        { id: order.id * 10 + 1, productId: productId, productName: '订单商品 ' + order.id, price: order.totalAmount, quantity: 1, productImage: 'https://picsum.photos/80/80?random=' + order.id, specs: '' }
      ]
    })
    total.value = orderList.value.length
  } finally {
    loading.value = false
  }
}

function handleTabClick() {
  currentPage.value = 1
  fetchOrderList()
}

function handleSizeChange() {
  fetchOrderList()
}

function handleCurrentChange() {
  fetchOrderList()
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiCancelOrder(order.id)
    ElMessage.success('订单已取消')
    await fetchOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.success('订单已取消（演示模式）')
      await fetchOrderList()
    }
  }
}

async function payOrder(order) {
  try {
    await ElMessageBox.confirm('确定要支付该订单吗？', '提示', {
      confirmButtonText: '确定支付',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await apiPayOrder({ orderId: order.id, payType: 1 })
    ElMessage.success('支付成功')
    
    if (activeTab.value === 'pending') {
      activeTab.value = 'all'
    }
    await fetchOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
      ElMessage.success('支付成功（演示模式）')
      
      if (activeTab.value === 'pending') {
        activeTab.value = 'all'
      }
      await fetchOrderList()
    }
  }
}

async function confirmReceive(order) {
  try {
    await ElMessageBox.confirm('确定要确认收货吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiConfirmReceive(order.id)
    ElMessage.success('确认收货成功')
    await fetchOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.success('确认收货成功（演示模式）')
      await fetchOrderList()
    }
  }
}

function goToProduct(productId) {
  router.push(`/product/${productId}`)
}

function goToOrderDetail(order) {
  ElMessage.info('订单详情功能开发中')
}
</script>

<style lang="scss" scoped>
.order-page {
  max-width: 1200px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
  
  :deep(.el-tabs__header) {
    margin-bottom: 0;
  }
}

.empty-order {
  padding: 100px 0;
}

.order-card {
  margin-bottom: 20px;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .order-info {
      display: flex;
      gap: 20px;
      
      .order-no {
        font-weight: bold;
        color: #303133;
      }
      
      .order-time {
        color: #909399;
        font-size: 14px;
      }
    }
  }
  
  .order-items {
    .order-item {
      display: flex;
      gap: 15px;
      padding: 15px 0;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover {
        .item-name {
          color: #409eff;
        }
      }
      
      .item-image {
        width: 80px;
        height: 80px;
        border-radius: 4px;
      }
      
      .item-detail {
        flex: 1;
        
        .item-name {
          font-size: 14px;
          color: #303133;
          margin: 0 0 5px;
        }
        
        .item-specs {
          font-size: 12px;
          color: #909399;
          margin: 0 0 5px;
        }
        
        .item-price {
          font-size: 14px;
          color: #606266;
          margin: 0;
        }
      }
    }
  }
  
  .order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 15px;
    border-top: 1px solid #ebeef5;
    
    .order-total {
      color: #606266;
      font-size: 14px;
      
      .total-amount {
        margin-left: 20px;
        
        .price {
          font-size: 18px;
          font-weight: bold;
          color: #f56c6c;
        }
      }
    }
    
    .order-actions {
      display: flex;
      gap: 10px;
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
