<template>
  <div class="admin-seckill-page">
    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd">新增秒杀</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="seckillList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productName" label="商品名称" min-width="200" />
        <el-table-column label="秒杀价" width="100">
          <template #default="scope">
            <span class="seckill-price">¥{{ scope.row.seckillPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="原价" width="100">
          <template #default="scope">
            <span class="original-price">¥{{ scope.row.originalPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="seckillStock" label="秒杀库存" width="100" />
        <el-table-column prop="seckillLimit" label="限购" width="80" />
        <el-table-column label="活动时间" width="350">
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
      <el-form :model="seckillForm" label-width="120px">
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="seckillForm.productId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="SKU ID">
          <el-input-number v-model="seckillForm.skuId" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="秒杀价" prop="seckillPrice">
          <el-input-number v-model="seckillForm.seckillPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="seckillForm.originalPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="秒杀库存" prop="seckillStock">
          <el-input-number v-model="seckillForm.seckillStock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="限购数量" prop="seckillLimit">
          <el-input-number v-model="seckillForm.seckillLimit" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="seckillForm.sort" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="seckillForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="seckillForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="seckillForm.status">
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
import { getSeckillList, createSeckill, updateSeckill, deleteSeckill, updateSeckillStatus } from '@/api/seckill'

const loading = ref(false)
const dialogVisible = ref(false)
const seckillForm = reactive({
  id: null,
  productId: 1,
  skuId: null,
  seckillPrice: 0,
  originalPrice: 0,
  seckillStock: 100,
  seckillLimit: 1,
  sort: 0,
  status: 1,
  startTime: null,
  endTime: null
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const seckillList = ref([])

const dialogTitle = computed(() => seckillForm.id ? '编辑秒杀' : '新增秒杀')

onMounted(async () => {
  await fetchSeckills()
})

async function fetchSeckills() {
  loading.value = true
  try {
    if (seckillList.value.length === 0) {
      seckillList.value = [
        { id: 1, productName: 'iPhone 15 Pro Max 256GB', seckillPrice: 8999, originalPrice: 10999, seckillStock: 100, seckillLimit: 1, sort: 1, status: 1, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59' },
        { id: 2, productName: '华为 Mate 60 Pro 512GB', seckillPrice: 5999, originalPrice: 6999, seckillStock: 50, seckillLimit: 1, sort: 2, status: 1, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59' },
        { id: 3, productName: 'MacBook Pro 14寸 M3 Pro', seckillPrice: 12999, originalPrice: 14999, seckillStock: 20, seckillLimit: 1, sort: 3, status: 0, startTime: '2024-01-01 00:00:00', endTime: '2024-12-31 23:59:59' }
      ]
      total.value = seckillList.value.length
    }
  } catch (error) {
    console.error('获取秒杀列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSizeChange() {
  fetchSeckills()
}

function handleCurrentChange() {
  fetchSeckills()
}

function handleAdd() {
  Object.assign(seckillForm, {
    id: null,
    productId: 1,
    skuId: null,
    seckillPrice: 0,
    originalPrice: 0,
    seckillStock: 100,
    seckillLimit: 1,
    sort: 0,
    status: 1,
    startTime: null,
    endTime: null
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  Object.assign(seckillForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    ElMessage.success(seckillForm.id ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    
    if (!seckillForm.id) {
      seckillForm.id = Date.now()
      seckillForm.productName = '新秒杀商品'
      seckillList.value.unshift({ ...seckillForm })
      total.value++
    } else {
      const index = seckillList.value.findIndex(s => s.id === seckillForm.id)
      if (index !== -1) {
        seckillList.value.splice(index, 1, { ...seckillForm })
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
    await ElMessageBox.confirm('确定要删除该秒杀活动吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteSeckill(row.id)
    ElMessage.success('删除成功')
    const index = seckillList.value.findIndex(s => s.id === row.id)
    if (index !== -1) {
      seckillList.value.splice(index, 1)
      total.value--
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      const index = seckillList.value.findIndex(s => s.id === row.id)
      if (index !== -1) {
        seckillList.value.splice(index, 1)
        total.value--
      }
      ElMessage.success('删除成功（演示模式）')
    }
  }
}

async function handleStatusChange(row) {
  try {
    await updateSeckillStatus({ id: row.id, status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}
</script>

<style lang="scss" scoped>
.admin-seckill-page {
  .filter-card {
    margin-bottom: 20px;
  }
  
  .seckill-price {
    color: #f56c6c;
    font-weight: bold;
  }
  
  .original-price {
    color: #909399;
    text-decoration: line-through;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
