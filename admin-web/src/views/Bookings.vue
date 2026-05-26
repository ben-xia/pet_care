<template>
  <section class="panel">
    <div class="toolbar">
      <h2>预约管理</h2>
      <div>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 160px">
          <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
        </el-select>
        <el-date-picker v-model="query.date" value-format="YYYY-MM-DD" placeholder="日期" style="margin-left: 8px" />
        <el-button type="primary" style="margin-left: 8px" @click="load">查询</el-button>
      </div>
    </div>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="servicePackage.name" label="套餐" />
      <el-table-column prop="ownerName" label="主人" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="bookingDate" label="日期" />
      <el-table-column prop="timeSlot" label="时段" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button size="small" @click="open(row)">详情</el-button>
          <el-button size="small" type="success" @click="setStatus(row, 'CONFIRMED')">确认</el-button>
          <el-button size="small" type="warning" @click="setStatus(row, 'COMPLETED')">完成</el-button>
          <el-button size="small" type="danger" @click="refund(row)">退款</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="detailVisible" title="预约详情" width="560px">
      <pre>{{ current }}</pre>
      <el-input v-model="remark" type="textarea" placeholder="内部备注" />
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="saveRemark">保存备注</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { http } from "../api"

const statuses = ["PENDING_PAYMENT", "PAID", "CONFIRMED", "COMPLETED", "CANCELLED"]
const query = reactive({ status: "", date: "" })
const rows = ref([])
const current = ref(null)
const remark = ref("")
const detailVisible = ref(false)

async function load() {
  const data = await http.get("/api/admin/bookings", { params: query })
  rows.value = data.content
}

function open(row) {
  current.value = row
  remark.value = row.internalRemark || ""
  detailVisible.value = true
}

async function setStatus(row, status) {
  await http.patch(`/api/admin/bookings/${row.id}/status`, { status })
  ElMessage.success("状态已更新")
  load()
}

async function saveRemark() {
  await http.patch(`/api/admin/bookings/${current.value.id}/remark`, { remark: remark.value })
  ElMessage.success("备注已保存")
  detailVisible.value = false
  load()
}

async function refund(row) {
  const amountCent = row.servicePackage.depositCent
  await http.post(`/api/admin/bookings/${row.id}/refunds`, { amountCent, reason: "后台手动退款" })
  ElMessage.success("退款申请已提交")
}

onMounted(load)
</script>
