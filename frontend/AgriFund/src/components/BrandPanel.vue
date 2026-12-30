<script setup>
import { computed } from 'vue'
import logo from '@/assets/ba/app-title.png'

const props = defineProps({
  mode: { type: String, default: 'login' },
})

const COPY = {
  login: {
    eyebrow: 'AGRICULTURAL FUND PLATFORM',
    title: '让每一寸土地<br />都值得被投资',
    desc: '连接农户、采购方与资本，构建可信、透明、高效的农业融资生态。',
    foot: '安全 · 可信 · 高效',
  },
  register: {
    eyebrow: 'CREATE YOUR ACCOUNT',
    title: '从这里，播种<br />你的农业未来',
    desc: '三步完成注册，即刻开启你的农业投资与融资之旅。',
    foot: '简单 · 快捷 · 安心',
  },
}

const copy = computed(() => COPY[props.mode] || COPY.login)
</script>

<template>
  <aside class="brand">
    <div class="brand-stripes" aria-hidden="true"><i></i><i></i><i></i></div>

    <header class="brand-top">
      <img class="brand-logo" :src="logo" alt="AgriFund 农业产业基金服务平台" />
      <span class="brand-code">/ 农业产业基金</span>
    </header>

    <div class="brand-body">
      <p class="ba-eyebrow">{{ copy.eyebrow }}</p>
      <h1 class="brand-title" v-html="copy.title"></h1>
      <p class="brand-desc">{{ copy.desc }}</p>
    </div>

    <div class="brand-deco" aria-hidden="true">
      <span class="tri tri-a"></span>
      <span class="tri tri-b"></span>
      <span class="tri tri-c"></span>
      <span class="tri tri-d"></span>
    </div>

    <footer class="brand-foot">
      <span class="index">01</span>
      <span class="rule"></span>
      <span>{{ copy.foot }}</span>
    </footer>
  </aside>
</template>

<style scoped>
.brand {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 34px 38px;
  color: #f3f9ff;
  background: linear-gradient(165deg, #2d4c72 0%, #203b5a 100%);
  overflow: hidden;
  isolation: isolate;
}
.brand::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -2;
  background: url("../assets/ba/background/UITex_BGPoliLight_1.png") center / 620px auto no-repeat;
  mix-blend-mode: screen;
  opacity: 0.22;
}
.brand::after {
  content: "";
  position: absolute;
  right: -70px;
  top: -70px;
  width: 300px;
  height: 300px;
  border: 2px solid rgba(114, 218, 255, 0.35);
  transform: rotate(18deg);
  z-index: -1;
}
.brand-stripes {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 5px;
  display: flex;
}
.brand-stripes i {
  flex: 1;
  background: var(--accent);
}
.brand-stripes i:nth-child(2) {
  background: #ffffff55;
}
.brand-stripes i:nth-child(3) {
  background: var(--yellow);
}
.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.brand-logo {
  height: 38px;
  width: auto;
  padding: 5px 10px;
  background: #fff;
  border-radius: 5px;
  box-shadow: 0 3px 8px rgba(0, 0, 0, 0.22);
}
.brand-code {
  font-size: 11px;
  color: rgba(243, 249, 255, 0.62);
  letter-spacing: 0.08em;
}
.brand-body {
  margin-top: auto;
  margin-bottom: auto;
  max-width: 390px;
}
.brand-body .ba-eyebrow {
  color: var(--accent);
  margin-bottom: 18px;
}
.brand-title {
  font-size: 44px;
  font-weight: 800;
  line-height: 1.2;
  letter-spacing: -0.035em;
}
.brand-desc {
  margin-top: 20px;
  font-size: 14px;
  line-height: 1.95;
  color: rgba(243, 249, 255, 0.74);
  max-width: 330px;
  border-left: 3px solid var(--accent);
  padding-left: 16px;
}
.brand-deco {
  position: absolute;
  right: 24px;
  bottom: 84px;
  width: 130px;
  height: 90px;
  opacity: 0.55;
}
.tri {
  position: absolute;
  width: 0;
  height: 0;
  border-style: solid;
}
.tri-a {
  right: 0;
  bottom: 0;
  border-width: 0 0 64px 64px;
  border-color: transparent transparent var(--accent) transparent;
}
.tri-b {
  right: 46px;
  bottom: 22px;
  border-width: 0 0 34px 34px;
  border-color: transparent transparent rgba(255, 255, 255, 0.55) transparent;
}
.tri-c {
  right: 84px;
  bottom: 0;
  border-width: 0 0 22px 22px;
  border-color: transparent transparent var(--yellow) transparent;
}
.tri-d {
  right: 10px;
  bottom: 74px;
  width: 46px;
  height: 2px;
  background: var(--accent);
  transform: rotate(-30deg);
}
.brand-foot {
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
  z-index: 1;
}
.index {
  font-family: var(--mono);
  font-size: 12px;
  color: var(--accent);
  border: 1px solid rgba(114, 218, 255, 0.5);
  border-radius: 3px;
  padding: 2px 6px;
}
.rule {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.22);
}
.brand-foot > span:last-child {
  font-size: 12px;
  letter-spacing: 0.16em;
  color: rgba(243, 249, 255, 0.6);
}
@media (max-width: 860px) {
  .brand {
    padding: 24px 24px 28px;
  }
  .brand-title {
    font-size: 32px;
  }
  .brand-deco {
    display: none;
  }
}
</style>
