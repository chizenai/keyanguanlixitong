<template>
  <div class="repair-container">
    <el-card>
      <div slot="header">
        <span>设备维修</span>
        <el-button type="primary" size="small" style="float: right" @click="handleAdd">
          <i class="el-icon-plus"></i> 新增报修
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="状态">
            <el-select v-model="searchStatus" placeholder="请选择状态" clearable @change="getFaultList">
              <el-option label="待处理" value="pending"></el-option>
              <el-option label="处理中" value="processing"></el-option>
              <el-option label="已修复" value="repaired"></el-option>
              <el-option label="无法修复" value="cannot_repair"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getFaultList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="faultList" border stripe v-loading="loading">
        <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
        <el-table-column prop="reporterName" label="报修人" width="120"></el-table-column>
        <el-table-column prop="faultDescription" label="故障描述" width="300"></el-table-column>
        <el-table-column prop="reportTime" label="报修时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.reportTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small" v-if="scope.row.status === 'pending' || scope.row.status === 'processing'" @click="handleProcess(scope.row)">处理</el-button>
            <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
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
        <el-form-item label="故障描述" prop="faultDescription">
          <el-input type="textarea" v-model="form.faultDescription" placeholder="请描述故障情况" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="处理维修" :visible.sync="processDialogVisible" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(currentFault.status)">{{ getStatusText(currentFault.status) }}</el-tag>
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="processForm.status" placeholder="请选择处理状态" style="width: 100%">
            <el-option label="处理中" value="processing"></el-option>
            <el-option label="已修复" value="repaired"></el-option>
            <el-option label="无法修复" value="cannot_repair"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理结果" prop="handleResult">
          <el-input type="textarea" v-model="processForm.handleResult" placeholder="请输入处理结果" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="维修费用" prop="cost">
          <el-input-number v-model="processForm.cost" :precision="2" :min="0" placeholder="请输入维修费用"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="processDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitProcess">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="查看详情" :visible.sync="viewDialogVisible" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="设备名称">{{ currentFault.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="报修人">{{ currentFault.reporterName }}</el-descriptions-item>
        <el-descriptions-item label="报修时间">{{ formatDate(currentFault.reportTime) }}</el-descriptions-item>
        <el-descriptions-item label="故障描述">{{ currentFault.faultDescription }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="getStatusType(currentFault.status)">{{ getStatusText(currentFault.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentFault.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ formatDate(currentFault.handleTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果">{{ currentFault.handleResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="维修费用">{{ currentFault.cost || '-' }}</el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="viewDialogVisible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'EquipmentRepair',
  data() {
    return {
      loading: false,
      faultList: [],
      equipmentList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchStatus: '',
      dialogVisible: false,
      processDialogVisible: false,
      viewDialogVisible: false,
      dialogTitle: '新增报修',
      currentFault: {},
      form: {
        equipmentId: null,
        faultDescription: ''
      },
      processForm: {
        status: '',
        handleResult: '',
        cost: null
      },
      rules: {
        equipmentId: [
          { required: true, message: '请选择设备', trigger: 'change' }
        ],
        faultDescription: [
          { required: true, message: '请描述故障情况', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getFaultList()
    this.getEquipmentList()
  },
  methods: {
    getFaultList() {
      this.loading = true
      request.get('/api/equipment/fault/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          status: this.searchStatus
        }
      }).then(res => {
        this.faultList = res.data.records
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
      this.getFaultList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getFaultList()
    },
    resetSearch() {
      this.searchStatus = ''
      this.getFaultList()
    },
    handleAdd() {
      this.dialogTitle = '新增报修'
      this.form = {
        equipmentId: null,
        faultDescription: ''
      }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          request.post('/api/equipment/fault', this.form).then(() => {
            this.$message.success('报修成功')
            this.dialogVisible = false
            this.getFaultList()
            this.getEquipmentList()
          })
        }
      })
    },
    handleProcess(row) {
      this.currentFault = row
      this.processForm = {
        status: row.status === 'pending' ? 'processing' : row.status,
        handleResult: row.handleResult || '',
        cost: row.cost || null
      }
      this.processDialogVisible = true
    },
    submitProcess() {
      request.put(`/api/equipment/fault/${this.currentFault.id}/process`, this.processForm).then(() => {
        this.$message.success('处理成功')
        this.processDialogVisible = false
        this.getFaultList()
        this.getEquipmentList()
      })
    },
    handleView(row) {
      this.currentFault = row
      this.viewDialogVisible = true
    },
    getStatusType(status) {
      const typeMap = {
        pending: 'warning',
        processing: 'primary',
        repaired: 'success',
        cannot_repair: 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        pending: '待处理',
        processing: '处理中',
        repaired: '已修复',
        cannot_repair: '无法修复'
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
.repair-container {
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
}
</style>
