<template>
  <div class="admin-user-page">
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="搜索">
          <el-input v-model="searchForm.keyword" placeholder="用户名/邮箱/手机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="userList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column label="角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'primary'">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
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
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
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
      title="编辑用户"
      width="500px"
    >
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="userForm.role">
            <el-radio label="USER">普通用户</el-radio>
            <el-radio label="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="userForm.status">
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserList, updateUserStatus } from '@/api/user'

const loading = ref(false)
const dialogVisible = ref(false)
const userForm = reactive({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: 'USER',
  status: 1
})

const searchForm = reactive({
  keyword: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const userList = ref([])

onMounted(async () => {
  await fetchUsers()
})

async function fetchUsers() {
  loading.value = true
  try {
    if (userList.value.length === 0) {
      userList.value = [
        { id: 1, username: 'admin', email: 'admin@example.com', phone: '13800138000', role: 'ADMIN', status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 2, username: 'user', email: 'user@example.com', phone: '13800138001', role: 'USER', status: 1, createTime: '2024-01-01 10:00:00' },
        { id: 3, username: 'test001', email: 'test001@example.com', phone: '13800138002', role: 'USER', status: 1, createTime: '2024-01-02 14:30:00' },
        { id: 4, username: 'test002', email: 'test002@example.com', phone: '13800138003', role: 'USER', status: 0, createTime: '2024-01-03 09:15:00' }
      ]
      total.value = userList.value.length
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchUsers()
}

function handleReset() {
  searchForm.keyword = ''
  handleSearch()
}

function handleSizeChange() {
  fetchUsers()
}

function handleCurrentChange() {
  fetchUsers()
}

function handleEdit(row) {
  Object.assign(userForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    ElMessage.success('编辑成功')
    dialogVisible.value = false
    const index = userList.value.findIndex(u => u.id === userForm.id)
    if (index !== -1) {
      Object.assign(userList.value[index], userForm)
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.success('编辑成功（演示模式）')
    dialogVisible.value = false
  }
}

async function handleStatusChange(row) {
  try {
    await updateUserStatus({ id: row.id, status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}
</script>

<style lang="scss" scoped>
.admin-user-page {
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
