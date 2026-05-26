<template>
  <section class="panel">
    <div class="toolbar">
      <h2>账号管理</h2>
      <el-button type="primary" @click="create">新增账号</el-button>
    </div>
    <el-table :data="rows" border>
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="displayName" label="名称" />
      <el-table-column prop="enabled" label="启用" />
      <el-table-column label="角色">
        <template #default="{ row }">{{ row.roles.map(r => r.name).join(", ") }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="edit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="账号" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="编辑时留空则不修改" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.displayName" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple style="width: 100%">
            <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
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
const roles = ref([])
const visible = ref(false)
const editingId = ref(null)
const form = reactive({ username: "", password: "", displayName: "", enabled: true, roleIds: [] })

async function load() {
  rows.value = await http.get("/api/admin/users")
  roles.value = await http.get("/api/admin/roles")
}

function create() {
  editingId.value = null
  Object.assign(form, { username: "", password: "", displayName: "", enabled: true, roleIds: [] })
  visible.value = true
}

function edit(row) {
  editingId.value = row.id
  Object.assign(form, { username: row.username, password: "", displayName: row.displayName, enabled: row.enabled, roleIds: row.roles.map(r => r.id) })
  visible.value = true
}

async function save() {
  if (editingId.value) {
    await http.patch(`/api/admin/users/${editingId.value}`, form)
  } else {
    await http.post("/api/admin/users", form)
  }
  ElMessage.success("已保存")
  visible.value = false
  load()
}

async function remove(row) {
  await http.delete(`/api/admin/users/${row.id}`)
  ElMessage.success("已删除")
  load()
}

onMounted(load)
</script>
