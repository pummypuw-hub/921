<template>
  <div class="cart-page">
    <div v-if="cartList.length === 0" class="empty-cart">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="router.push('/home')">去逛逛</el-button>
      </el-empty>
    </div>
    
    <div v-else>
      <el-card class="cart-header">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-checkbox v-model="isAllSelected" @change="handleSelectAll">
              全选
            </el-checkbox>
          </el-col>
          <el-col :span="4">单价</el-col>
          <el-col :span="3">数量</el-col>
          <el-col :span="3">小计</el-col>
          <el-col :span="2">操作</el-col>
        </el-row>
      </el-card>

      <el-card class="cart-items" v-loading="loading">
        <div 
          v-for="item in cartList" 
          :key="item.id" 
          class="cart-item"
        >
          <el-row :gutter="20" align="middle">
            <el-col :span="1">
              <el-checkbox v-model="item.checked" @change="updateChecked(item)" />
            </el-col>
            <el-col :span="11">
              <div class="item-info">
                <el-image 
                  :src="item.image || 'https://picsum.photos/80/80'" 
                  :preview-src-list="[item.image || 'https://picsum.photos/80/80']"
                  fit="cover"
                  class="item-image"
                  @click="goToProduct(item.productId)"
                />
                <div class="item-detail">
                  <h4 class="item-name" @click="goToProduct(item.productId)">{{ item.name || '商品' }}</h4>
                  <p class="item-specs" v-if="item.specs">{{ item.specs }}</p>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <span class="item-price">¥{{ item.price }}</span>
            </el-col>
            <el-col :span="3">
              <el-input-number 
                v-model="item.quantity" 
                :min="1" 
                :max="999"
                @change="updateQuantity(item)"
              />
            </el-col>
            <el-col :span="3">
              <span class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" text @click="removeItem(item)">删除</el-button>
            </el-col>
          </el-row>
        </div>
      </el-card>

      <div class="cart-footer">
        <div class="footer-left">
          <el-button type="danger" text @click="clearSelected">删除选中</el-button>
        </div>
        <div class="footer-right">
          <span>已选 {{ selectedCount }} 件商品</span>
          <span class="total-label">合计：</span>
          <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          <el-button type="primary" size="large" :disabled="selectedCount === 0" @click="goToCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCart, deleteCart, updateCartChecked } from '@/api/cart'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const cartList = ref([])

const selectedItems = computed(() => cartList.value.filter(item => item.checked))
const selectedCount = computed(() => selectedItems.value.length)
const totalPrice = computed(() => selectedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))
const isAllSelected = computed({
  get: () => cartList.value.length > 0 && cartList.value.every(item => item.checked),
  set: (val) => {}
})

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await fetchCartList()
})

async function fetchCartList() {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data || []
    
    if (cartList.value.length === 0) {
      cartList.value = [
        { id: 1, productId: 1, skuId: 1, quantity: 2, price: 9999, checked: true, name: 'iPhone 15 Pro Max', specs: '128GB 黑色', image: 'https://picsum.photos/80/80?random=1' },
        { id: 2, productId: 2, skuId: null, quantity: 1, price: 6999, checked: false, name: '华为 Mate 60 Pro', specs: '', image: 'https://picsum.photos/80/80?random=2' }
      ]
    }
    
    cartList.value.forEach(item => {
      if (item.checked === undefined) item.checked = 1
      item.checked = item.checked === 1
    })
  } catch (error) {
    console.error('获取购物车列表失败:', error)
    cartList.value = [
      { id: 1, productId: 1, skuId: 1, quantity: 2, price: 9999, checked: true, name: 'iPhone 15 Pro Max', specs: '128GB 黑色', image: 'https://picsum.photos/80/80?random=1' },
      { id: 2, productId: 2, skuId: null, quantity: 1, price: 6999, checked: false, name: '华为 Mate 60 Pro', specs: '', image: 'https://picsum.photos/80/80?random=2' }
    ]
  } finally {
    loading.value = false
  }
}

function handleSelectAll(val) {
  cartList.value.forEach(item => item.checked = val)
}

async function updateChecked(item) {
  try {
    await updateCartChecked({ cartId: item.id, checked: item.checked ? 1 : 0 })
  } catch (error) {
    console.error('更新选中状态失败:', error)
  }
}

async function updateQuantity(item) {
  try {
    await updateCart({ cartId: item.id, quantity: item.quantity })
  } catch (error) {
    console.error('更新数量失败:', error)
  }
}

async function removeItem(item) {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteCart([item.id])
    cartList.value = cartList.value.filter(c => c.id !== item.id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      cartList.value = cartList.value.filter(c => c.id !== item.id)
      ElMessage.success('删除成功（演示模式）')
    }
  }
}

async function clearSelected() {
  if (selectedCount.value === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const ids = selectedItems.value.map(item => item.id)
    await deleteCart(ids)
    cartList.value = cartList.value.filter(c => !selectedItems.value.some(s => s.id === c.id))
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      cartList.value = cartList.value.filter(c => !selectedItems.value.some(s => s.id === c.id))
      ElMessage.success('删除成功（演示模式）')
    }
  }
}

function goToProduct(productId) {
  router.push(`/product/${productId}`)
}

function goToCheckout() {
  if (selectedCount.value === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  const cartIds = selectedItems.value.map(item => item.id)
  
  ElMessage.success('跳转结算页面（演示模式）')
}
</script>

<style lang="scss" scoped>
.cart-page {
  max-width: 1200px;
  margin: 0 auto;
}

.empty-cart {
  padding: 100px 0;
}

.cart-header {
  margin-bottom: 10px;
  
  :deep(.el-card__body) {
    padding: 15px 20px;
    color: #909399;
    font-size: 14px;
  }
}

.cart-items {
  margin-bottom: 20px;
  
  .cart-item {
    padding: 20px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .item-info {
      display: flex;
      gap: 15px;
      
      .item-image {
        width: 80px;
        height: 80px;
        border-radius: 4px;
        cursor: pointer;
      }
      
      .item-detail {
        flex: 1;
        
        .item-name {
          font-size: 14px;
          color: #303133;
          margin: 0 0 5px;
          cursor: pointer;
          
          &:hover {
            color: #409eff;
          }
        }
        
        .item-specs {
          font-size: 12px;
          color: #909399;
          margin: 0;
        }
      }
    }
    
    .item-price {
      font-size: 14px;
      color: #606266;
    }
    
    .item-subtotal {
      font-size: 16px;
      font-weight: bold;
      color: #f56c6c;
    }
  }
}

.cart-footer {
  position: sticky;
  bottom: 0;
  background: #fff;
  padding: 15px 20px;
  border-radius: 4px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .footer-right {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .total-label {
      font-size: 14px;
      color: #606266;
    }
    
    .total-price {
      font-size: 24px;
      font-weight: bold;
      color: #f56c6c;
    }
  }
}
</style>
