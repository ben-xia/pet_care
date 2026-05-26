import { createRouter, createWebHistory } from "vue-router"
import Login from "./views/Login.vue"
import Layout from "./views/Layout.vue"
import Bookings from "./views/Bookings.vue"
import Packages from "./views/Packages.vue"
import Users from "./views/Users.vue"
import Roles from "./views/Roles.vue"

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/login", component: Login },
    {
      path: "/",
      component: Layout,
      redirect: "/bookings",
      children: [
        { path: "bookings", component: Bookings },
        { path: "packages", component: Packages },
        { path: "users", component: Users },
        { path: "roles", component: Roles }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  if (to.path !== "/login" && !localStorage.getItem("admin_token")) {
    next("/login")
    return
  }
  next()
})

export default router
