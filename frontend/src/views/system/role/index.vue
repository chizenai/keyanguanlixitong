<template>
  <div class="role-container">
    <el-card>
      <div slot="header">
        <span>角色管理</span>
        <el-button type="primary" size="small" style="float: right" @click="handleAdd">
          <i class="el-icon-plus"></i> 新增角色
        </el-button>
      </div>

      <el-table :data="roleList" border stripe v-loading="loading">
        <el-table-column prop="roleName" label="角色名称" width="150"></el-table-column>
        <el-table-column prop="roleCode" label="角色编码" width="150"></el-table-column>
        <el-table-column prop="description" label="描述"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="handlePermission(scope.row)">权限配置</el-button>
            <el-button type="text" size="small" class="el-button--text-danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          :page-size="pageSize"
          :current-page="pageNum"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        >
        </el-pagination>
      </div>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称"></el-input>
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" :disabled="isEdit"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="form.description" placeholder="请输入描述" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="权限配置" :visible.sync="permissionDialogVisible" width="600px">
      <el-tree
        ref="permissionTree"
        :data="permissionTree"
        :props="{ label: 'permissionName', children: 'children' }"
        show-checkbox
        node-key="id"
        default-expand-all
        :default-checked-keys="checkedPermissions"
      >
      </el-tree>
      <span slot="footer" class="dialog-footer">
        <el-button @click="permissionDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handlePermissionSubmit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'RoleManage',
  data() {
    return {
      loading: false,
      roleList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      dialogVisible: false,
      dialogTitle: '新增角色',
      isEdit: false,
      form: {
        id: null,
        roleName: '',
        roleCode: '',
        description: ''
      },
      rules: {
        roleName: [
          { required: true, message: '请输入角色名称', trigger: 'blur' }
        ],
        roleCode: [
          { required: true, message: '请输入角色编码', trigger: 'blur' }
        ]
      },
      permissionDialogVisible: false,
      currentRoleId: null,
      permissionTree: [],
      checkedPermissions: []
    }
  },
  created() {
    this.getRoleList()
  },
  methods: {
    getRoleList() {
      this.loading = true
      request.get('/api/role/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
      }).then(res => {
        this.roleList = res.data.records
        this.total = res.data.total
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.getRoleList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getRoleList()
    },
    handleAdd() {
      this.dialogTitle = '新增角色'
      this.isEdit = false
      this.form = {
        id: null,
        roleName: '',
        roleCode: '',
        description: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑角色'
      this.isEdit = true
      this.form = {
        id: row.id,
        roleName: row.roleName,
        roleCode: row.roleCode,
        description: row.description
      }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.isEdit) {
            request.put('/api/role', this.form).then(() => {
              this.$message.success('更新成功')
              this.dialogVisible = false
              this.getRoleList()
            })
          } else {
            request.post('/api/role', this.form).then(() => {
              this.$message.success('添加成功')
              this.dialogVisible = false
              this.getRoleList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该角色吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request.delete(`/api/role/${row.id}`).then(() => {
          this.$message.success('删除成功')
          this.getRoleList()
        })
      }).catch(() => {})
    },
    handlePermission(row) {
      this.currentRoleId = row.id
      this.checkedPermissions = []
      
      request.get('/api/role/permissions/tree').then(res => {
        this.permissionTree = this.buildTree(res.data, 0)
        request.get(`/api/role/${row.id}/permissions`).then(permRes => {
          this.checkedPermissions = permRes.data
          this.permissionDialogVisible = true
        })
      })
    },
    buildTree(list, parentId) {
      const tree = []
      for (const item of list) {
        if (item.parentId === parentId) {
          const children = this.buildTree(list, item.id)
          if (children.length > 0) {
            item.children = children
          }
          tree.push(item)
        }
      }
      return tree
    },
    handlePermissionSubmit() {
      const checkedKeys = this.$refs.permissionTree.getCheckedKeys()
      const halfCheckedKeys = this.$refs.permissionTree.getHalfCheckedKeys()
      const allKeys = [...checkedKeys, ...halfCheckedKeys]
      
      request.put(`/api/role/${this.currentRoleId}/permissions`, allKeys).then(() => {
        this.$message.success('权限配置成功')
        this.permissionDialogVisible = false
      })
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.role-container {
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
  
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>
