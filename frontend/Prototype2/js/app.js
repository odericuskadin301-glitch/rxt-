/* =========================================================
   AgriFund · 登录 / 注册 原型 Ⅱ 交互脚本
   ========================================================= */
(function () {
  "use strict";

  const $ = (s, r) => (r || document).querySelector(s);
  const $$ = (s, r) => Array.from((r || document).querySelectorAll(s));

  /* ---------- Toast ---------- */
  const toastWrap = $("#toastWrap");
  function toast(msg, type = "info", ms = 2600) {
    const el = document.createElement("div");
    el.className = "toast " + type;
    el.innerHTML = '<span class="t-bar"></span><span>' + msg + "</span>";
    toastWrap.appendChild(el);
    setTimeout(() => {
      el.classList.add("out");
      el.addEventListener("animationend", () => el.remove(), { once: true });
    }, ms);
  }

  /* ---------- 方形准星光标 ---------- */
  const reticle = $(".reticle");
  let reticleOn = false;
  window.addEventListener("mousemove", (e) => {
    if (!reticleOn) { reticle.style.opacity = ".85"; reticleOn = true; }
    reticle.style.transform = "translate(" + e.clientX + "px," + e.clientY + "px)";
  });

  /* ---------- 图形验证码（直角风格） ---------- */
  const captchaBox = $("#captchaBox");
  const CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
  let captchaText = "";
  const canvas = document.createElement("canvas");
  captchaBox.appendChild(canvas);

  function drawCaptcha() {
    const w = 126, h = 48;
    canvas.width = w * 2;
    canvas.height = h * 2;
    const ctx = canvas.getContext("2d");
    ctx.scale(2, 2);
    ctx.fillStyle = "#ffffff";
    ctx.fillRect(0, 0, w, h);

    // 网格底纹
    ctx.strokeStyle = "rgba(20,20,20,.06)";
    for (let x = 0; x < w; x += 9) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke(); }
    for (let y = 0; y < h; y += 9) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke(); }

    captchaText = "";
    for (let i = 0; i < 4; i++) captchaText += CHARS[Math.floor(Math.random() * CHARS.length)];

    // 字符（mono 方角）
    const colors = ["#141414", "#39c5bb", "#1f8f84", "#141414"];
    for (let i = 0; i < 4; i++) {
      ctx.save();
      ctx.font = "700 27px 'Courier New', monospace";
      ctx.fillStyle = colors[i % colors.length];
      ctx.translate(15 + i * 27, 31 + (Math.random() * 6 - 3));
      ctx.fillText(captchaText[i], 0, 0);
      ctx.restore();
    }

    // 干扰线
    for (let i = 0; i < 3; i++) {
      ctx.beginPath();
      ctx.strokeStyle = "rgba(20,20,20," + (0.14 + Math.random() * 0.16) + ")";
      ctx.lineWidth = 1;
      ctx.moveTo(Math.random() * w, Math.random() * h);
      ctx.lineTo(Math.random() * w, Math.random() * h);
      ctx.stroke();
    }
  }
  captchaBox.addEventListener("click", drawCaptcha);
  drawCaptcha();

  /* ---------- Tab 切换 + 品牌文案 ---------- */
  const brand = $("#brand");
  const brandEyebrow = $("#brandEyebrow");
  const brandTitle = $("#brandTitle");
  const brandDesc = $("#brandDesc");
  const brandFootText = $("#brandFootText");
  const loginView = $("#loginView");
  const registerView = $("#registerView");
  const indicator = $(".tab-indicator");

  const COPY = {
    login: {
      eyebrow: "AGRICULTURAL FUND PLATFORM",
      title: "让每一寸土地<br />都值得被投资",
      desc: "连接农户、采购方与资本，构建可信、透明、高效的农业融资生态。",
      foot: "安全 · 可信 · 高效",
    },
    register: {
      eyebrow: "CREATE YOUR ACCOUNT",
      title: "从这里，播种<br />你的农业未来",
      desc: "三步完成注册，即刻开启你的农业投资与融资之旅。",
      foot: "简单 · 快捷 · 安心",
    },
  };

  function setView(mode) {
    const isReg = mode === "register";
    loginView.classList.toggle("is-active", !isReg);
    registerView.classList.toggle("is-active", isReg);
    indicator.classList.toggle("right", isReg);
    $$(".tab").forEach((t) => t.classList.toggle("is-active", t.dataset.tab === mode));

    const c = COPY[mode];
    brand.classList.add("switching");
    setTimeout(() => {
      brandEyebrow.textContent = c.eyebrow;
      brandTitle.innerHTML = c.title;
      brandDesc.textContent = c.desc;
      brandFootText.textContent = c.foot;
      brand.classList.remove("switching");
    }, 240);
  }

  $$(".tab").forEach((tab) => tab.addEventListener("click", () => setView(tab.dataset.tab)));

  /* ---------- 密码可见切换 ---------- */
  $$(".toggle-pw").forEach((btn) =>
    btn.addEventListener("click", () => {
      const input = $("#" + btn.dataset.target);
      const show = input.type === "password";
      input.type = show ? "text" : "password";
      btn.classList.toggle("show", show);
    })
  );

  /* ---------- 密码强度 ---------- */
  const regPassword = $("#regPassword");
  const strength = $("#strength");
  regPassword.addEventListener("input", () => {
    const v = regPassword.value;
    let lv = 0;
    if (v.length >= 8) lv++;
    if (/[A-Za-z]/.test(v) && /\d/.test(v)) lv++;
    if (v.length >= 12) lv++;
    if (/[^A-Za-z0-9]/.test(v)) lv++;
    strength.classList.toggle("on", v.length > 0);
    strength.dataset.lv = Math.max(lv, v.length ? 1 : 0);
  });

  /* ---------- 校验规则 ---------- */
  let sentSmsCode = null;
  const RULES = {
    loginAccount: { test: (v) => v.trim().length > 0, msg: "请输入账号或手机号" },
    loginPassword: { test: (v) => v.length > 0, msg: "请输入密码" },
    loginCaptcha: { test: (v) => v.toUpperCase() === captchaText, msg: "验证码错误，请重新输入" },
    regUsername: { test: (v) => /^[A-Za-z0-9]{4,20}$/.test(v), msg: "用户名需为 4-20 位字母或数字" },
    regPhone: { test: (v) => /^1\d{10}$/.test(v), msg: "请输入 11 位有效手机号" },
    regPassword: {
      test: (v) => /^(?=.*[A-Za-z])(?=.*\d).{8,20}$/.test(v),
      msg: "密码需 8-20 位，且包含字母和数字",
    },
    regConfirm: {
      test: (v) => v === regPassword.value && v.length > 0,
      msg: "两次输入的密码不一致",
    },
    regSms: { test: (v) => /^\d{6}$/.test(v) && v === sentSmsCode, msg: "请输入 6 位正确验证码" },
    agreement: { test: () => $("#agreement").checked, msg: "请先勾选用户协议" },
  };

  function fieldError(id, msg) {
    const err = $('[data-err="' + id + '"]');
    err.textContent = msg;
    err.classList.add("show");
    if (id !== "agreement") $("#" + id).closest(".field").classList.add("error");
  }
  function clearFieldError(id) {
    const err = $('[data-err="' + id + '"]');
    err.textContent = "";
    err.classList.remove("show");
    if (id !== "agreement") $("#" + id).closest(".field").classList.remove("error");
  }

  $$(".view input").forEach((input) => {
    input.addEventListener("input", () => clearFieldError(input.id));
    input.addEventListener("change", () => clearFieldError(input.id));
  });
  $("#agreement").addEventListener("change", () => clearFieldError("agreement"));

  function validate(ids) {
    let ok = true;
    ids.forEach((id) => {
      const v = $("#" + id).value;
      if (!RULES[id].test(v)) {
        fieldError(id, RULES[id].msg);
        ok = false;
      }
    });
    return ok;
  }

  /* ---------- 短信验证码 ---------- */
  const smsBtn = $("#smsBtn");
  let smsTimer = null;
  smsBtn.addEventListener("click", () => {
    const phone = $("#regPhone").value;
    if (!/^1\d{10}$/.test(phone)) {
      fieldError("regPhone", "请先输入正确的手机号");
      return;
    }
    clearFieldError("regPhone");
    sentSmsCode = String(Math.floor(100000 + Math.random() * 900000));
    toast("验证码已发送：" + sentSmsCode + "（演示）", "info");

    let s = 60;
    smsBtn.disabled = true;
    smsBtn.textContent = "重新获取(" + s + "s)";
    smsTimer = setInterval(() => {
      s--;
      smsBtn.textContent = "重新获取(" + s + "s)";
      if (s <= 0) {
        clearInterval(smsTimer);
        smsBtn.disabled = false;
        smsBtn.textContent = "获取验证码";
      }
    }, 1000);
  });

  /* ---------- 提交 ---------- */
  function simulate(btn, ids, successMsg) {
    if (!validate(ids)) {
      toast("请检查表单填写", "error");
      return;
    }
    btn.classList.add("loading");
    setTimeout(() => {
      btn.classList.remove("loading");
      toast(successMsg, "success");
    }, 1200);
  }

  $("#loginView").addEventListener("submit", (e) => {
    e.preventDefault();
    simulate($("#loginBtn"), ["loginAccount", "loginPassword", "loginCaptcha"], "登录成功（演示）");
  });

  $("#registerView").addEventListener("submit", (e) => {
    e.preventDefault();
    simulate(
      $("#regBtn"),
      ["regUsername", "regPhone", "regPassword", "regConfirm", "regSms", "agreement"],
      "注册成功（演示）"
    );
  });

  $(".row-between .link").addEventListener("click", () => toast("密码找回功能开发中（演示）", "info"));

  $("#loginCaptcha").addEventListener("blur", () => {
    if ($("#loginCaptcha").value && $("#loginCaptcha").value.toUpperCase() !== captchaText) drawCaptcha();
  });
})();
