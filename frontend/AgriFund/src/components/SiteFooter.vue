<script setup>
const cols = [
  { title: '产品', links: ['融资申请', '农产品交易', '专家咨询'] },
  { title: '支持', links: ['农业知识', '帮助中心', '意见反馈'] },
  { title: '联系', links: ['关于我们', '服务热线 400-000-0000', 'service@agrifund.cn'] },
]
</script>

<template>
  <footer class="footer">
    <div class="footer-grid">
      <div class="f-brand">
        <span class="brand-word">AGRIFUND</span>
        <p>连接农户、采购方与资本，构建可信、透明、高效的农业融资生态。</p>
      </div>
      <div v-for="col in cols" :key="col.title" class="f-col">
        <h4>{{ col.title }}</h4>
        <a v-for="link in col.links" :key="link" href="#">{{ link }}</a>
      </div>
    </div>
    <div class="footer-bar">
      <span>© 2026 AgriFund. 农业产业基金服务平台</span>
      <span>备案号：演示原型</span>
      <svg class="ba-motifs" viewBox="0 0 72 16" fill="none" aria-hidden="true">
        <path d="M8 2 14 14H2L8 2Z" stroke="currentColor" stroke-width="1.2" />
        <path d="M26 3l11 10M37 3 26 13" stroke="currentColor" stroke-width="1.2" />
        <path d="M54 2v12M48 8h12" stroke="currentColor" stroke-width="1.2" />
        <circle cx="66" cy="8" r="5.5" stroke="currentColor" stroke-width="1.2" />
      </svg>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: 96px;
  background: linear-gradient(180deg, #2d4c72 0%, #203b5a 100%);
  color: #fff;
  border-top: 4px solid var(--accent);
  position: relative;
  isolation: isolate;
}
.footer::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background: url("../assets/ba/background/UITex_BGPoliLight_4.png") center / 900px auto no-repeat;
  mix-blend-mode: screen;
  opacity: 0.16;
}
.footer-grid {
  max-width: 1240px;
  margin: 0 auto;
  padding: 60px 28px 40px;
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1fr;
  gap: 40px;
}
.brand-word {
  display: inline-block;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 0.02em;
  color: #fff;
  padding-bottom: 6px;
  border-bottom: 4px solid var(--yellow);
  margin-bottom: 16px;
}
.f-brand p {
  font-size: 13px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.66);
  max-width: 300px;
}
.f-col h4 {
  font-size: 12px;
  letter-spacing: 0.18em;
  color: var(--accent);
  margin-bottom: 18px;
}
.f-col a {
  display: block;
  font-size: 13.5px;
  color: rgba(255, 255, 255, 0.76);
  padding: 6px 0;
  transition: color 0.2s ease;
}
.f-col a:hover {
  color: var(--accent);
}
.footer-bar {
  max-width: 1240px;
  margin: 0 auto;
  padding: 20px 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.16);
  font-size: 11px;
  color: rgba(255, 255, 255, 0.55);
}
.footer-bar .ba-motifs {
  color: #9fd8f0;
  margin-left: auto;
}
@media (max-width: 720px) {
  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }
  .footer-bar .ba-motifs {
    display: none;
  }
}
</style>
