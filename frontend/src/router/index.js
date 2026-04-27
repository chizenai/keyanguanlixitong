import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/layout/index.vue'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    redirect: '/system/user',
    name: 'System',
    meta: { title: '系统管理', icon: 'el-icon-setting' },
    children: [
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'el-icon-s-custom' }
      }
    ]
  },
  {
    path: '/project',
    component: Layout,
    redirect: '/project/list',
    name: 'Project',
    meta: { title: '项目管理', icon: 'el-icon-document' },
    children: [
      {
        path: 'list',
        name: 'ProjectList',
        component: () => import('@/views/project/list/index.vue'),
        meta: { title: '项目列表', icon: 'el-icon-s-order' }
      },
      {
        path: 'progress',
        name: 'ProjectProgress',
        component: () => import('@/views/project/progress/index.vue'),
        meta: { title: '项目进度', icon: 'el-icon-s-data' }
      },
      {
        path: 'achievement',
        name: 'ProjectAchievement',
        component: () => import('@/views/project/achievement/index.vue'),
        meta: { title: '项目成果', icon: 'el-icon-trophy' }
      }
    ]
  },
  {
    path: '/equipment',
    component: Layout,
    redirect: '/equipment/list',
    name: 'Equipment',
    meta: { title: '设备管理', icon: 'el-icon-cpu' },
    children: [
      {
        path: 'list',
        name: 'EquipmentList',
        component: () => import('@/views/equipment/list/index.vue'),
        meta: { title: '设备列表', icon: 'el-icon-s-grid' }
      },
      {
        path: 'booking',
        name: 'EquipmentBooking',
        component: () => import('@/views/equipment/booking/index.vue'),
        meta: { title: '设备预约', icon: 'el-icon-date' }
      },
      {
        path: 'repair',
        name: 'EquipmentRepair',
        component: () => import('@/views/equipment/repair/index.vue'),
        meta: { title: '设备维修', icon: 'el-icon-wrench' }
      }
    ]
  },
  {
    path: '/material',
    component: Layout,
    redirect: '/material/list',
    name: 'Material',
    meta: { title: '材料管理', icon: 'el-icon-goods' },
    children: [
      {
        path: 'list',
        name: 'MaterialList',
        component: () => import('@/views/material/list/index.vue'),
        meta: { title: '材料列表', icon: 'el-icon-s-marketing' }
      },
      {
        path: 'log',
        name: 'MaterialLog',
        component: () => import('@/views/material/log/index.vue'),
        meta: { title: '出入库记录', icon: 'el-icon-s-operation' }
      },
      {
        path: 'alert',
        name: 'MaterialAlert',
        component: () => import('@/views/material/alert/index.vue'),
        meta: { title: '库存提醒', icon: 'el-icon-warning' }
      }
    ]
  },
  {
    path: '/announcement',
    component: Layout,
    redirect: '/announcement/list',
    name: 'Announcement',
    meta: { title: '公告管理', icon: 'el-icon-bell' },
    children: [
      {
        path: 'list',
        name: 'AnnouncementList',
        component: () => import('@/views/announcement/list/index.vue'),
        meta: { title: '公告列表', icon: 'el-icon-s-promotion' }
      }
    ]
  },
  {
    path: '/statistics',
    component: Layout,
    redirect: '/statistics/dashboard',
    name: 'Statistics',
    meta: { title: '数据统计', icon: 'el-icon-pie-chart' },
    children: [
      {
        path: 'material',
        name: 'StatisticsMaterial',
        component: () => import('@/views/statistics/material/index.vue'),
        meta: { title: '耗材统计', icon: 'el-icon-s-marketing' }
      },
      {
        path: 'lab',
        name: 'StatisticsLab',
        component: () => import('@/views/statistics/lab/index.vue'),
        meta: { title: '实验室统计', icon: 'el-icon-office-building' }
      },
      {
        path: 'dashboard',
        name: 'StatisticsDashboard',
        component: () => import('@/views/statistics/dashboard/index.vue'),
        meta: { title: '大屏展示', icon: 'el-icon-monitor' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      if (!store.state.user.userInfo) {
        store.dispatch('getUserInfo').then(() => {
          next()
        }).catch(() => {
          localStorage.removeItem('token')
          next('/login')
        })
      } else {
        next()
      }
    } else {
      next('/login')
    }
  }
})

export default router