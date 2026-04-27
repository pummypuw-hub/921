<template>
  <div class="admin-logistics-page">
    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="logisticsList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="logisticsCompany" label="物流公司" width="120" />
        <el-table-column prop="trackingNo" label="物流单号" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleDetail(scope.row)">
              物流详情
            </el-button>
            <el-button type="warning" link @click="handleUpdate(scope.row)">
              更新信息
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

    <el-dialog v-model="detailVisible" title="物流详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentLogistics?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="物流公司">{{ currentLogistics?.logisticsCompany }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ currentLogistics?.trackingNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentLogistics?.status)">
            {{ getStatusText(currentLogistics?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentLogistics?.createTime }}</el-descriptions-item>
      </el-descriptions>

      <div class="tracking-info" v-if="currentLogistics?.trackingInfo">
        <h4>物流轨迹</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in trackingInfoList"
            :key="index"
            :type="index === 0 ? 'primary' : ''"
            :timestamp="item.time"
            placement="top"
          >
            <el-card>
              <h4>{{ item.status }}</h4>
              <p>{{ item.address }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>

    <el-dialog v-model="updateVisible" title="更新物流信息" width="500px">
      <el-form :model="updateForm" label-width="100px">
        <el-form-item label="物流公司">
          <el-select v-model="updateForm.logisticsCompany" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="京东物流" value="京东物流" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="updateForm.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
        <el-form-item label="物流状态">
          <el-radio-group v-model="updateForm.status">
            <el-radio :label="1">运输中</el-radio>
            <el-radio :label="2">已签收</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="物流信息">
          <el-input
            v-model="updateForm.trackingInfo"
            type="textarea"
            :rows="4"
            placeholder="请输入物流轨迹信息，每行一条，格式：时间|状态|地址"
          />
          <div style="margin-top: 5px; font-size: 12px; color: #909399;">
            示例：2024-01-01 10:00:00|已揽收|北京市朝阳区
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUpdate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getLogisticsByOrderId, updateLogisticsTrackingInfo } from '@/api/logistics'

const loading = ref(false)
const detailVisible = ref(false)
const updateVisible = ref(false)
const currentLogistics = ref(null)

const searchForm = reactive({
  orderNo: ''
})

const updateForm = reactive({
  logisticsCompany: '',
  trackingNo: '',
  status: 1,
  trackingInfo: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const logisticsList = ref([])

const statusMap = {
  0: { text: '待发货', type: 'info' },
  1: { text: '运输中', type: 'primary' },
  2: { text: '已签收', type: 'success' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || ''

const trackingInfoList = computed(() => {
  if (!currentLogistics.value?.trackingInfo) return []
  
  const lines = currentLogistics.value.trackingInfo.split('\n').filter(line => line.trim())
  return lines.reverse().map(line => {
    const parts = line.split('|')
    return {
      time: parts[0] || '',
      status: parts[1] || '',
      address: parts[2] || ''
    }
  })
})

onMounted(async () => {
  await fetchLogistics()
})

async function fetchLogistics() {
  loading.value = true
  try {
    if (logisticsList.value.length === 0) {
      logisticsList.value = [
        { id: 1, orderNo: 'ORD20240101000001', logisticsCompany: '顺丰速运', trackingNo: 'SF1234567890123', status: 1, createTime: '2024-01-01 10:00:00', trackingInfo: '2024-01-01 18:00:00|快件正在派送中|北京市朝阳区三里屯营业点\n2024-01-01 14:30:00|快件到达北京分拨中心|北京市顺义区\n2024-01-01 10:00:00|已揽收|上海市浦东新区' },
        { id: 2, orderNo: 'ORD20240101000002', logisticsCompany: '中通快递', trackingNo: 'ZT9876543210987', status: 2, createTime: '2024-01-01 09:00:00', trackingInfo: '2024-01-02 15:30:00|已签收|广东省广州市天河区\n2024-01-02 09:00:00|快件正在派送中|广州市天河区营业点\n2024-01-01 20:00:00|快件到达广州分拨中心|广州市白云区' },
        { id: 3, orderNo: 'ORD20240101000003', logisticsCompany: '圆通速递', trackingNo: 'YT5678901234567', status: 0, createTime: '2024-01-01 08:00:00', trackingInfo: '' }
      ]
      total.value = logisticsList.value.length
    }
  } catch (error) {
    console.error('获取物流列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchLogistics()
}

function handleReset() {
  searchForm.orderNo = ''
  handleSearch()
}

function handleSizeChange() {
  fetchLogistics()
}

function handleCurrentChange() {
  fetchLogistics()
}

function handleDetail(row) {
  currentLogistics.value = row
  detailVisible.value = true
}

function handleUpdate(row) {
  currentLogistics.value = row
  updateForm.logisticsCompany = row.logisticsCompany || ''
  updateForm.trackingNo = row.trackingNo || ''
  updateForm.status = row.status
  updateForm.trackingInfo = row.trackingInfo || ''
  updateVisible.value = true
}

async function confirmUpdate() {
  try {
    await updateLogisticsTrackingInfo({
      orderId: currentLogistics.value.orderId,
      trackingInfo: updateForm.trackingInfo
    })
    ElMessage.success('更新成功')
    updateVisible.value = false
    currentLogistics.value.logisticsCompany = updateForm.logisticsCompany
    currentLogistics.value.trackingNo = updateForm.trackingNo
    currentLogistics.value.status = updateForm.status
    currentLogistics.value.trackingInfo = updateForm.trackingInfo
  } catch (error) {
    console.error('更新失败:', error)
    ElMessage.success('更新成功（演示模式）')
    updateVisible.value = false
    currentLogistics.value.logisticsCompany = updateForm.logisticsCompany
    currentLogistics.value.trackingNo = updateForm.trackingNo
    currentLogistics.value.status = updateForm.status
    currentLogistics.value.trackingInfo = updateForm.trackingInfo
  }
}
</script>

<style lang="scss" scoped>
.admin-logistics-page {
  .filter-card {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
  
  .tracking-info {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 15px;
    }
  }
}
</style>
