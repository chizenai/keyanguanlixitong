<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="layout-aside">
      <div class="logo" @click="collapseMenu">
        <img :src="logoSrc" alt="logo" />
        <span v-show="!isCollapse">实验室管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-s-home"></i>
          <template slot="title">首页</template>
        </el-menu-item>
        
        <el-submenu index="system" v-if="hasPermission('system:user') || hasPermission('system:role')">
          <template slot="title">
            <i class="el-icon-setting"></i>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user" v-if="hasPermission('system:user')">
            <i class="el-icon-user"></i>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/system/role" v-if="hasPermission('system:role')">
            <i class="el-icon-s-custom"></i>
            <span>角色管理</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="project" v-if="hasPermission('project:list')">
          <template slot="title">
            <i class="el-icon-document"></i>
            <span>项目管理</span>
          </template>
          <el-menu-item index="/project/list">
            <i class="el-icon-s-order"></i>
            <span>项目列表</span>
          </el-menu-item>
          <el-menu-item index="/project/progress" v-if="hasPermission('project:progress')">
            <i class="el-icon-s-data"></i>
            <span>项目进度</span>
          </el-menu-item>
          <el-menu-item index="/project/achievement" v-if="hasPermission('project:achievement')">
            <i class="el-icon-trophy"></i>
            <span>项目成果</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="equipment" v-if="hasPermission('equipment:list') || hasPermission('equipment:booking')">
          <template slot="title">
            <i class="el-icon-cpu"></i>
            <span>设备管理</span>
          </template>
          <el-menu-item index="/equipment/list" v-if="hasPermission('equipment:list')">
            <i class="el-icon-s-grid"></i>
            <span>设备列表</span>
          </el-menu-item>
          <el-menu-item index="/equipment/booking" v-if="hasPermission('equipment:booking')">
            <i class="el-icon-date"></i>
            <span>设备预约</span>
          </el-menu-item>
          <el-menu-item index="/equipment/repair">
            <i class="el-icon-wrench"></i>
            <span>设备维修</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="material" v-if="hasPermission('material:list') || hasPermission('material:log')">
          <template slot="title">
            <i class="el-icon-goods"></i>
            <span>材料管理</span>
          </template>
          <el-menu-item index="/material/list" v-if="hasPermission('material:list')">
            <i class="el-icon-s-marketing"></i>
            <span>材料列表</span>
          </el-menu-item>
          <el-menu-item index="/material/log" v-if="hasPermission('material:log')">
            <i class="el-icon-s-operation"></i>
            <span>出入库记录</span>
          </el-menu-item>
          <el-menu-item index="/material/alert" v-if="hasPermission('material:alert')">
            <i class="el-icon-warning"></i>
            <span>库存提醒</span>
          </el-menu-item>
        </el-submenu>

        <el-menu-item index="/announcement/list">
          <i class="el-icon-bell"></i>
          <template slot="title">公告管理</template>
        </el-menu-item>

        <el-submenu index="statistics" v-if="hasPermission('statistics:dashboard') || hasPermission('statistics:material')">
          <template slot="title">
            <i class="el-icon-pie-chart"></i>
            <span>数据统计</span>
          </template>
          <el-menu-item index="/statistics/material" v-if="hasPermission('statistics:material')">
            <i class="el-icon-s-marketing"></i>
            <span>耗材统计</span>
          </el-menu-item>
          <el-menu-item index="/statistics/lab">
            <i class="el-icon-office-building"></i>
            <span>实验室统计</span>
          </el-menu-item>
          <el-menu-item index="/statistics/dashboard" v-if="hasPermission('statistics:dashboard')">
            <i class="el-icon-monitor"></i>
            <span>大屏展示</span>
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <span class="breadcrumb-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <i class="el-icon-user"></i>
              {{ (userInfo && userInfo.realName) || (userInfo && userInfo.username) }}
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="layout-main">
        <transition name="fade" mode="out-in">
          <router-view />
        </transition>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { mapState, mapGetters } from 'vuex'

export default {
  name: 'Layout',
  data() {
    return {
      isCollapse: false,
      logoSrc: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI0NSIgZmlsbD0iIzQwOUVGRiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iNDAiIGZvbnQtZmFtaWx5PSJBcmlhbCI+TDwvdGV4dD48L3N2Zz4='
    }
  },
  computed: {
    ...mapState(['userInfo', 'permissions']),
    ...mapGetters(['roles']),
    activeMenu() {
      return this.$route.path
    },
    currentTitle() {
      return (this.$route.meta && this.$route.meta.title) || '首页'
    }
  },
  methods: {
    collapseMenu() {
      this.isCollapse = !this.isCollapse
    },
    hasPermission(permission) {
      return (this.permissions && this.permissions.includes(permission)) || false
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$store.dispatch('logout').then(() => {
            this.$router.push('/login')
            this.$message.success('退出成功')
          })
        }).catch(() => {})
      } else if (command === 'profile') {
        this.$message.info('个人中心功能开发中')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    padding: 0 16px;
    background-color: #2b3a4a;
    cursor: pointer;
    
    img {
      width: 32px;
      height: 32px;
    }
    
    span {
      margin-left: 12px;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      white-space: nowrap;
      overflow: hidden;
    }
  }
  
  .el-menu {
    border-right: none;
  }
}

.layout-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    .breadcrumb-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }
  
  .header-right {
    .user-info {
      cursor: pointer;
      display: flex;
      align-items: center;
      color: #606266;
      
      &:hover {
        color: #409EFF;
      }
    }
  }
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.28s;
}

.fade-enter,
.fade-leave-active {
  opacity: 0;
}
</style>