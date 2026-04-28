<template>
  <div class="booking-container">
    <el-card>
      <div slot="header">
        <span>设备预约</span>
        <el-button type="primary" size="small" style="float: right" @click="handleAdd">
          <i class="el-icon-plus"></i> 新增预约
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="状态">
            <el-select v-model="searchStatus" placeholder="请选择状态" clearable @change="getBookingList">
              <el-option label="待审核" value="pending"></el-option>
              <el-option label="已批准" value="approved"></el-option>
              <el-option label="已拒绝" value="rejected"></el-option>
              <el-option label="已取消" value="cancelled"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getBookingList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="bookingList" border stripe v-loading="loading">
        <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
        <el-table-column prop="userName" label="预约人" width="120"></el-table-column>
        <el-table-column prop="purpose" label="使用目的" width="200"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template slot-scope="scope">
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'" @click="handleApprove(scope.row)">批准</el-button>
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'" class="el-button--text-danger" @click="handleReject(scope.row)">拒绝</el-button>
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'" @click="handleCancel(scope.row)">取消</el-button>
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

    <el-dialog title="新增预约" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="设备" prop="equipmentId">
          <el-select v-model="form.equipmentId" placeholder="请选择设备" style="width: 100%">
            <el-option
              v-for="item in equipmentList"
              :key="item.id"
              :label="item.equipmentName"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="使用目的" prop="purpose">
          <el-input type="textarea" v-model="form.purpose" placeholder="请输入使用目的" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="拒绝原因" :visible.sync="rejectDialogVisible" width="400px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="原因">
          <el-input type="textarea" v-model="rejectForm.reason" placeholder="请输入拒绝原因" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReject">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'EquipmentBooking',
  data() {
    return {
      loading: false,
      bookingList: [],
      equipmentList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchStatus: '',
      dialogVisible: false,
      rejectDialogVisible: false,
      currentBookingId: null,
      form: {
        equipmentId: null,
        purpose: '',
        startTime: '',
        endTime: ''
      },
      rejectForm: {
        reason: ''
      },
      rules: {
        equipmentId: [
          { required: true, message: '请选择设备', trigger: 'change' }
        ],
        purpose: [
          { required: true, message: '请输入使用目的', trigger: 'blur' }
        ],
        startTime: [
          { required: true, message: '请选择开始时间', trigger: 'change' }
        ],
        endTime: [
          { required: true, message: '请选择结束时间', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.getBookingList()
    this.getEquipmentList()
  },
  methods: {
    getBookingList() {
      this.loading = true
      request.get('/api/equipment/booking/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          status: this.searchStatus
        }
      }).then(res => {
        this.bookingList = res.data.records
        this.total = res.data.total
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getEquipmentList() {
      request.get('/api/equipment/all').then(res => {
        this.equipmentList = res.data
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.getBookingList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getBookingList()
    },
    resetSearch() {
      this.searchStatus = ''
      this.getBookingList()
    },
    handleAdd() {
      this.form = {
        equipmentId: null,
        purpose: '',
        startTime: '',
        endTime: ''
      }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          request.post('/api/equipment/booking', this.form).then(() => {
            this.$message.success('预约成功')
            this.dialogVisible = false
            this.getBookingList()
          })
        }
      })
    },
    handleApprove(row) {
      this.$confirm('确定要批准该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request.put(`/api/equipment/booking/${row.id}/approve`).then(() => {
          this.$message.success('已批准')
          this.getBookingList()
        })
      }).catch(() => {})
    },
    handleReject(row) {
      this.currentBookingId = row.id
      this.rejectForm.reason = ''
      this.rejectDialogVisible = true
    },
    submitReject() {
      if (!this.rejectForm.reason) {
        this.$message.warning('请输入拒绝原因')
        return
      }
      request.put(`/api/equipment/booking/${this.currentBookingId}/reject`, null, {
        params: {
          reason: this.rejectForm.reason
        }
      }).then(() => {
        this.$message.success('已拒绝')
        this.rejectDialogVisible = false
        this.getBookingList()
      })
    },
    handleCancel(row) {
      this.$confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('已取消')
        this.getBookingList()
      }).catch(() => {})
    },
    getStatusType(status) {
      const typeMap = {
        pending: 'warning',
        approved: 'success',
        rejected: 'danger',
        cancelled: 'info'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        pending: '待审核',
        approved: '已批准',
        rejected: '已拒绝',
        cancelled: '已取消'
      }
      return textMap[status] || status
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
.booking-container {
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
}
</style>
