<template>
  <div class="announcement-container">
    <el-card>
      <div slot="header">
        <span>公告列表</span>
        <el-button type="primary" size="small" style="float: right" @click="handleAdd">
          <i class="el-icon-plus"></i> 发布公告
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
          </el-form-item>
          <el-form-item label="优先级">
            <el-select v-model="searchForm.priority" placeholder="请选择" clearable>
              <el-option label="高" value="high"></el-option>
              <el-option label="普通" value="normal"></el-option>
              <el-option label="低" value="low"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getAnnouncementList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="announcementList" border stripe v-loading="loading">
        <el-table-column prop="title" label="标题" width="300">
          <template slot-scope="scope">
            <el-link type="primary" @click="handleView(scope.row)">{{ scope.row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template slot-scope="scope">
            <el-tag :type="getPriorityType(scope.row.priority)">
              {{ getPriorityText(scope.row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="发布人" width="100"></el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题"></el-input>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="高" value="high"></el-option>
            <el-option label="普通" value="normal"></el-option>
            <el-option label="低" value="low"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            placeholder="选择过期时间"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" v-model="form.content" placeholder="请输入公告内容" :rows="6"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="公告详情" :visible.sync="viewDialogVisible" width="600px">
      <div class="announcement-detail">
        <h2>{{ currentAnnouncement.title }}</h2>
        <div class="meta">
          <span>发布人：{{ currentAnnouncement.authorName }}</span>
          <span>发布时间：{{ formatDate(currentAnnouncement.publishTime) }}</span>
          <span>浏览次数：{{ currentAnnouncement.viewCount }}</span>
          <el-tag :type="getPriorityType(currentAnnouncement.priority)" size="small">
            {{ getPriorityText(currentAnnouncement.priority) }}
          </el-tag>
        </div>
        <div class="content">{{ currentAnnouncement.content }}</div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="viewDialogVisible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'AnnouncementList',
  data() {
    return {
      loading: false,
      announcementList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchForm: {
        title: '',
        priority: '',
        status: ''
      },
      dialogVisible: false,
      viewDialogVisible: false,
      dialogTitle: '发布公告',
      currentAnnouncement: {},
      form: {
        id: null,
        title: '',
        content: '',
        priority: 'normal',
        expireTime: ''
      },
      rules: {
        title: [
          { required: true, message: '请输入公告标题', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入公告内容', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getAnnouncementList()
  },
  methods: {
    getAnnouncementList() {
      this.loading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      if (this.searchForm.title) {
        params.title = this.searchForm.title
      }
      if (this.searchForm.priority) {
        params.priority = this.searchForm.priority
      }
      request.get('/api/announcement/list', { params }).then(res => {
        this.announcementList = res.data.records
        this.total = res.data.total
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.getAnnouncementList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getAnnouncementList()
    },
    resetSearch() {
      this.searchForm = {
        title: '',
        priority: '',
        status: ''
      }
      this.getAnnouncementList()
    },
    handleAdd() {
      this.dialogTitle = '发布公告'
      this.form = {
        id: null,
        title: '',
        content: '',
        priority: 'normal',
        expireTime: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑公告'
      this.form = {
        id: row.id,
        title: row.title,
        content: row.content,
        priority: row.priority,
        expireTime: row.expireTime
      }
      this.dialogVisible = true
    },
    handleView(row) {
      request.get(`/api/announcement/${row.id}`).then(res => {
        this.currentAnnouncement = res.data
        this.viewDialogVisible = true
      })
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.form.id) {
            request.put('/api/announcement', this.form).then(() => {
              this.$message.success('更新成功')
              this.dialogVisible = false
              this.getAnnouncementList()
            })
          } else {
            request.post('/api/announcement', this.form).then(() => {
              this.$message.success('发布成功')
              this.dialogVisible = false
              this.getAnnouncementList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该公告吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request.delete(`/api/announcement/${row.id}`).then(() => {
          this.$message.success('删除成功')
          this.getAnnouncementList()
        })
      }).catch(() => {})
    },
    getPriorityType(priority) {
      const typeMap = {
        high: 'danger',
        normal: 'primary',
        low: 'info'
      }
      return typeMap[priority] || 'info'
    },
    getPriorityText(priority) {
      const textMap = {
        high: '高',
        normal: '普通',
        low: '低'
      }
      return textMap[priority] || priority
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
.announcement-container {
  .search-form {
    margin-bottom: 20px;
  }
  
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
  
  .announcement-detail {
    h2 {
      text-align: center;
      margin-bottom: 20px;
    }
    
    .meta {
      text-align: center;
      margin-bottom: 20px;
      color: #909399;
      font-size: 14px;
      
      span {
        margin: 0 10px;
      }
    }
    
    .content {
      line-height: 1.8;
      white-space: pre-wrap;
    }
  }
}
</style>
