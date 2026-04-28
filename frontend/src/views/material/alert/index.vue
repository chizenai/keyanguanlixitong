<template>
  <div class="alert-container">
    <el-card>
      <div slot="header">
        <span>库存提醒</span>
        <el-button type="primary" size="small" style="float: right" @click="refreshData">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>

      <el-alert
        title="当前有 "
        type="warning"
        show-icon
        style="margin-bottom: 20px"
      >
        <template slot="title">
          <span>当前有 <strong style="color: #f56c6c">{{ lowStockList.length }}</strong> 种材料库存不足，请及时补货</span>
        </template>
      </el-alert>

      <el-table :data="lowStockList" border stripe v-loading="loading">
        <el-table-column prop="materialName" label="材料名称" width="200"></el-table-column>
        <el-table-column prop="materialCode" label="材料编号" width="150"></el-table-column>
        <el-table-column prop="materialType" label="材料类型" width="120"></el-table-column>
        <el-table-column prop="specification" label="规格" width="150"></el-table-column>
        <el-table-column prop="stockQuantity" label="当前库存" width="100">
          <template slot-scope="scope">
            <span class="low-stock">{{ scope.row.stockQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存" width="100"></el-table-column>
        <el-table-column prop="isHazardous" label="危化品" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isHazardous === 1" type="danger">是</el-tag>
            <el-tag v-else type="success">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="storageCondition" label="存储条件" width="200"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleStockIn(scope.row)">入库补货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="lowStockList.length === 0 && !loading" description="暂无库存提醒"></el-empty>
    </el-card>

    <el-dialog title="入库补货" :visible.sync="stockDialogVisible" width="400px">
      <el-descriptions :column="1" border style="margin-bottom: 20px">
        <el-descriptions-item label="材料名称">{{ currentMaterial.materialName }}</el-descriptions-item>
        <el-descriptions-item label="当前库存">
          <span class="low-stock">{{ currentMaterial.stockQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="最低库存">{{ currentMaterial.minStock }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="stockForm" :rules="stockRules" ref="stockForm" label-width="80px">
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="stockForm.quantity" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="stockForm.supplier" placeholder="请输入供应商"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="stockForm.remark" placeholder="请输入备注" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="stockDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleStockSubmit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'MaterialAlert',
  data() {
    return {
      loading: false,
      lowStockList: [],
      stockDialogVisible: false,
      currentMaterial: {},
      stockForm: {
        quantity: 1,
        supplier: '',
        remark: ''
      },
      stockRules: {
        quantity: [
          { required: true, message: '请输入入库数量', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getLowStockList()
  },
  methods: {
    getLowStockList() {
      this.loading = true
      request.get('/api/material/low-stock').then(res => {
        this.lowStockList = res.data
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    refreshData() {
      this.getLowStockList()
      this.$message.success('已刷新')
    },
    handleStockIn(row) {
      this.currentMaterial = row
      this.stockForm = {
        quantity: 1,
        supplier: '',
        remark: ''
      }
      this.stockDialogVisible = true
    },
    handleStockSubmit() {
      this.$refs.stockForm.validate((valid) => {
        if (valid) {
          const data = {
            materialId: this.currentMaterial.id,
            quantity: this.stockForm.quantity,
            supplier: this.stockForm.supplier,
            remark: this.stockForm.remark
          }
          request.post('/api/material/stock/in', data).then(() => {
            this.$message.success('入库成功')
            this.stockDialogVisible = false
            this.getLowStockList()
          })
        }
      })
    },
    getAlertType(type) {
      const typeMap = {
        low_stock: 'warning',
        hazardous: 'danger'
      }
      return typeMap[type] || 'info'
    },
    getAlertText(type) {
      const textMap = {
        low_stock: '库存不足',
        hazardous: '危化品提醒'
      }
      return textMap[type] || type
    }
  }
}
</script>

<style lang="scss" scoped>
.alert-container {
  .low-stock {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
