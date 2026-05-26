<template>
  <main class="login-page">
    <section class="login-card">
      <h1>沐爪宠物洗护</h1>
      <p>管理后台</p>
      <el-form :model="form" @submit.prevent>
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" placeholder="密码" type="password" show-password />
        </el-form-item>
        <el-button type="primary" class="login-button" :loading="loading" @click="login">登录</el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from "vue"
import { useRouter } from "vue-router"
import { ElMessage } from "element-plus"
import { http } from "../api"

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: "admin", password: "Admin@123456" })

async function login() {
  loading.value = true
  try {
    const data = await http.post("/api/admin/auth/login", form)
    localStorage.setItem("admin_token", data.token)
    localStorage.setItem("permissions", JSON.stringify(data.permissions || []))
    router.push("/bookings")
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  min-height: 100%;
  place-items: center;
  background: linear-gradient(135deg, #203c37, #2f6f5f 55%, #f0755f);
}

.login-card {
  width: min(380px, calc(100vw - 32px));
  padding: 32px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 18px 44px rgba(35, 48, 47, 0.2);
}

h1 {
  margin: 0;
}

p {
  margin: 8px 0 24px;
  color: #66736f;
}

.login-button {
  width: 100%;
}
</style>
