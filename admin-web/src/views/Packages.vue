<template>
  <section class="panel">
    <div class="toolbar">
      <h2>套餐管理</h2>
      <el-button type="primary" @click="create">新增套餐</el-button>
    </div>
    <el-table :data="rows" border>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="description" label="说明" />
      <el-table-column prop="displayPriceCent" label="展示价(分)" />
      <el-table-column prop="depositCent" label="定金(分)" />
      <el-table-column prop="durationMinutes" label="时长" />
      <el-table-column prop="enabled" label="启用" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="edit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="套餐" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="展示价(分)"><el-input-number v-model="form.displayPriceCent" :min="1" /></el-form-item>
        <el-form-item label="定金(分)"><el-input-number v-model="form.depositCent" :min="1" /></el-form-item>
        <el-form-item label="时长"><el-input-number v-model="form.durationMinutes" :min="1" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { http } from "../api"

const rows = ref([])
const visible = ref(false)
const editingId = ref(null)
const form = reactive({ name: "", description: "", displayPriceCent: 8800, depositCent: 3000, durationMinutes: 60, sortOrder: 10, enabled: true })

async function load() {
  rows.value = await http.get("/api/admin/service-packages")
}

function create() {
  editingId.value = null
  Object.assign(form, { name: "", description: "", displayPriceCent: 8800, depositCent: 3000, durationMinutes: 60, sortOrder: 10, enabled: true })
  visible.value = true
}

function edit(row) {
  editingId.value = row.id
  Object.assign(form, row)
  visible.value = true
}

async function save() {
  if (editingId.value) {
    await http.patch(`/api/admin/service-packages/${editingId.value}`, form)
  } else {
    await http.post("/api/admin/service-packages", form)
  }
  ElMessage.success("已保存")
  visible.value = false
  load()
}

async function remove(row) {
  await http.delete(`/api/admin/service-packages/${row.id}`)
  ElMessage.success("已删除")
  load()
}

onMounted(load)
</script>
