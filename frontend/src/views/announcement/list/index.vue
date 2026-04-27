<template>
  <div class="announcement-container">
    <el-card>
      <div slot="header">
        <span>公告列表</span>
        <el-button type="primary" size="small" style="float: right" v-if="isAdmin">
          <i class="el-icon-plus"></i> 发布公告
        </el-button>
      </div>
      <el-table :data="announcementList" border stripe>
        <el-table-column prop="title" label="标题" width="300"></el-table-column>
        <el-table-column prop="content" label="内容" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template slot-scope="scope">
            <el-tag :type="getPriorityType(scope.row.priority)">
              {{ getPriorityText(scope.row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="发布人" width="100"></el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180"></el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100"></el-table-column>
        <el-table-column label="操作" width="150" v-if="isAdmin">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small" class="el-button--text-danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AnnouncementList',
  data() {
    return {
      isAdmin: true,
      announcementList: [
        { title: '关于实验室安全检查的通知', content: '为确保实验室安全，定于本周五下午2:00进行全实验室安全检查，请各实验室提前做好准备工作。', priority: 'high', authorName: '系统管理员', publishTime: '2024-01-15 10:00:00', viewCount: 150 },
        { title: '新设备培训通知', content: '新购置的高效液相色谱仪已安装调试完成，定于下周三上午9:00在分析室A进行设备操作培训，请相关人员准时参加。', priority: 'normal', authorName: '张管理员', publishTime: '2024-01-14 09:00:00', viewCount: 85 },
        { title: '假期实验室安排', content: '国庆假期期间，实验室将安排值班人员，如需使用设备请提前预约。祝大家节日快乐！', priority: 'low', authorName: '系统管理员', publishTime: '2024-01-10 14:00:00', viewCount: 200 }
      ]
    }
  },
  methods: {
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
    }
  }
}
</script>

<style lang="scss" scoped>
.announcement-container {
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>