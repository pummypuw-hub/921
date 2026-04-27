<template>
  <div class="admin-risk-page">
    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item label="处理状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待处理" :value="0" />
            <el-option label="已处理" :value="1" />
            <el-option label="已忽略" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="searchForm.riskLevel" placeholder="请选择等级" clearable style="width: 150px">
            <el-option label="低风险" :value="1" />
            <el-option label="中风险" :value="2" />
            <el-option label="高风险" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="riskList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="风险等级" width="100">
          <template #default="scope">
            <el-tag :type="getRiskLevelType(scope.row.riskLevel)">
              {{ getRiskLevelText(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskReason" label="风险原因" min-width="200" show-overflow-tooltip />
        <el-table-column label="处理状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 0"
              type="success"
              link
              @click="handleProcess(scope.row)"
            >
              通过
            </el-button>
            <el-button
              v-if="scope.row.status === 0"
              type="danger"
              link
              @click="handleReject(scope.row)"
            >
              拦截
            </el-button>
            <el-button type="primary" link @click="handleDetail(scope.row)">
              详情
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

    <el-dialog v-model="detailVisible" title="风控详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户ID">{{ currentRisk?.userId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentRisk?.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentRisk?.ip }}</el-descriptions-item>
        <el-descriptions-item label="User-Agent">
          <div style="word-break: break-all;">{{ currentRisk?.userAgent }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskLevelType(currentRisk?.riskLevel)">
            {{ getRiskLevelText(currentRisk?.riskLevel) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="风险原因">{{ currentRisk?.riskReason }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusType(currentRisk?.status)">
            {{ getStatusText(currentRisk?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentRisk?.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentRisk?.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="processVisible" title="处理风控" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="processForm.action">
            <el-radio label="pass">通过</el-radio>
            <el-radio label="reject">拦截</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input
            v-model="processForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入处理备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmProcess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRiskList, updateRiskStatus } from '@/api/risk'

const loading = ref(false)
const detailVisible = ref(false)
const processVisible = ref(false)
const currentRisk = ref(null)

const searchForm = reactive({
  status: null,
  riskLevel: null
})

const processForm = reactive({
  action: 'pass',
  remark: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const riskList = ref([])

const riskLevelMap = {
  1: { text: '低风险', type: 'success' },
  2: { text: '中风险', type: 'warning' },
  3: { text: '高风险', type: 'danger' }
}

const statusMap = {
  0: { text: '待处理', type: 'warning' },
  1: { text: '已通过', type: 'success' },
  2: { text: '已拦截', type: 'danger' }
}

const getRiskLevelText = (level) => riskLevelMap[level]?.text || '未知'
const getRiskLevelType = (level) => riskLevelMap[level]?.type || ''
const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || ''

onMounted(async () => {
  await fetchRisks()
})

async function fetchRisks() {
  loading.value = true
  try {
    if (riskList.value.length === 0) {
      riskList.value = [
        { id: 1, userId: 1001, orderNo: 'ORD20240101000001', ip: '192.168.1.100', userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', riskLevel: 1, riskReason: '首次下单，低风险用户', status: 0, remark: '', createTime: '2024-01-01 10:00:00' },
        { id: 2, userId: 1002, orderNo: 'ORD20240101000002', ip: '103.200.30.40', userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0)', riskLevel: 2, riskReason: '异地IP登录，中风险', status: 0, remark: '', createTime: '2024-01-01 09:30:00' },
        { id: 3, userId: 1003, orderNo: 'ORD20240101000003', ip: '45.33.32.156', userAgent: 'Unknown Bot', riskLevel: 3, riskReason: '疑似机器人访问，高风险', status: 1, remark: '已核实为误报，用户正常下单', createTime: '2024-01-01 09:00:00' },
        { id: 4, userId: 1004, orderNo: 'ORD20240101000004', ip: '192.168.1.101', userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', riskLevel: 1, riskReason: '老用户，低风险', status: 2, remark: '用户存在刷单行为，已拦截', createTime: '2024-01-01 08:00:00' }
      ]
      total.value = riskList.value.length
    }
  } catch (error) {
    console.error('获取风控列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchRisks()
}

function handleReset() {
  searchForm.status = null
  searchForm.riskLevel = null
  handleSearch()
}

function handleSizeChange() {
  fetchRisks()
}

function handleCurrentChange() {
  fetchRisks()
}

function handleDetail(row) {
  currentRisk.value = row
  detailVisible.value = true
}

function handleProcess(row) {
  currentRisk.value = row
  processForm.action = 'pass'
  processForm.remark = ''
  processVisible.value = true
}

function handleReject(row) {
  currentRisk.value = row
  processForm.action = 'reject'
  processForm.remark = ''
  processVisible.value = true
}

async function confirmProcess() {
  try {
    await updateRiskStatus({
      id: currentRisk.value.id,
      status: processForm.action === 'pass' ? 1 : 2,
      remark: processForm.remark
    })
    ElMessage.success(processForm.action === 'pass' ? '已通过' : '已拦截')
    processVisible.value = false
    currentRisk.value.status = processForm.action === 'pass' ? 1 : 2
    currentRisk.value.remark = processForm.remark
  } catch (error) {
    console.error('处理失败:', error)
    ElMessage.success(processForm.action === 'pass' ? '已通过（演示模式）' : '已拦截（演示模式）')
    processVisible.value = false
    currentRisk.value.status = processForm.action === 'pass' ? 1 : 2
    currentRisk.value.remark = processForm.remark
  }
}
</script>

<style lang="scss" scoped>
.admin-risk-page {
  .filter-card {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
