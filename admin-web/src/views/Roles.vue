<template>
  <section class="panel">
    <div class="toolbar">
      <h2>角色权限</h2>
      <el-button type="primary" @click="create">新增角色</el-button>
    </div>
    <el-table :data="rows" border>
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column label="权限">
        <template #default="{ row }">{{ row.permissions.map(p => p.name).join(", ") }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="edit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="角色" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="编码"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="权限">
          <el-select v-model="form.permissionIds" multiple style="width: 100%">
            <el-option v-for="permission in permissions" :key="permission.id" :label="permission.name" :value="permission.id" />
          </el-select>
        </el-form-item>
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
const permissions = ref([])
const visible = ref(false)
const editingId = ref(null)
const form = reactive({ code: "", name: "", permissionIds: [] })

async function load() {
  rows.value = await http.get("/api/admin/roles")
  permissions.value = await http.get("/api/admin/permissions")
}

function create() {
  editingId.value = null
  Object.assign(form, { code: "", name: "", permissionIds: [] })
  visible.value = true
}

function edit(row) {
  editingId.value = row.id
  Object.assign(form, { code: row.code, name: row.name, permissionIds: row.permissions.map(p => p.id) })
  visible.value = true
}

async function save() {
  if (editingId.value) {
    await http.patch(`/api/admin/roles/${editingId.value}`, form)
  } else {
    await http.post("/api/admin/roles", form)
  }
  ElMessage.success("已保存")
  visible.value = false
  load()
}

async function remove(row) {
  await http.delete(`/api/admin/roles/${row.id}`)
  ElMessage.success("已删除")
  load()
}

onMounted(load)
</script>
