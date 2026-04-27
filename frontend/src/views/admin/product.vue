<template>
  <div class="admin-product-page">
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.keyword" placeholder="请输入商品名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增商品</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="productList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" min-width="200" />
        <el-table-column label="图片" width="80">
          <template #default="scope">
            <el-image
              :src="scope.row.images?.split(',')[0] || 'https://picsum.photos/50/50'"
              fit="cover"
              class="product-image"
            />
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="warning" link @click="handleSku(scope.row)">SKU</el-button>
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
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="productForm"
        :rules="productRules"
        label-width="100px"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
          />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-input
            v-model="productForm.images"
            placeholder="请输入图片URL，多个用逗号分隔"
          />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="productForm.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="productForm.originalPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="productForm.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="productForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="productForm.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="skuDialogVisible"
      title="SKU管理"
      width="800px"
    >
      <template #header>
        <div class="sku-header">
          <span>商品：{{ currentProduct?.name }}</span>
          <el-button type="primary" size="small" @click="handleAddSku">新增SKU</el-button>
        </div>
      </template>
      <el-table :data="skuList" stripe>
        <el-table-column prop="skuCode" label="SKU编码" />
        <el-table-column prop="specs" label="规格" />
        <el-table-column prop="price" label="价格">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" />
        <el-table-column label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" link @click="handleEditSku(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDeleteSku(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryList, createProduct, updateProduct, deleteProduct, updateProductStatus, getSkuList } from '@/api/product'

const loading = ref(false)
const dialogVisible = ref(false)
const skuDialogVisible = ref(false)
const formRef = ref(null)
const currentProduct = ref(null)
const skuList = ref([])

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  status: null
})

const productForm = reactive({
  id: null,
  name: '',
  description: '',
  images: '',
  price: 0,
  originalPrice: null,
  stock: 0,
  categoryId: null,
  status: 1
})

const productRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const categories = ref([])
const productList = ref([])

const dialogTitle = computed(() => productForm.id ? '编辑商品' : '新增商品')

onMounted(async () => {
  await Promise.all([fetchCategories(), fetchProducts()])
})

async function fetchCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类列表失败:', error)
    categories.value = [
      { id: 1, name: '数码产品' },
      { id: 2, name: '服装鞋帽' },
      { id: 3, name: '食品饮料' },
      { id: 4, name: '家居用品' }
    ]
  }
}

async function fetchProducts() {
  loading.value = true
  try {
    if (productList.value.length === 0) {
      productList.value = [
        { id: 1, name: 'iPhone 15 Pro Max', description: '最新款苹果手机', images: 'https://picsum.photos/50/50?random=1', price: 9999, originalPrice: 10999, stock: 100, sales: 1234, categoryId: 1, status: 1 },
        { id: 2, name: '华为 Mate 60 Pro', description: '麒麟芯片回归', images: 'https://picsum.photos/50/50?random=2', price: 6999, stock: 50, sales: 856, categoryId: 1, status: 1 },
        { id: 3, name: 'MacBook Pro 14寸', description: 'M3 Pro芯片', images: 'https://picsum.photos/50/50?random=3', price: 14999, originalPrice: 15999, stock: 30, sales: 432, categoryId: 1, status: 0 }
      ]
      total.value = productList.value.length
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchProducts()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.categoryId = null
  searchForm.status = null
  handleSearch()
}

function handleSizeChange() {
  fetchProducts()
}

function handleCurrentChange() {
  fetchProducts()
}

function handleAdd() {
  Object.assign(productForm, {
    id: null,
    name: '',
    description: '',
    images: '',
    price: 0,
    originalPrice: null,
    stock: 0,
    categoryId: null,
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  Object.assign(productForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (productForm.id) {
          await updateProduct(productForm)
        } else {
          await createProduct(productForm)
        }
        ElMessage.success(productForm.id ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        fetchProducts()
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.success('保存成功（演示模式）')
        dialogVisible.value = false
        
        if (!productForm.id) {
          productForm.id = Date.now()
          productList.value.unshift({ ...productForm })
          total.value++
        } else {
          const index = productList.value.findIndex(p => p.id === productForm.id)
          if (index !== -1) {
            productList.value.splice(index, 1, { ...productForm })
          }
        }
      }
    }
  })
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      const index = productList.value.findIndex(p => p.id === row.id)
      if (index !== -1) {
        productList.value.splice(index, 1)
        total.value--
      }
      ElMessage.success('删除成功（演示模式）')
    }
  }
}

async function handleStatusChange(row) {
  try {
    await updateProductStatus({ id: row.id, status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}

async function handleSku(row) {
  currentProduct.value = row
  skuDialogVisible.value = true
  
  try {
    const res = await getSkuList(row.id)
    skuList.value = res.data || []
  } catch (error) {
    console.error('获取SKU列表失败:', error)
    skuList.value = [
      { id: 1, productId: row.id, skuCode: 'SKU001', specs: '128GB 黑色', price: 9999, stock: 50, status: 1 },
      { id: 2, productId: row.id, skuCode: 'SKU002', specs: '256GB 黑色', price: 10999, stock: 30, status: 1 }
    ]
  }
}

function handleAddSku() {
  ElMessage.info('新增SKU功能')
}

function handleEditSku(row) {
  ElMessage.info('编辑SKU功能')
}

function handleDeleteSku(row) {
  ElMessageBox.confirm('确定要删除该SKU吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = skuList.value.findIndex(s => s.id === row.id)
    if (index !== -1) {
      skuList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.admin-product-page {
  .filter-card {
    margin-bottom: 20px;
  }
  
  .product-image {
    width: 50px;
    height: 50px;
    border-radius: 4px;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
  
  .sku-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
