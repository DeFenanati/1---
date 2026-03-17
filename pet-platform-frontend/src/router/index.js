import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getToken } from '@/utils/auth'

// 公开路由（不需要登录）
const publicRoutes = ['/login', '/register']

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/RegisterView.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/views/layout/MainLayout.vue'),
    meta: { requireAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/HomeView.vue'),
        meta: { title: '首页' }
      },
      // ========== 宠物模块 ==========
      {
        path: 'pet/my',
        name: 'PetList',
        component: () => import('@/views/pet/PetListView.vue'),
        meta: { title: '我的宠物', roles: ['pet_owner', 'service_provider', 'admin'] }
      },
      {
        path: 'pet/create',
        name: 'PetCreate',
        component: () => import('@/views/pet/PetFormView.vue'),
        meta: { title: '添加宠物', roles: ['pet_owner', 'service_provider', 'admin'] }
      },
      {
        path: 'pet/:id',
        name: 'PetDetail',
        component: () => import('@/views/pet/PetDetailView.vue'),
        meta: { title: '宠物详情' }
      },
      {
        path: 'pet/:id/edit',
        name: 'PetEdit',
        component: () => import('@/views/pet/PetFormView.vue'),
        meta: { title: '编辑宠物', roles: ['pet_owner', 'service_provider', 'admin'] }
      },
      // ========== 服务模块 ==========
      {
        path: 'service',
        name: 'ServiceList',
        component: () => import('@/views/service/ServiceListView.vue'),
        meta: { title: '服务列表' }
      },
      {
        path: 'service/publish',
        name: 'ServicePublish',
        component: () => import('@/views/service/ServiceFormView.vue'),
        meta: { title: '发布服务', roles: ['service_provider'] }
      },
      {
        path: 'service/my',
        name: 'MyService',
        component: () => import('@/views/service/MyServiceView.vue'),
        meta: { title: '我的服务', roles: ['service_provider'] }
      },
      {
        path: 'service/:id',
        name: 'ServiceDetail',
        component: () => import('@/views/service/ServiceDetailView.vue'),
        meta: { title: '服务详情' }
      },
      {
        path: 'service/:id/edit',
        name: 'ServiceEdit',
        component: () => import('@/views/service/ServiceFormView.vue'),
        meta: { title: '编辑服务', roles: ['service_provider'] }
      },
      // ========== 商品模块 ==========
      {
        path: 'product',
        name: 'ProductList',
        component: () => import('@/views/product/ProductListView.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'product/publish',
        name: 'ProductPublish',
        component: () => import('@/views/product/ProductFormView.vue'),
        meta: { title: '发布商品', roles: ['service_provider'] }
      },
      {
        path: 'product/my',
        name: 'MyProduct',
        component: () => import('@/views/product/MyProductView.vue'),
        meta: { title: '我的商品', roles: ['service_provider'] }
      },
      {
        path: 'product/:id',
        name: 'ProductDetail',
        component: () => import('@/views/product/ProductDetailView.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: 'product/:id/edit',
        name: 'ProductEdit',
        component: () => import('@/views/product/ProductFormView.vue'),
        meta: { title: '编辑商品', roles: ['service_provider'] }
      },
      // ========== 订单模块 ==========
      {
        path: 'order',
        name: 'OrderList',
        component: () => import('@/views/order/OrderListView.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'order/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/OrderDetailView.vue'),
        meta: { title: '订单详情' }
      },
      {
        path: 'order/payment/:id',
        name: 'Payment',
        component: () => import('@/views/order/PaymentView.vue'),
        meta: { title: '订单支付' }
      },
      // ========== 预约模块 ==========
      {
        path: 'appointment',
        name: 'AppointmentList',
        component: () => import('@/views/appointment/AppointmentListView.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'appointment/create/:serviceId',
        name: 'AppointmentCreate',
        component: () => import('@/views/appointment/AppointmentFormView.vue'),
        meta: { title: '创建预约', roles: ['pet_owner'] }
      },
      // ========== 领养模块 ==========
      {
        path: 'adoption',
        name: 'AdoptionList',
        component: () => import('@/views/adoption/AdoptionListView.vue'),
        meta: { title: '领养大厅' }
      },
      {
        path: 'adoption/publish',
        name: 'AdoptionPublish',
        component: () => import('@/views/adoption/AdoptionFormView.vue'),
        meta: { title: '发布领养' }
      },
      {
        path: 'adoption/my',
        name: 'MyAdoption',
        component: () => import('@/views/adoption/MyAdoptionView.vue'),
        meta: { title: '我的领养' }
      },
      {
        path: 'adoption/:id',
        name: 'AdoptionDetail',
        component: () => import('@/views/adoption/AdoptionDetailView.vue'),
        meta: { title: '领养详情' }
      },
      // ========== 社区模块 ==========
      {
        path: 'community',
        name: 'Community',
        component: () => import('@/views/community/CommunityView.vue'),
        meta: { title: '宠物社区' }
      },
      {
        path: 'community/post/:id',
        name: 'PostDetail',
        component: () => import('@/views/community/PostDetailView.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: 'community/publish',
        name: 'PostPublish',
        component: () => import('@/views/community/PostFormView.vue'),
        meta: { title: '发布帖子' }
      },
      // ========== 个人中心 ==========
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfileView.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'profile/edit',
        name: 'ProfileEdit',
        component: () => import('@/views/profile/ProfileEditView.vue'),
        meta: { title: '编辑资料' }
      },
      {
        path: 'profile/favorites',
        name: 'MyFavorites',
        component: () => import('@/views/profile/MyFavoritesView.vue'),
        meta: { title: '我的收藏' }
      },
      {
        path: 'profile/reviews',
        name: 'MyReviews',
        component: () => import('@/views/profile/MyReviewsView.vue'),
        meta: { title: '我的评价' }
      },
      {
        path: 'profile/posts',
        name: 'MyPosts',
        component: () => import('@/views/profile/MyPostsView.vue'),
        meta: { title: '我的帖子' }
      }
    ]
  },
  // ========== 管理后台 ==========
  {
    path: '/admin',
    component: () => import('@/views/layout/AdminLayout.vue'),
    meta: { requireAuth: true, roles: ['admin'] },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/admin/DashboardView.vue'),
        meta: { title: '管理面板', roles: ['admin'] }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManageView.vue'),
        meta: { title: '用户管理', roles: ['admin'] }
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('@/views/admin/OrderManageView.vue'),
        meta: { title: '订单管理', roles: ['admin'] }
      },
      {
        path: 'services',
        name: 'ServiceManage',
        component: () => import('@/views/admin/ServiceManageView.vue'),
        meta: { title: '服务管理', roles: ['admin'] }
      },
      {
        path: 'products',
        name: 'ProductManage',
        component: () => import('@/views/admin/ProductManageView.vue'),
        meta: { title: '商品管理', roles: ['admin'] }
      },
      {
        path: 'adoptions',
        name: 'AdoptionManage',
        component: () => import('@/views/admin/AdoptionManageView.vue'),
        meta: { title: '领养管理', roles: ['admin'] }
      },
      {
        path: 'community',
        name: 'ContentManage',
        component: () => import('@/views/admin/ContentManageView.vue'),
        meta: { title: '内容管理', roles: ['admin'] }
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('@/views/admin/CategoryManageView.vue'),
        meta: { title: '分类管理', roles: ['admin'] }
      }
    ]
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/NotFoundView.vue'),
    meta: { title: '页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// 全局前置守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  const appTitle = import.meta.env.VITE_APP_TITLE || '城市宠物服务生态平台'
  document.title = to.meta.title ? `${to.meta.title} - ${appTitle}` : appTitle

  const token = getToken()

  // 公开路由直接放行
  if (publicRoutes.includes(to.path)) {
    // 已登录用户访问登录/注册页，重定向到首页
    if (token) {
      next('/')
      return
    }
    next()
    return
  }

  // 需要认证的路由
  if (to.meta.requireAuth !== false) {
    if (!token) {
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }

    // 获取用户信息
    const userStore = useUserStore()
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        next('/login')
        return
      }
    }

    // 角色权限检查
    const requiredRoles = to.meta.roles
    if (requiredRoles && requiredRoles.length > 0) {
      const userRole = userStore.role
      if (!requiredRoles.includes(userRole)) {
        // 无权限，管理员跳到后台首页，其他用户跳到前台首页
        next(userRole === 'admin' ? '/admin' : '/')
        return
      }
    }
  }

  next()
})

export default router
