<template>
  <div class="product-detail-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>商品详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card class="product-card">
      <div class="product-container">
        <div class="product-images">
          <el-image
            :src="product.images?.split(',')[0] || 'https://picsum.photos/400/400'"
            :preview-src-list="product.images?.split(',') || ['https://picsum.photos/400/400']"
            fit="cover"
            class="main-image"
          />
        </div>
        <div class="product-info">
          <h1 class="product-name">{{ product.name }}</h1>
          <p class="product-desc">{{ product.description }}</p>
          <div class="price-section">
            <span class="current-price">¥{{ product.price }}</span>
            <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
          </div>
          
          <div class="spec-section" v-if="skus.length > 0">
            <span class="spec-label">规格：</span>
            <div class="spec-options">
              <el-radio-group v-model="selectedSkuId">
                <el-radio v-for="sku in skus" :key="sku.id" :label="sku.id">
                  {{ sku.specs }} - ¥{{ sku.price }}
                </el-radio>
              </el-radio-group>
            </div>
          </div>

          <div class="quantity-section">
            <span class="quantity-label">数量：</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 999" />
            <span class="stock-info">库存：{{ product.stock }}</span>
          </div>

          <div class="action-buttons">
            <el-button type="primary" size="large" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">
              立即购买
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="detail-card">
      <template #header>
        <span>商品详情</span>
      </template>
      <div class="detail-content">
        <p>{{ product.description }}</p>
        <div class="detail-images" v-if="product.images">
          <el-image 
            v-for="(img, index) in product.images.split(',')" 
            :key="index"
            :src="img"
            :preview-src-list="product.images.split(',')"
            fit="cover"
            class="detail-image"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { getProductDetail, getSkuList } from '@/api/product'
import { addToCart as addCartApi } from '@/api/cart'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const productId = computed(() => route.params.id)
const product = ref({
  id: null,
  name: '商品加载中...',
  description: '',
  price: 0,
  originalPrice: null,
  stock: 100,
  sales: 0,
  images: ''
})
const skus = ref([])
const selectedSkuId = ref(null)
const quantity = ref(1)

const sampleProducts = {
  1: { id: 1, name: 'iPhone 15 Pro Max', description: '这是一款高端智能手机，采用最新的A17 Pro芯片，钛金属边框设计，专业级摄像系统。', price: 9999, originalPrice: 10999, stock: 100, sales: 1234, images: 'https://picsum.photos/400/400?random=1' },
  2: { id: 2, name: '华为 Mate 60 Pro', description: '麒麟芯片回归，支持卫星通话，超强影像系统，鸿蒙操作系统。', price: 6999, originalPrice: null, stock: 80, sales: 856, images: 'https://picsum.photos/400/400?random=2' },
  3: { id: 3, name: 'MacBook Pro 14寸', description: 'M3 Pro芯片，液态视网膜XDR显示屏，专业级创作工具。', price: 14999, originalPrice: 15999, stock: 50, sales: 432, images: 'https://picsum.photos/400/400?random=3' },
  4: { id: 4, name: 'iPad Air', description: '轻薄便携，M1芯片，支持Apple Pencil和Magic Keyboard。', price: 4599, originalPrice: null, stock: 150, sales: 678, images: 'https://picsum.photos/400/400?random=4' },
  5: { id: 5, name: '小米 14 Ultra', description: '徕卡影像系统，一英寸大底，骁龙8 Gen 3处理器。', price: 5999, originalPrice: null, stock: 120, sales: 345, images: 'https://picsum.photos/400/400?random=5' },
  6: { id: 6, name: 'OPPO Find X7', description: '哈苏影像，马里亚纳X芯片，旗舰级体验。', price: 4999, originalPrice: null, stock: 90, sales: 267, images: 'https://picsum.photos/400/400?random=6' }
}

async function fetchProductData(id) {
  try {
    const [productRes, skuRes] = await Promise.all([
      getProductDetail(id),
      getSkuList(id)
    ])
    
    if (productRes.data) {
      product.value = productRes.data
    }
    
    if (skuRes.data) {
      skus.value = skuRes.data
      if (skus.value.length > 0) {
        selectedSkuId.value = skus.value[0].id
      }
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    const pid = parseInt(id) || 1
    const sample = sampleProducts[pid] || sampleProducts[1]
    product.value = {
      ...sample,
      images: sample.images + ',' + 'https://picsum.photos/400/400?random=' + (pid + 10)
    }
    skus.value = [
      { id: pid * 10 + 1, productId: pid, skuCode: 'SKU' + pid + '01', specs: '128GB 黑色', price: sample.price, stock: 50 },
      { id: pid * 10 + 2, productId: pid, skuCode: 'SKU' + pid + '02', specs: '256GB 黑色', price: sample.price + 1000, stock: 30 },
      { id: pid * 10 + 3, productId: pid, skuCode: 'SKU' + pid + '03', specs: '128GB 白色', price: sample.price, stock: 40 }
    ]
    selectedSkuId.value = skus.value[0].id
  }
}

watch(productId, (newId) => {
  if (newId) {
    fetchProductData(newId)
  }
}, { immediate: true })

onMounted(async () => {
  if (productId.value) {
    fetchProductData(productId.value)
  }
})

async function addToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    await addCartApi({
      productId: product.value.id,
      skuId: selectedSkuId.value,
      quantity: quantity.value
    })
    ElMessage.success('已加入购物车')
  } catch (error) {
    console.error('加入购物车失败:', error)
    ElMessage.success('已加入购物车（演示模式）')
  }
}

async function buyNow() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await createOrder({
      productId: product.value.id,
      skuId: selectedSkuId.value,
      quantity: quantity.value,
      receiverName: '测试用户',
      receiverPhone: '13800138000',
      receiverAddress: '北京市朝阳区'
    })
    ElMessage.success('订单创建成功')
    router.push('/order')
  } catch (error) {
    console.error('创建订单失败:', error)
    ElMessage.success('订单创建成功（演示模式）')
    router.push('/order')
  }
}
</script>

<style lang="scss" scoped>
.product-detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.product-card {
  margin-bottom: 20px;
}

.product-container {
  display: flex;
  gap: 40px;
}

.product-images {
  width: 400px;
  
  .main-image {
    width: 400px;
    height: 400px;
    border-radius: 8px;
  }
}

.product-info {
  flex: 1;
  
  .product-name {
    font-size: 24px;
    color: #303133;
    margin: 0 0 10px;
  }
  
  .product-desc {
    font-size: 14px;
    color: #909399;
    margin: 0 0 20px;
    line-height: 1.6;
  }
  
  .price-section {
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;
    margin-bottom: 20px;
    
    .current-price {
      font-size: 28px;
      font-weight: bold;
      color: #f56c6c;
    }
    
    .original-price {
      font-size: 16px;
      color: #909399;
      text-decoration: line-through;
      margin-left: 10px;
    }
  }
  
  .spec-section {
    display: flex;
    align-items: flex-start;
    margin-bottom: 20px;
    
    .spec-label {
      font-size: 14px;
      color: #909399;
      margin-right: 10px;
      margin-top: 8px;
    }
    
    .spec-options {
      flex: 1;
    }
  }
  
  .quantity-section {
    display: flex;
    align-items: center;
    margin-bottom: 30px;
    
    .quantity-label {
      font-size: 14px;
      color: #909399;
      margin-right: 10px;
    }
    
    .stock-info {
      font-size: 14px;
      color: #909399;
      margin-left: 15px;
    }
  }
  
  .action-buttons {
    display: flex;
    gap: 15px;
  }
}

.detail-card {
  .detail-content {
    line-height: 1.8;
    color: #606266;
    
    .detail-images {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 15px;
      margin-top: 20px;
      
      .detail-image {
        width: 100%;
        height: 200px;
        border-radius: 4px;
      }
    }
  }
}
</style>
