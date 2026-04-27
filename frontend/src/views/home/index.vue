<template>
  <div class="home-page">
    <el-carousel height="300px" class="banner">
      <el-carousel-item v-for="(item, index) in banners" :key="index">
        <div class="banner-item" :style="{ background: item.bg }">
          <div class="banner-content">
            <h2>{{ item.title }}</h2>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="section">
      <div class="section-header">
        <h3>商品分类</h3>
      </div>
      <div class="category-grid">
        <div 
          v-for="category in categories" 
          :key="category.id" 
          class="category-item"
          @click="goToCategory(category.id)"
        >
          <el-avatar :size="50" :src="category.icon">
            <el-icon><Goods /></el-icon>
          </el-avatar>
          <span>{{ category.name }}</span>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h3>热销商品</h3>
        <el-link type="primary" @click="goToSeckill">查看更多 →</el-link>
      </div>
      <div class="product-grid">
        <el-card 
          v-for="product in hotProducts" 
          :key="product.id" 
          class="product-card"
          shadow="hover"
          @click="goToProduct(product.id)"
        >
          <img :src="product.images?.split(',')[0] || 'https://picsum.photos/300/300'" class="product-image" />
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.description?.substring(0, 30) }}</p>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
            </div>
            <div class="product-sales">
              <span>已售 {{ product.sales || 0 }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h3>新品上市</h3>
      </div>
      <div class="product-grid">
        <el-card 
          v-for="product in newProducts" 
          :key="product.id" 
          class="product-card"
          shadow="hover"
          @click="goToProduct(product.id)"
        >
          <img :src="product.images?.split(',')[0] || 'https://picsum.photos/300/300'" class="product-image" />
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.description?.substring(0, 30) }}</p>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Goods } from '@element-plus/icons-vue'
import { getCategoryList } from '@/api/product'
import { getHotProducts, getNewProducts } from '@/api/product'

const router = useRouter()
const route = useRoute()

const banners = ref([
  { title: '限时秒杀', desc: '精选好物，限时抢购', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '新用户专享', desc: '注册即送优惠券', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '满减活动', desc: '满100减20，满200减50', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' }
])

const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])

onMounted(async () => {
  try {
    const [categoryRes, hotRes, newRes] = await Promise.all([
      getCategoryList(),
      getHotProducts(8),
      getNewProducts(8)
    ])
    
    categories.value = categoryRes.data || [
      { id: 1, name: '数码产品', icon: '' },
      { id: 2, name: '服装鞋帽', icon: '' },
      { id: 3, name: '食品饮料', icon: '' },
      { id: 4, name: '家居用品', icon: '' },
      { id: 5, name: '手机', icon: '' },
      { id: 6, name: '平板电脑', icon: '' },
      { id: 7, name: '笔记本电脑', icon: '' },
      { id: 8, name: '男装', icon: '' }
    ]
    
    hotProducts.value = hotRes.data?.content || []
    newProducts.value = newRes.data?.content || []
    
    if (hotProducts.value.length === 0) {
      hotProducts.value = [
        { id: 1, name: 'iPhone 15 Pro Max', description: '最新款苹果手机', price: 9999, originalPrice: 10999, sales: 1234, images: 'https://picsum.photos/300/300?random=1' },
        { id: 2, name: '华为 Mate 60 Pro', description: '麒麟芯片回归', price: 6999, sales: 856, images: 'https://picsum.photos/300/300?random=2' },
        { id: 3, name: 'MacBook Pro 14寸', description: 'M3 Pro芯片', price: 14999, originalPrice: 15999, sales: 432, images: 'https://picsum.photos/300/300?random=3' },
        { id: 4, name: 'iPad Air', description: '轻薄便携', price: 4599, sales: 678, images: 'https://picsum.photos/300/300?random=4' }
      ]
    }
    
    if (newProducts.value.length === 0) {
      newProducts.value = [
        { id: 5, name: '小米 14 Ultra', description: '徕卡影像系统', price: 5999, images: 'https://picsum.photos/300/300?random=5' },
        { id: 6, name: 'OPPO Find X7', description: '哈苏影像', price: 4999, images: 'https://picsum.photos/300/300?random=6' },
        { id: 7, name: 'vivo X100 Pro', description: '蔡司影像', price: 4999, images: 'https://picsum.photos/300/300?random=7' },
        { id: 8, name: '三星 S24 Ultra', description: 'AI手机', price: 8999, images: 'https://picsum.photos/300/300?random=8' }
      ]
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    categories.value = [
      { id: 1, name: '数码产品', icon: '' },
      { id: 2, name: '服装鞋帽', icon: '' },
      { id: 3, name: '食品饮料', icon: '' },
      { id: 4, name: '家居用品', icon: '' },
      { id: 5, name: '手机', icon: '' },
      { id: 6, name: '平板电脑', icon: '' },
      { id: 7, name: '笔记本电脑', icon: '' },
      { id: 8, name: '男装', icon: '' }
    ]
    hotProducts.value = [
      { id: 1, name: 'iPhone 15 Pro Max', description: '最新款苹果手机', price: 9999, originalPrice: 10999, sales: 1234, images: 'https://picsum.photos/300/300?random=1' },
      { id: 2, name: '华为 Mate 60 Pro', description: '麒麟芯片回归', price: 6999, sales: 856, images: 'https://picsum.photos/300/300?random=2' },
      { id: 3, name: 'MacBook Pro 14寸', description: 'M3 Pro芯片', price: 14999, originalPrice: 15999, sales: 432, images: 'https://picsum.photos/300/300?random=3' },
      { id: 4, name: 'iPad Air', description: '轻薄便携', price: 4599, sales: 678, images: 'https://picsum.photos/300/300?random=4' }
    ]
    newProducts.value = [
      { id: 5, name: '小米 14 Ultra', description: '徕卡影像系统', price: 5999, images: 'https://picsum.photos/300/300?random=5' },
      { id: 6, name: 'OPPO Find X7', description: '哈苏影像', price: 4999, images: 'https://picsum.photos/300/300?random=6' },
      { id: 7, name: 'vivo X100 Pro', description: '蔡司影像', price: 4999, images: 'https://picsum.photos/300/300?random=7' },
      { id: 8, name: '三星 S24 Ultra', description: 'AI手机', price: 8999, images: 'https://picsum.photos/300/300?random=8' }
    ]
  }
})

function goToCategory(categoryId) {
  router.push(`/home?categoryId=${categoryId}`)
}

function goToProduct(productId) {
  router.push(`/product/${productId}`)
}

function goToSeckill() {
  router.push('/seckill')
}
</script>

<style lang="scss" scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.banner {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.banner-item {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  
  .banner-content {
    text-align: center;
    
    h2 {
      font-size: 36px;
      margin-bottom: 15px;
    }
    
    p {
      font-size: 18px;
      opacity: 0.9;
    }
  }
}

.section {
  margin-bottom: 30px;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    h3 {
      font-size: 18px;
      color: #303133;
      margin: 0;
    }
  }
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 15px;
  
  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 20px;
    background: #fff;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }
    
    span {
      font-size: 14px;
      color: #606266;
    }
  }
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.product-card {
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
  }
  
  .product-image {
    width: 100%;
    height: 200px;
    object-fit: cover;
    border-radius: 4px;
  }
  
  .product-info {
    padding: 10px 0;
    
    .product-name {
      font-size: 14px;
      color: #303133;
      margin: 0 0 5px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .product-desc {
      font-size: 12px;
      color: #909399;
      margin: 0 0 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .product-price {
      display: flex;
      align-items: baseline;
      gap: 8px;
      
      .current-price {
        font-size: 18px;
        font-weight: bold;
        color: #f56c6c;
      }
      
      .original-price {
        font-size: 12px;
        color: #909399;
        text-decoration: line-through;
      }
    }
    
    .product-sales {
      margin-top: 5px;
      font-size: 12px;
      color: #909399;
    }
  }
}
</style>
