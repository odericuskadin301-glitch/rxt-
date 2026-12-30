<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import authState, { isLoggedIn, clearAuth } from '@/store/auth'
import logo from '@/assets/ba/app-title.png'

const router = useRouter()
const route = useRoute()

const items = [
  { to: '/', label: '首页', exact: true },
  { to: '/goods', label: '农产品' },
  { to: '/demands', label: '求购需求' },
  { to: '/experts', label: '专家咨询' },
  { to: '/knowledge', label: '农业知识' },
  { to: '/banks', label: '融资服务' },
  { to: '/qa', label: '问答社区' },
]

const scrolled = ref(false)
const open = ref(false)
const active = computed(() => route.path)
const isActive = (item) => (item.exact ? active.value === item.to : active.value.startsWith(item.to))
const workbench = computed(() => {
  const r = authState.userInfo?.role
  return r === 'ADMIN' ? '/admin' : r === 'BANK' ? '/bank' : r === 'EXPERT' ? '/expert' : '/me'
})

function onScroll() {
  scrolled.value = window.scrollY > 20
}
function goAuth(tab) {
  router.push({ path: '/auth', query: tab ? { tab } : undefined })
}
function logout() {
  clearAuth()
  router.push('/')
}

onMounted(() => window.addEventListener('scroll', onScroll, { passive: true }))
onBeforeUnmount(() => window.removeEventListener('scroll', onScroll))
</script>

<template>
  <header class="nav ba-topbar" :class="{ scrolled }">
    <div class="nav-inner">
      <router-link class="nav-logo" to="/" aria-label="AgriFund 首页">
        <img class="logo-img" :src="logo" alt="AgriFund 农业产业基金服务平台" />
      </router-link>

      <nav class="nav-links" :class="{ open }" aria-label="主导航">
        <router-link
          v-for="it in items"
          :key="it.to"
          :to="it.to"
          :class="{ active: isActive(it) }"
          @click="open = false"
        >{{ it.label }}</router-link>
      </nav>

      <div class="nav-actions">
        <template v-if="isLoggedIn()">
          <router-link class="ba-button ba-button--secondary ba-button--sm" :to="workbench">工作台</router-link>
          <span class="user-chip">{{ authState.userInfo?.nickname || authState.userInfo?.username || '用户' }}</span>
          <a class="ba-button ba-button--secondary ba-button--sm" href="#" @click.prevent="logout">退出</a>
        </template>
        <template v-else>
          <a class="ba-button ba-button--secondary ba-button--sm login-btn" href="#" @click.prevent="goAuth()">登录</a>
          <a class="ba-button ba-button--sm" href="#" @click.prevent="goAuth('register')">注册</a>
        </template>
        <button class="burger" :class="{ active: open }" @click="open = !open" aria-label="菜单" :aria-expanded="open">
          <span></span><span></span><span></span>
        </button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.nav {
  position: fixed;
  left: 0;
  top: 0;
  right: 0;
  height: var(--nav-h);
  z-index: 90;
  padding: 0;
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid transparent;
  transition: border-color 0.25s ease, box-shadow 0.25s ease;
}
.nav.scrolled {
  border-bottom-color: #c7dff0;
  box-shadow: 0 6px 18px rgba(45, 76, 114, 0.12);
}
.nav-inner {
  max-width: 1240px;
  height: 100%;
  margin: 0 auto;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}
.nav-logo {
  display: flex;
  align-items: center;
  flex: none;
}
.logo-img {
  height: 42px;
  width: auto;
  filter: drop-shadow(0 2px 2px rgba(45, 76, 114, 0.12));
}
.nav-links {
  display: flex;
  gap: 4px;
}
.nav-links a {
  position: relative;
  padding: 8px 14px;
  font-size: 14px;
  font-weight: 700;
  color: var(--muted);
  letter-spacing: -0.01em;
  transition: color 0.2s ease;
}
.nav-links a::after {
  content: "";
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 2px;
  height: 3px;
  background: var(--yellow);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.25s ease;
}
.nav-links a:hover,
.nav-links a.active {
  color: var(--ink);
}
.nav-links a:hover::after,
.nav-links a.active::after {
  transform: scaleX(1);
}
.nav-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-chip {
  font-size: 13px;
  font-weight: 700;
  color: var(--ink);
  background: var(--accent-soft);
  border: 1px solid #b9dff2;
  border-radius: 999px;
  padding: 6px 14px;
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.burger {
  display: none;
  width: 42px;
  height: 42px;
  background: #fff;
  border: 1px solid #c7dff0;
  border-radius: 4px;
}
.burger span {
  display: block;
  width: 18px;
  height: 2px;
  background: var(--ink);
  margin: 4px auto;
}

@media (max-width: 980px) {
  .nav-links {
    position: absolute;
    left: 0;
    right: 0;
    top: var(--nav-h);
    flex-direction: column;
    background: #fff;
    border-bottom: 2px solid var(--accent);
    box-shadow: 0 12px 24px rgba(45, 76, 114, 0.14);
    padding: 10px 20px;
    display: none;
  }
  .nav-links.open {
    display: flex;
  }
  .burger {
    display: block;
  }
  .login-btn {
    display: none;
  }
}
@media (max-width: 560px) {
  .nav-inner {
    padding: 0 16px;
  }
  .logo-img {
    height: 34px;
  }
}
</style>
