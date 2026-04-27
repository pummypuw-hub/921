<template>
  <div class="layout-container">
    <el-header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <el-icon size="24"><ShoppingCart /></el-icon>
          <span>电商商城</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/seckill">秒杀</el-menu-item>
        </el-menu>
        <div class="header-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索商品"
            style="width: 200px"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-badge :value="cartCount" class="cart-badge" @click="router.push('/cart')">
            <el-icon size="20" class="cart-icon"><ShoppingCart /></el-icon>
          </el-badge>
          <el-dropdown v-if="userStore.isLoggedIn" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span>{{ userStore.userInfo?.username || '用户' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">个人中心</el-dropdown-item>
                <el-dropdown-item command="order">我的订单</el-dropdown-item>
                <el-dropdown-item command="coupon">我的优惠券</el-dropdown-item>
                <el-dropdown-item divided v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <template v-else>
            <el-button type="primary" text @click="router.push('/login')">登录</el-button>
            <el-button text @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
    <el-footer class="footer">
      <div class="footer-content">
        <p>© 2024 电商商城 - 基于Vue3 + Spring Boot 3 + MySQL</p>
        <p>商品SKU | 秒杀 | 优惠券 | 购物车 | 订单 | 支付 | 物流 | 风控 | 数据大屏</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ShoppingCart, Search, User } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')
const cartCount = ref(0)

const activeMenu = computed(() => {
  return route.path
})

watch(() => route.path, () => {
  if (userStore.isLoggedIn) {
    fetchCartCount()
  }
}, { immediate: true })

async function fetchCartCount() {
  try {
    const { getCartList } = await import('@/api/cart')
    const res = await getCartList()
    cartCount.value = res.data?.length || 0
  } catch (e) {
    console.log('获取购物车数量失败')
  }
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push(`/home?keyword=${encodeURIComponent(searchKeyword.value)}`)
  }
}

function handleCommand(command) {
  switch (command) {
    case 'user':
      router.push('/user')
      break
    case 'order':
      router.push('/order')
      break
    case 'coupon':
      ElMessage.info('功能开发中')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        router.push('/home')
        ElMessage.success('已退出登录')
      }).catch(() => {})
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 60px;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: bold;
    color: #409eff;
    cursor: pointer;
  }

  .nav-menu {
    border-bottom: none;
    flex: 1;
    margin-left: 40px;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .cart-badge {
      cursor: pointer;
      
      .cart-icon {
        font-size: 24px;
        color: #606266;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
    }
  }
}

.main {
  flex: 1;
  padding: 20px;
  background: #f5f5f5;
}

.footer {
  background: #333;
  color: #fff;
  padding: 20px 0;
  text-align: center;

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;

    p {
      margin: 5px 0;
      font-size: 14px;
      opacity: 0.8;
    }
  }
}
</style>
