import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import UserLogin from '../UserLogin.vue'
import {
  fetchAdminDashboard,
  fetchAdminOrders,
  fetchAdminProducts,
  fetchBrands,
  fetchCartOverview,
  fetchOrderDetail,
  fetchProductDetail,
  fetchProducts,
  toggleProductSale
} from '../../api'
import tracker from '../../tracker'

export default {
  name: 'App',
  components: {
    Login: UserLogin
  },
  setup() {
    const ready = ref(false)
    const currentView = ref('storefront')
    const userState = reactive({
      username: '',
      guest: false
    })

    const filters = reactive({
      keyword: '',
      tmId: '',
      sale: ''
    })
    const adminFilters = reactive({
      keyword: '',
      tmId: '',
      sale: ''
    })
    const orderFilters = reactive({
      status: ''
    })

    const brands = ref([])
    const products = ref([])
    const productDetail = ref(null)
    const selectedProductId = ref(1)
    const orders = ref([])
    const productPage = reactive({
      pageNo: 1,
      pageSize: 9,
      total: 0
    })
    const adminProductPage = reactive({
      pageNo: 1,
      pageSize: 8,
      total: 0
    })
    const adminOrderPage = reactive({
      pageNo: 1,
      pageSize: 8,
      total: 0
    })
    const cartOverview = reactive({
      itemCount: 0,
      checkedItemCount: 0,
      checkedAmount: 0
    })
    const adminProducts = ref([])
    const adminDashboard = reactive({
      userTotal: null,
      productTotal: null,
      saleProductTotal: null,
      orderTotal: null,
      paidOrderTotal: null,
      orderAmountTotal: 0
    })
    const adminDashboardError = ref('')
    const orderDetailVisible = ref(false)
    const orderDetail = ref(null)

    const featuredProduct = computed(() => products.value.find(item => item.sale) || products.value[0] || null)
    const saleCount = computed(() => products.value.filter(item => item.sale).length)
    const accountLabel = computed(() => (userState.guest ? '访客演示模式' : `${userState.username || '已登录用户'}`))
    const storefrontSummary = computed(() => `当前接入 ${brands.value.length} 个品牌，商品浏览和详情查询已切到网关接口。`)
    const adminSummary = computed(() => '后台支持商品状态切换，统计接口异常时前端会直接展示错误信息而不是白屏。')

    const formatPrice = value => {
      if (value === null || value === undefined || value === '') {
        return '¥0.00'
      }
      return `¥${Number(value).toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      })}`
    }

    const bootstrap = async () => {
      await Promise.all([
        loadBrands(),
        loadProducts(),
        loadOrders(),
        loadCartOverview(),
        loadAdminProducts(),
        loadAdminDashboard()
      ])
    }

    const handleLoginSuccess = payload => {
      userState.username = payload.username
      userState.guest = false
      ready.value = true
      tracker.setUser(payload.username)
      tracker.track('login', { username: payload.username })
      bootstrap()
    }

    const handleGuestEnter = () => {
      userState.username = 'guest'
      userState.guest = true
      ready.value = true
      tracker.setUser('guest')
      tracker.track('guest_enter', {})
      bootstrap()
    }

    const logout = () => {
      tracker.track('logout', { username: userState.username })
      tracker.clearUser()
      localStorage.removeItem('token')
      ready.value = false
      currentView.value = 'storefront'
    }

    const loadBrands = async () => {
      try {
        const res = await fetchBrands()
        brands.value = res.data || []
      } catch (error) {
        ElMessage.error(error.message || '品牌加载失败')
      }
    }

    const loadProducts = async () => {
      try {
        const params = {
          pageNo: productPage.pageNo,
          pageSize: productPage.pageSize,
          keyword: filters.keyword || undefined,
          tmId: filters.tmId || undefined,
          sale: filters.sale || undefined
        }
        const res = await fetchProducts(params)
        productPage.total = res.data?.total || 0
        products.value = res.data?.records || []
        if (products.value.length > 0) {
          const firstId = products.value.some(item => item.id === selectedProductId.value)
            ? selectedProductId.value
            : products.value[0].id
          loadProductDetail(firstId)
        } else {
          productDetail.value = null
        }
      } catch (error) {
        ElMessage.error(error.message || '商品列表加载失败')
      }
    }

    const loadProductDetail = async id => {
      if (!id) return
      selectedProductId.value = id
      try {
        const res = await fetchProductDetail(id)
        productDetail.value = res.data
        tracker.track('product_view', {
          productId: id,
          skuName: res.data?.skuName,
          price: res.data?.price,
          trademarkName: res.data?.trademarkName
        })
      } catch (error) {
        ElMessage.error(error.message || '商品详情加载失败')
      }
    }

    const openProduct = product => {
      if (!product?.id) return
      loadProductDetail(product.id)
    }

    const loadOrders = async () => {
      try {
        const res = await fetchAdminOrders({
          pageNo: adminOrderPage.pageNo,
          pageSize: adminOrderPage.pageSize,
          status: orderFilters.status || undefined
        })
        adminOrderPage.total = res.data?.total || 0
        orders.value = res.data?.records || []
      } catch (error) {
        ElMessage.error(error.message || '订单列表加载失败')
      }
    }

    const loadCartOverview = async () => {
      try {
        const res = await fetchCartOverview({ userId: 1 })
        Object.assign(cartOverview, res.data || {})
      } catch (error) {
        ElMessage.error(error.message || '购物车概览加载失败')
      }
    }

    const loadAdminProducts = async () => {
      try {
        const res = await fetchAdminProducts({
          pageNo: adminProductPage.pageNo,
          pageSize: adminProductPage.pageSize,
          keyword: adminFilters.keyword || undefined,
          tmId: adminFilters.tmId || undefined,
          sale: adminFilters.sale || undefined
        })
        adminProductPage.total = res.data?.total || 0
        adminProducts.value = res.data?.records || []
      } catch (error) {
        ElMessage.error(error.message || '后台商品加载失败')
      }
    }

    const loadAdminDashboard = async () => {
      try {
        const res = await fetchAdminDashboard()
        adminDashboardError.value = ''
        const payload = res.data || {}
        Object.assign(adminDashboard, {
          userTotal: payload.userTotal ?? payload.totalUsers ?? null,
          productTotal: payload.productTotal ?? payload.totalProducts ?? null,
          saleProductTotal: payload.saleProductTotal ?? payload.onSaleProducts ?? null,
          orderTotal: payload.orderTotal ?? payload.totalOrders ?? null,
          paidOrderTotal: payload.paidOrderTotal ?? payload.paidOrders ?? null,
          orderAmountTotal: payload.orderAmountTotal ?? payload.recentOrderAmount ?? 0
        })
      } catch (error) {
        adminDashboardError.value = error.message || '后台统计加载失败'
      }
    }

    const handleToggleSale = async row => {
      try {
        await toggleProductSale(row.id, row.sale ? 0 : 1)
        const action = row.sale ? 'product_off_sale' : 'product_on_sale'
        tracker.track(action, { productId: row.id, skuName: row.skuName })
        ElMessage.success(row.sale ? '商品已下架' : '商品已上架')
        await Promise.all([loadAdminProducts(), loadProducts()])
      } catch (error) {
        ElMessage.error(error.message || '商品状态修改失败')
      }
    }

    const handleStorefrontSearch = () => {
      tracker.track('product_search', { keyword: filters.keyword, tmId: filters.tmId, sale: filters.sale })
      productPage.pageNo = 1
      loadProducts()
    }

    const handleAdminSearch = () => {
      adminProductPage.pageNo = 1
      loadAdminProducts()
    }

    const handleOrderSearch = () => {
      adminOrderPage.pageNo = 1
      loadOrders()
    }

    const handleProductPageChange = pageNo => {
      tracker.track('product_list_page', { pageNo })
      productPage.pageNo = pageNo
      loadProducts()
    }

    const handleAdminProductPageChange = pageNo => {
      adminProductPage.pageNo = pageNo
      loadAdminProducts()
    }

    const handleAdminOrderPageChange = pageNo => {
      adminOrderPage.pageNo = pageNo
      loadOrders()
    }

    const openOrderDetail = async row => {
      try {
        const res = await fetchOrderDetail(row.id)
        orderDetail.value = res.data
        orderDetailVisible.value = true
        tracker.track('order_view', { orderId: row.id, totalAmount: row.totalAmount, orderStatus: row.orderStatus })
      } catch (error) {
        ElMessage.error(error.message || '订单详情加载失败')
      }
    }

    onMounted(() => {
      const token = localStorage.getItem('token')
      if (token) {
        userState.username = '已登录用户'
        ready.value = true
        bootstrap()
      }
    })

    return {
      ready,
      currentView,
      filters,
      adminFilters,
      orderFilters,
      brands,
      products,
      productDetail,
      selectedProductId,
      orders,
      productPage,
      adminProductPage,
      adminOrderPage,
      cartOverview,
      adminProducts,
      adminDashboard,
      adminDashboardError,
      orderDetailVisible,
      orderDetail,
      featuredProduct,
      saleCount,
      accountLabel,
      storefrontSummary,
      adminSummary,
      formatPrice,
      handleLoginSuccess,
      handleGuestEnter,
      logout,
      loadProducts,
      loadOrders,
      loadAdminProducts,
      loadAdminDashboard,
      loadProductDetail,
      openProduct,
      handleToggleSale,
      handleStorefrontSearch,
      handleAdminSearch,
      handleOrderSearch,
      handleProductPageChange,
      handleAdminProductPageChange,
      handleAdminOrderPageChange,
      openOrderDetail
    }
  }
}
