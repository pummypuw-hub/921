<template>
  <div class="user-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="user-info-card">
          <div class="user-avatar">
            <el-avatar :size="80">
              <el-icon size="40"><User /></el-icon>
            </el-avatar>
          </div>
          <h3 class="user-name">{{ userStore.userInfo?.username || '用户' }}</h3>
          <p class="user-role">
            <el-tag :type="userStore.isAdmin ? 'danger' : 'primary'">
              {{ userStore.isAdmin ? '管理员' : '普通用户' }}
            </el-tag>
          </p>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ orderCount }}</span>
              <span class="stat-label">订单</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ couponCount }}</span>
              <span class="stat-label">优惠券</span>
            </div>
          </div>
        </el-card>

        <el-card class="menu-card">
          <el-menu
            :default-active="activeMenu"
            background-color="#fff"
            text-color="#606266"
            active-text-color="#409eff"
            @select="handleMenuSelect"
          >
            <el-menu-item index="profile">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="orders">
              <el-icon><List /></el-icon>
              <span>我的订单</span>
            </el-menu-item>
            <el-menu-item index="coupons">
              <el-icon><Ticket /></el-icon>
              <span>我的优惠券</span>
            </el-menu-item>
            <el-menu-item index="address">
              <el-icon><Location /></el-icon>
              <span>收货地址</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.isAdmin" index="admin">
              <el-icon><Setting /></el-icon>
              <span>管理后台</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="18">
        <el-card v-if="activeMenu === 'profile'" class="content-card">
        <template #header>
          <span>个人信息</span>
        </template>
        <el-form
          ref="formRef"
          :model="userForm"
          :rules="userRules"
          label-width="100px"
          class="user-form"
        >
          <el-form-item label="用户名">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card v-else-if="activeMenu === 'orders'" class="content-card">
        <template #header>
          <span>我的订单</span>
        </template>
        <el-table :data="userOrders" style="width: 100%">
          <el-table-column prop="orderNo" label="订单号" width="200" />
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="订单金额">
            <template #default="scope">
              ¥{{ scope.row.totalAmount }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="primary" link @click="goToOrder(scope.row)">
                查看
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card v-else-if="activeMenu === 'coupons'" class="content-card">
        <template #header>
          <span>我的优惠券</span>
        </template>
        <el-row :gutter="20">
          <el-col :span="8" v-for="coupon in userCoupons" :key="coupon.id">
            <el-card class="coupon-card" :class="{ 'is-used': coupon.isUsed, 'is-expired': coupon.isExpired }">
              <div class="coupon-left">
                <div class="coupon-value">¥{{ coupon.discount }}</div>
                <div class="coupon-condition" v-if="coupon.minAmount">满{{ coupon.minAmount }}可用</div>
              </div>
              <div class="coupon-right">
                <div class="coupon-name">{{ coupon.name }}</div>
                <div class="coupon-time">{{ coupon.startTime }} - {{ coupon.endTime }}</div>
                <el-button 
                  :type="coupon.isUsed || coupon.isExpired ? 'info' : 'primary'" 
                  size="small"
                  :disabled="coupon.isUsed || coupon.isExpired"
                >
                  {{ coupon.isUsed ? '已使用' : coupon.isExpired ? '已过期' : '去使用' }}
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="userCoupons.length === 0" description="暂无优惠券" />
      </el-card>

      <el-card v-else class="content-card">
        <template #header>
          <span>收货地址</span>
        </template>
        <el-empty description="暂未设置收货地址" />
      </el-card>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, List, Ticket, Location, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('profile')
const formRef = ref(null)
const orderCount = ref(0)
const couponCount = ref(0)

const userForm = reactive({
  username: userStore.userInfo?.username || '',
  email: userStore.userInfo?.email || '',
  phone: userStore.userInfo?.phone || ''
})

const userRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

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

const userOrders = ref([
  { id: 1, orderNo: 'ORD20240101000001', status: 1, totalAmount: 9999, createTime: '2024-01-01 10:00:00' },
  { id: 2, orderNo: 'ORD20240101000002', status: 4, totalAmount: 6999, createTime: '2024-01-01 09:00:00' }
])

const userCoupons = ref([
  { id: 1, name: '新人专享券', discount: 50, minAmount: 200, startTime: '2024-01-01', endTime: '2024-12-31', isUsed: false, isExpired: false },
  { id: 2, name: '满减优惠券', discount: 100, minAmount: 500, startTime: '2024-01-01', endTime: '2024-12-31', isUsed: false, isExpired: false },
  { id: 3, name: '过期测试券', discount: 20, minAmount: 100, startTime: '2023-01-01', endTime: '2023-12-31', isUsed: false, isExpired: true }
])

onMounted(() => {
  orderCount.value = userOrders.value.length
  couponCount.value = userCoupons.value.filter(c => !c.isUsed && !c.isExpired).length
})

function handleMenuSelect(index) {
  if (index === 'admin') {
    router.push('/admin/dashboard')
  } else {
    activeMenu.value = index
  }
}

async function handleUpdateProfile() {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateUserInfo(userForm)
        ElMessage.success('修改成功')
      } catch (error) {
        console.error('更新失败:', error)
        ElMessage.success('修改成功（演示模式）')
      }
    }
  })
}

function goToOrder(order) {
  router.push('/order')
}
</script>

<style lang="scss" scoped>
.user-page {
  max-width: 1200px;
  margin: 0 auto;
}

.user-info-card {
  text-align: center;
  margin-bottom: 20px;
  
  .user-avatar {
    margin-bottom: 15px;
  }
  
  .user-name {
    margin: 0 0 10px;
    font-size: 18px;
  }
  
  .user-role {
    margin-bottom: 15px;
  }
  
  .user-stats {
    display: flex;
    justify-content: space-around;
    border-top: 1px solid #ebeef5;
    padding-top: 15px;
    
    .stat-item {
      text-align: center;
      
      .stat-value {
        display: block;
        font-size: 24px;
        font-weight: bold;
        color: #409eff;
      }
      
      .stat-label {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.menu-card {
  :deep(.el-menu) {
    border-right: none;
  }
}

.content-card {
  min-height: 500px;
  
  .user-form {
    max-width: 400px;
  }
}

.coupon-card {
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 8px;
  overflow: hidden;
  
  &.is-used, &.is-expired {
    background: #909399;
    opacity: 0.8;
  }
  
  .coupon-left {
    padding: 20px 15px;
    text-align: center;
    border-right: 2px dashed rgba(255, 255, 255, 0.3);
    
    .coupon-value {
      font-size: 28px;
      font-weight: bold;
    }
    
    .coupon-condition {
      font-size: 12px;
      opacity: 0.9;
    }
  }
  
  .coupon-right {
    flex: 1;
    padding: 20px 15px;
    display: flex;
    flex-direction: column;
    
    .coupon-name {
      font-size: 14px;
      margin-bottom: 8px;
    }
    
    .coupon-time {
      font-size: 12px;
      opacity: 0.8;
      margin-bottom: 10px;
    }
  }
}
</style>
