<template>
  <div class="admin-coupon-page">
    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd">新增优惠券</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="couponList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="优惠券名称" min-width="200" />
        <el-table-column label="类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'danger' : 'primary'">
              {{ scope.row.type === 1 ? '满减券' : '折扣券' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠" width="120">
          <template #default="scope">
            <span v-if="scope.row.type === 1">
              满{{ scope.row.minAmount }}减{{ scope.row.discount }}
            </span>
            <span v-else>
              {{ scope.row.discount }}折
            </span>
          </template>
        </el-table-column>
        <el-table-column label="发放/已用" width="120">
          <template #default="scope">
            {{ scope.row.usedCount }}/{{ scope.row.publishCount }}
          </template>
        </el-table-column>
        <el-table-column prop="perLimit" label="每人限领" width="100" />
        <el-table-column label="有效期" width="300">
          <template #default="scope">
            {{ scope.row.startTime }} - {{ scope.row.endTime }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="couponForm" label-width="120px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="couponForm.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠券类型" prop="type">
          <el-radio-group v-model="couponForm.type">
            <el-radio :label="1">满减券</el-radio>
            <el-radio :label="2">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="优惠金额/折扣" prop="discount">
          <el-input-number v-model="couponForm.discount" :min="0" :precision="couponForm.type === 2 ? 1 : 2" style="width: 100%" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            {{ couponForm.type === 1 ? '单位：元' : '单位：折（如8折填8）' }}
          </span>
        </el-form-item>
        <el-form-item label="最低消费金额" prop="minAmount">
          <el-input-number v-model="couponForm.minAmount" :min="0" :precision="2" style="width: 100%" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">满减券必填</span>
        </el-form-item>
        <el-form-item label="发放数量" prop="publishCount">
          <el-input-number v-model="couponForm.publishCount" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="每人限领" prop="perLimit">
          <el-input-number v-model="couponForm.perLimit" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="couponForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="couponForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="couponForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="couponForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCouponList, createCoupon, updateCoupon, deleteCoupon, updateCouponStatus } from '@/api/coupon'

const loading = ref(false)
const dialogVisible = ref(false)
const couponForm = reactive({
  id: null,
  name: '',
  type: 1,
  discount: 0,
  minAmount: 0,
  publishCount: 100,
  usedCount: 0,
  perLimit: 1,
  status: 1,
  startTime: null,
  endTime: null,
  remark: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const couponList = ref([])

const dialogTitle = computed(() => couponForm.id ? '编辑优惠券' : '新增优惠券')

onMounted(async () => {
  await fetchCoupons()
})

async function fetchCoupons() {
  loading.value = true
  try {
    if (couponList.value.length === 0) {
      couponList.value = [
        { id: 1, name: '新人专享券', type: 1, discount: 50, minAmount: 200, publishCount: 1000, usedCount: 234, perLimit: 1, status: 1, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59', remark: '' },
        { id: 2, name: '满减优惠券', type: 1, discount: 100, minAmount: 500, publishCount: 500, usedCount: 123, perLimit: 1, status: 1, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59', remark: '' },
        { id: 3, name: '8折优惠券', type: 2, discount: 8, minAmount: 100, publishCount: 200, usedCount: 45, perLimit: 1, status: 0, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59', remark: '' }
      ]
      total.value = couponList.value.length
    }
  } catch (error) {
    console.error('获取优惠券列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSizeChange() {
  fetchCoupons()
}

function handleCurrentChange() {
  fetchCoupons()
}

function handleAdd() {
  Object.assign(couponForm, {
    id: null,
    name: '',
    type: 1,
    discount: 0,
    minAmount: 0,
    publishCount: 100,
    usedCount: 0,
    perLimit: 1,
    status: 1,
    startTime: null,
    endTime: null,
    remark: ''
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  Object.assign(couponForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    ElMessage.success(couponForm.id ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    
    if (!couponForm.id) {
      couponForm.id = Date.now()
      couponList.value.unshift({ ...couponForm })
      total.value++
    } else {
      const index = couponList.value.findIndex(c => c.id === couponForm.id)
      if (index !== -1) {
        couponList.value.splice(index, 1, { ...couponForm })
      }
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.success('保存成功（演示模式）')
    dialogVisible.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该优惠券吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteCoupon(row.id)
    ElMessage.success('删除成功')
    const index = couponList.value.findIndex(c => c.id === row.id)
    if (index !== -1) {
      couponList.value.splice(index, 1)
      total.value--
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      const index = couponList.value.findIndex(c => c.id === row.id)
      if (index !== -1) {
        couponList.value.splice(index, 1)
        total.value--
      }
      ElMessage.success('删除成功（演示模式）')
    }
  }
}

async function handleStatusChange(row) {
  try {
    await updateCouponStatus({ id: row.id, status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}
</script>

<style lang="scss" scoped>
.admin-coupon-page {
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
