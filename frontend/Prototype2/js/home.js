/* =========================================================
   AgriFund · 首页原型交互脚本
   ========================================================= */
(function () {
  "use strict";

  const $ = (s, r) => (r || document).querySelector(s);
  const $$ = (s, r) => Array.from((r || document).querySelectorAll(s));

  /* ---------- 顶部进度条 ---------- */
  const progress = $("#progress");
  function onScroll() {
    const h = document.documentElement;
    const sc = h.scrollTop / (h.scrollHeight - h.clientHeight || 1);
    progress.style.width = (sc * 100) + "%";

    // 导航样式
    $("#nav").classList.toggle("scrolled", h.scrollTop > 20);

    // 返回顶部
    $("#toTop").classList.toggle("show", h.scrollTop > 600);

    // 滚动高亮当前区块
    const links = $$(".nav-links a");
    let current = "";
    links.forEach((l) => {
      const id = l.getAttribute("href").slice(1);
      const sec = document.getElementById(id);
      if (sec && sec.getBoundingClientRect().top <= 120) current = id;
    });
    links.forEach((l) =>
      l.classList.toggle("active", l.getAttribute("href") === "#" + current)
    );
  }
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  /* ---------- 返回顶部 ---------- */
  $("#toTop").addEventListener("click", () =>
    window.scrollTo({ top: 0, behavior: "smooth" })
  );

  /* ---------- 移动端菜单 ---------- */
  const burger = $("#burger");
  const navLinks = $("#navLinks");
  burger.addEventListener("click", () => {
    navLinks.classList.toggle("open");
    burger.classList.toggle("active");
  });
  navLinks.addEventListener("click", (e) => {
    if (e.target.tagName === "A") navLinks.classList.remove("open");
  });

  /* ---------- 数字滚动 ---------- */
  function animateCount(el) {
    const target = parseFloat(el.dataset.count);
    const decimals = parseInt(el.dataset.decimals || "0", 10);
    const dur = 1600;
    const start = performance.now();
    function fmt(v) {
      if (decimals > 0) return v.toFixed(decimals);
      return Math.round(v).toLocaleString("zh-CN");
    }
    function tick(now) {
      const t = Math.min((now - start) / dur, 1);
      const eased = 1 - Math.pow(1 - t, 3);
      el.textContent = fmt(target * eased);
      if (t < 1) requestAnimationFrame(tick);
      else el.textContent = fmt(target);
    }
    requestAnimationFrame(tick);
  }

  /* ---------- 进入视口：淡入 + 数字滚动 ---------- */
  const io = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        const el = entry.target;
        el.classList.add("revealed");
        el.querySelectorAll(".count").forEach((c) => {
          if (!c.dataset.done) { c.dataset.done = "1"; animateCount(c); }
        });
        io.unobserve(el);
      });
    },
    { threshold: 0.18 }
  );

  $$("[data-reveal]").forEach((el) => io.observe(el));

  /* ---------- Hero 面板轻量视差 ---------- */
  const panel = $("#heroPanel");
  if (panel && window.matchMedia("(pointer: fine)").matches) {
    const hero = $(".hero");
    hero.addEventListener("mousemove", (e) => {
      const r = hero.getBoundingClientRect();
      const x = (e.clientX - r.left) / r.width - 0.5;
      const y = (e.clientY - r.top) / r.height - 0.5;
      panel.style.transform = "translate(" + (x * 8) + "px," + (y * 8) + "px)";
    });
    hero.addEventListener("mouseleave", () => { panel.style.transform = ""; });
  }
})();
