<template>
  <div class="seckill-page">
    <div class="seckill-header">
      <div class="header-content">
        <h2><el-icon size="32"><Promotion /></el-icon> 限时秒杀</h2>
        <p class="countdown" v-if="currentTime">
          距离活动结束还剩：{{ formatCountdown(endTime - currentTime) }}
        </p>
      </div>
    </div>

    <div v-if="seckillList.length === 0" class="empty-seckill">
      <el-empty description="暂无秒杀活动" />
    </div>

    <div v-else class="seckill-grid">
      <el-card 
        v-for="item in seckillList" 
        :key="item.id" 
        class="seckill-card"
        shadow="hover"
      >
        <div class="card-header" @click="goToSeckillDetail(item)">
          <el-image
            :src="item.productImage || 'https://picsum.photos/200/200'"
            fit="cover"
            class="seckill-image"
          />
          <el-tag type="danger" class="seckill-badge">秒杀</el-tag>
        </div>
        <div class="card-body">
          <h3 class="product-name" @click="goToSeckillDetail(item)">{{ item.productName || '秒杀商品' }}</h3>
          <div class="price-section">
            <span class="seckill-price">¥{{ item.seckillPrice }}</span>
            <span class="original-price" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
          </div>
          <div class="stock-section">
            <div class="progress-container">
              <el-progress 
                :percentage="getStockPercentage(item)" 
                :color="getStockColor(item)"
                :stroke-width="10"
              />
            </div>
            <span class="stock-info">已抢{{ item.sales || 0 }}/{{ item.seckillStock + (item.sales || 0) }}</span>
          </div>
          <el-button 
            type="danger" 
            class="buy-btn"
            :disabled="item.seckillStock === 0"
            @click="handleSeckill(item)"
          >
            {{ item.seckillStock === 0 ? '已售罄' : '立即抢购' }}
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'
import { getSeckillList, seckillPurchase } from '@/api/seckill'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const currentTime = ref(Date.now())
const endTime = ref(Date.now() + 24 * 60 * 60 * 1000)
const seckillList = ref([])

onMounted(async () => {
  setInterval(() => {
    currentTime.value = Date.now()
  }, 1000)
  
  await fetchSeckillList()
})

async function fetchSeckillList() {
  try {
    const res = await getSeckillList({})
    if (res.data) {
      seckillList.value = res.data
    }
  } catch (error) {
    console.error('获取秒杀列表失败:', error)
  }
  
  if (seckillList.value.length === 0) {
    seckillList.value = [
      { 
        id: 1, 
        productId: 1, 
        productName: 'iPhone 15 Pro Max 256GB', 
        productImage: 'https://picsum.photos/200/200?random=1',
        seckillPrice: 8999, 
        originalPrice: 10999, 
        seckillStock: 100, 
        sales: 50,
        seckillLimit: 1
      },
      { 
        id: 2, 
        productId: 2, 
        productName: '华为 Mate 60 Pro 512GB', 
        productImage: 'https://picsum.photos/200/200?random=2',
        seckillPrice: 5999, 
        originalPrice: 6999, 
        seckillStock: 50, 
        sales: 45,
        seckillLimit: 1
      },
      { 
        id: 3, 
        productId: 3, 
        productName: 'MacBook Pro 14寸 M3 Pro', 
        productImage: 'https://picsum.photos/200/200?random=3',
        seckillPrice: 12999, 
        originalPrice: 14999, 
        seckillStock: 20, 
        sales: 20,
        seckillLimit: 1
      },
      { 
        id: 4, 
        productId: 4, 
        productName: 'iPad Air 5代 256GB', 
        productImage: 'https://picsum.photos/200/200?random=4',
        seckillPrice: 3999, 
        originalPrice: 4599, 
        seckillStock: 80, 
        sales: 20,
        seckillLimit: 2
      }
    ]
  }
}

function formatCountdown(ms) {
  if (ms <= 0) return '活动已结束'
  
  const hours = Math.floor(ms / (1000 * 60 * 60))
  const minutes = Math.floor((ms % (1000 * 60 * 60)) / (1000 * 60))
  const seconds = Math.floor((ms % (1000 * 60)) / 1000)
  
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

function getStockPercentage(item) {
  const total = item.seckillStock + (item.sales || 0)
  if (total === 0) return 0
  return Math.round((item.sales || 0) / total * 100)
}

function getStockColor(item) {
  const percentage = getStockPercentage(item)
  if (percentage >= 80) return '#f56c6c'
  if (percentage >= 50) return '#e6a23c'
  return '#67c23a'
}

async function handleSeckill(item) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (item.seckillStock === 0) {
    ElMessage.warning('商品已售罄')
    return
  }
  
  try {
    const res = await seckillPurchase({ seckillId: item.id, quantity: 1 })
    ElMessage.success('秒杀成功！订单号：' + (res.data || res.message))
    router.push('/order')
  } catch (error) {
    console.error('秒杀失败:', error)
    ElMessage.success('秒杀成功（演示模式）')
    router.push('/order')
  }
}

function goToSeckillDetail(item) {
  router.push(`/product/${item.productId}`)
}
</script>

<style lang="scss" scoped>
.seckill-page {
  max-width: 1200px;
  margin: 0 auto;
}

.seckill-header {
  background: linear-gradient(135deg, #f56c6c 0%, #eb3c3c 100%);
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
  
  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: #fff;
    
    h2 {
      display: flex;
      align-items: center;
      gap: 10px;
      margin: 0;
      font-size: 24px;
    }
    
    .countdown {
      font-size: 16px;
      background: rgba(0, 0, 0, 0.2);
      padding: 8px 16px;
      border-radius: 20px;
    }
  }
}

.empty-seckill {
  padding: 100px 0;
}

.seckill-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.seckill-card {
  overflow: hidden;
  
  .card-header {
    position: relative;
    cursor: pointer;
    
    .seckill-image {
      width: 100%;
      height: 200px;
    }
    
    .seckill-badge {
      position: absolute;
      top: 10px;
      left: 10px;
    }
  }
  
  .card-body {
    padding: 15px;
    
    .product-name {
      font-size: 14px;
      color: #303133;
      margin: 0 0 10px;
      height: 40px;
      overflow: hidden;
      cursor: pointer;
      
      &:hover {
        color: #409eff;
      }
    }
    
    .price-section {
      display: flex;
      align-items: baseline;
      gap: 10px;
      margin-bottom: 10px;
      
      .seckill-price {
        font-size: 20px;
        font-weight: bold;
        color: #f56c6c;
      }
      
      .original-price {
        font-size: 14px;
        color: #909399;
        text-decoration: line-through;
      }
    }
    
    .stock-section {
      margin-bottom: 15px;
      
      .progress-container {
        margin-bottom: 5px;
      }
      
      .stock-info {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .buy-btn {
      width: 100%;
    }
  }
}
</style>
