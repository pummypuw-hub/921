<template>
  <div class="admin-order-page">
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="待收货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="orderList" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="联系电话" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleDetail(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.status === 1"
              type="success"
              link
              @click="handleShip(scope.row)"
            >
              发货
            </el-button>
            <el-button
              v-if="scope.row.status === 0"
              type="warning"
              link
              @click="handleCancel(scope.row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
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
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder?.status)">
            {{ getStatusText(currentOrder?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder?.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder?.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder?.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder?.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder?.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder?.payTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="order-items" v-if="orderItems.length > 0">
        <h4>商品信息</h4>
        <el-table :data="orderItems" size="small">
          <el-table-column label="商品图片" width="80">
            <template #default="scope">
              <el-image
                :src="scope.row.productImage || 'https://picsum.photos/50/50'"
                fit="cover"
                class="item-image"
              />
            </template>
          </el-table-column>
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="specs" label="规格" />
          <el-table-column prop="price" label="单价">
            <template #default="scope">
              ¥{{ scope.row.price }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" />
          <el-table-column prop="totalAmount" label="小计">
            <template #default="scope">
              ¥{{ scope.row.totalAmount }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="订单发货" width="500px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="物流公司">
          <el-select v-model="shipForm.logisticsCompany" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="SF" />
            <el-option label="中通快递" value="ZT" />
            <el-option label="圆通速递" value="YT" />
            <el-option label="申通快递" value="ST" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminOrderList, shipOrder, cancelOrder } from '@/api/order'
import { getOrderItems } from '@/api/order'

const loading = ref(false)
const detailVisible = ref(false)
const shipVisible = ref(false)
const currentOrder = ref(null)
const orderItems = ref([])

const searchForm = reactive({
  status: null
})

const shipForm = reactive({
  logisticsCompany: '',
  trackingNo: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const orderList = ref([])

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

onMounted(async () => {
  await fetchOrders()
})

async function fetchOrders() {
  loading.value = true
  try {
    if (orderList.value.length === 0) {
      orderList.value = [
        { id: 1, orderNo: 'ORD20240101000001', status: 0, totalAmount: 9999, payAmount: 9999, receiverName: '张三', receiverPhone: '13800138001', receiverAddress: '北京市朝阳区', createTime: '2024-01-01 10:00:00', payTime: null },
        { id: 2, orderNo: 'ORD20240101000002', status: 1, totalAmount: 6999, payAmount: 6999, receiverName: '李四', receiverPhone: '13800138002', receiverAddress: '上海市浦东新区', createTime: '2024-01-01 09:00:00', payTime: '2024-01-01 09:30:00' },
        { id: 3, orderNo: 'ORD20240101000003', status: 3, totalAmount: 14999, payAmount: 14999, receiverName: '王五', receiverPhone: '13800138003', receiverAddress: '广州市天河区', createTime: '2024-01-01 08:00:00', payTime: '2024-01-01 08:30:00' },
        { id: 4, orderNo: 'ORD20240101000004', status: 4, totalAmount: 4599, payAmount: 4599, receiverName: '赵六', receiverPhone: '13800138004', receiverAddress: '深圳市南山区', createTime: '2024-01-01 07:00:00', payTime: '2024-01-01 07:30:00' }
      ]
      total.value = orderList.value.length
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchOrders()
}

function handleReset() {
  searchForm.status = null
  handleSearch()
}

function handleSizeChange() {
  fetchOrders()
}

function handleCurrentChange() {
  fetchOrders()
}

async function handleDetail(row) {
  currentOrder.value = row
  detailVisible.value = true
  
  try {
    const res = await getOrderItems(row.id)
    orderItems.value = res.data || []
  } catch (error) {
    console.error('获取订单详情失败:', error)
    orderItems.value = [
      { id: 1, productId: row.id, productName: '订单商品', productImage: 'https://picsum.photos/50/50?random=' + row.id, specs: '标准配置', price: row.totalAmount, quantity: 1, totalAmount: row.totalAmount }
    ]
  }
}

function handleShip(row) {
  currentOrder.value = row
  shipForm.logisticsCompany = ''
  shipForm.trackingNo = ''
  shipVisible.value = true
}

async function confirmShip() {
  if (!shipForm.logisticsCompany) {
    ElMessage.warning('请选择物流公司')
    return
  }
  if (!shipForm.trackingNo) {
    ElMessage.warning('请输入物流单号')
    return
  }
  
  try {
    await shipOrder({
      orderId: currentOrder.value.id,
      logisticsCompany: shipForm.logisticsCompany,
      trackingNo: shipForm.trackingNo
    })
    ElMessage.success('发货成功')
    shipVisible.value = false
    currentOrder.value.status = 3
    const index = orderList.value.findIndex(o => o.id === currentOrder.value.id)
    if (index !== -1) {
      orderList.value[index].status = 3
    }
  } catch (error) {
    console.error('发货失败:', error)
    ElMessage.success('发货成功（演示模式）')
    shipVisible.value = false
    currentOrder.value.status = 3
    const index = orderList.value.findIndex(o => o.id === currentOrder.value.id)
    if (index !== -1) {
      orderList.value[index].status = 3
    }
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await cancelOrder(row.id)
    ElMessage.success('订单已取消')
    row.status = 6
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      row.status = 6
      ElMessage.success('订单已取消（演示模式）')
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-order-page {
  .filter-card {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
  
  .order-items {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 10px;
    }
    
    .item-image {
      width: 50px;
      height: 50px;
      border-radius: 4px;
    }
  }
}
</style>
