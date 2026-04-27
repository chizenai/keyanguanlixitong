<template>
  <div class="role-container">
    <el-card>
      <div slot="header">
        <span>角色管理</span>
      </div>
      <el-table :data="roleList" border stripe>
        <el-table-column prop="roleName" label="角色名称" width="150"></el-table-column>
        <el-table-column prop="roleCode" label="角色编码" width="150"></el-table-column>
        <el-table-column prop="description" label="描述"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'RoleManage',
  data() {
    return {
      roleList: [
        { roleName: '超级管理员', roleCode: 'admin', description: '拥有系统所有权限', createTime: '2024-01-01 10:00:00' },
        { roleName: '实验室管理员', roleCode: 'lab_manager', description: '负责实验室日常管理', createTime: '2024-01-01 10:00:00' },
        { roleName: '研究员', roleCode: 'researcher', description: '科研项目参与人员', createTime: '2024-01-01 10:00:00' },
        { roleName: '普通用户', roleCode: 'user', description: '普通注册用户', createTime: '2024-01-01 10:00:00' }
      ]
    }
  },
  methods: {
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>

<style lang="scss" scoped>
.role-container {
}
</style>