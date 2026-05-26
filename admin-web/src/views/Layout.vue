<template>
  <el-container class="layout">
    <el-aside width="220px">
      <div class="brand">沐爪管理</div>
      <el-menu router default-active="/bookings">
        <el-menu-item index="/bookings">预约管理</el-menu-item>
        <el-menu-item v-if="hasPermission('package:manage')" index="/packages">套餐管理</el-menu-item>
        <el-menu-item v-if="hasPermission('user:manage')" index="/users">账号管理</el-menu-item>
        <el-menu-item v-if="hasPermission('role:manage')" index="/roles">角色权限</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <span>宠物洗护预约系统</span>
        <el-button text @click="logout">退出</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from "vue-router"
import { hasPermission } from "../api"

const router = useRouter()
function logout() {
  localStorage.removeItem("admin_token")
  localStorage.removeItem("permissions")
  router.push("/login")
}
</script>

<style scoped>
.layout {
  min-height: 100%;
}

.brand {
  padding: 20px;
  color: #2f6f5f;
  font-size: 20px;
  font-weight: 900;
}

.el-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #dde6e0;
}

.el-aside {
  background: #fff;
  border-right: 1px solid #dde6e0;
}
</style>
