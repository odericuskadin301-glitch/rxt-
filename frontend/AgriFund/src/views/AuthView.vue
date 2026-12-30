<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import BrandPanel from '@/components/BrandPanel.vue'
import CaptchaImage from '@/components/CaptchaImage.vue'
import { login, register, sendSmsCode } from '@/api/auth'
import { setAuth } from '@/store/auth'

const props = defineProps({
  initialTab: { type: String, default: 'login' },
  redirect: { type: String, default: '' },
})
const router = useRouter()

const USER_TYPES = [
  { value: 'farmer', label: '农户' },
  { value: 'buyer', label: '采购方' },
  { value: 'consumer', label: '普通买家' },
]

const tab = ref(props.initialTab === 'register' ? 'register' : 'login')

/* ---------- 表单 ---------- */
const loginForm = reactive({ username: '', password: '', captchaCode: '' })
const captchaKey = ref('')

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  smsCode: '',
  userType: 'farmer',
  agreement: false,
})

/* ---------- 错误 ---------- */
const errors = reactive({})

function setError(key, msg) {
  errors[key] = msg
}
function clearError(key) {
  delete errors[key]
}
function validate(keys) {
  let ok = true
  keys.forEach((k) => {
    const rule = RULES[k]
    const v = rule.get()
    if (!rule.test(v)) {
      setError(k, rule.msg)
      ok = false
    }
  })
  return ok
}

const RULES = {
  loginUsername: {
    get: () => loginForm.username,
    test: (v) => v.trim().length > 0,
    msg: '请输入账号或手机号',
  },
  loginPassword: {
    get: () => loginForm.password,
    test: (v) => v.length > 0,
    msg: '请输入密码',
  },
  loginCaptcha: {
    get: () => loginForm.captchaCode,
    test: (v) => v.trim().length === 4,
    msg: '请输入 4 位图形验证码',
  },
  regUsername: {
    get: () => registerForm.username,
    test: (v) => /^[A-Za-z0-9]{4,20}$/.test(v),
    msg: '用户名需为 4-20 位字母或数字',
  },
  regPhone: {
    get: () => registerForm.phone,
    test: (v) => /^1\d{10}$/.test(v),
    msg: '请输入 11 位有效手机号',
  },
  regPassword: {
    get: () => registerForm.password,
    test: (v) => /^(?=.*[A-Za-z])(?=.*\d).{8,20}$/.test(v),
    msg: '密码需 8-20 位，且包含字母和数字',
  },
  regConfirm: {
    get: () => registerForm.confirmPassword,
    test: (v) => v === registerForm.password && v.length > 0,
    msg: '两次输入的密码不一致',
  },
  regSms: {
    get: () => registerForm.smsCode,
    test: (v) => /^\d{6}$/.test(v),
    msg: '请输入 6 位短信验证码',
  },
  regAgreement: {
    get: () => registerForm.agreement,
    test: (v) => v === true,
    msg: '请先勾选用户协议',
  },
}

/* ---------- 密码可见 / 强度 ---------- */
const showPw = reactive({ login: false, reg: false, confirm: false })

const strength = computed(() => {
  const v = registerForm.password
  if (!v) return 0
  let lv = 0
  if (v.length >= 8) lv++
  if (/[A-Za-z]/.test(v) && /\d/.test(v)) lv++
  if (v.length >= 12) lv++
  if (/[^A-Za-z0-9]/.test(v)) lv++
  return Math.max(lv, 1)
})

/* ---------- 短信倒计时 ---------- */
const smsCountdown = ref(0)
let smsTimer = null

async function sendSms() {
  if (!/^1\d{10}$/.test(registerForm.phone)) {
    setError('regPhone', '请先输入正确的手机号')
    return
  }
  clearError('regPhone')
  try {
    await sendSmsCode({ phone: registerForm.phone, scene: 'register' })
    toast('验证码已发送，请查收（测试环境见后端日志）', 'info')
    smsCountdown.value = 60
    smsTimer = setInterval(() => {
      smsCountdown.value--
      if (smsCountdown.value <= 0) clearInterval(smsTimer)
    }, 1000)
  } catch (e) {
    toast(e.message, 'error')
  }
}

/* ---------- 提交 ---------- */
const submitting = ref(false)

async function submitLogin() {
  if (!validate(['loginUsername', 'loginPassword', 'loginCaptcha'])) return
  submitting.value = true
  try {
    const data = await login({
      username: loginForm.username.trim(),
      password: loginForm.password,
      captchaKey: captchaKey.value,
      captchaCode: loginForm.captchaCode.trim(),
      clientType: 'WEB',
    })
    setAuth({
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
      userInfo: data.userInfo,
    })
    toast('登录成功', 'success')
    router.push(props.redirect || '/')
  } catch (e) {
    toast(e.message || '登录失败', 'error')
  } finally {
    submitting.value = false
  }
}

async function submitRegister() {
  if (!validate(['regUsername', 'regPhone', 'regPassword', 'regConfirm', 'regSms', 'regAgreement'])) {
    return
  }
  submitting.value = true
  try {
    const data = await register({
      username: registerForm.username.trim(),
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      phone: registerForm.phone,
      smsCode: registerForm.smsCode,
      userType: registerForm.userType,
      agreement: registerForm.agreement,
    })
    setAuth({
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
      userInfo: data.userInfo,
    })
    toast('注册成功，欢迎加入 AgriFund', 'success')
    router.push(props.redirect || '/')
  } catch (e) {
    toast(e.message || '注册失败', 'error')
  } finally {
    submitting.value = false
  }
}

/* ---------- Toast ---------- */
const toasts = ref([])
function toast(message, type = 'info') {
  const id = Date.now() + Math.random()
  toasts.value.push({ id, message, type })
  setTimeout(() => {
    toasts.value = toasts.value.filter((t) => t.id !== id)
  }, 2600)
}

onMounted(() => {
  document.body.style.overflow = 'hidden'
  return () => {
    document.body.style.overflow = ''
  }
})
</script>

<template>
  <div class="auth-scene ba-shell">
    <div class="shell">
      <BrandPanel :mode="tab" />

      <section class="stage">
        <nav class="tabs" role="tablist" aria-label="登录或注册">
          <button
            class="ba-button ba-tab tab"
            role="tab"
            :aria-selected="tab === 'login'"
            @click="tab = 'login'"
          >登录</button>
          <button
            class="ba-button ba-tab tab"
            role="tab"
            :aria-selected="tab === 'register'"
            @click="tab = 'register'"
          >注册</button>
        </nav>

        <div class="stage-body">
          <!-- 登录 -->
          <form v-if="tab === 'login'" class="view" novalidate @submit.prevent="submitLogin">
            <p class="ba-eyebrow form-heading">WELCOME BACK · 欢迎回来</p>

            <label class="field" :class="{ error: errors.loginUsername }">
              <input v-model="loginForm.username" type="text" placeholder=" " autocomplete="username" @input="clearError('loginUsername')" />
              <span class="field-label">账号 / 手机号</span>
              <small class="err" v-if="errors.loginUsername">{{ errors.loginUsername }}</small>
            </label>

            <label class="field" :class="{ error: errors.loginPassword }">
              <input v-model="loginForm.password" :type="showPw.login ? 'text' : 'password'" placeholder=" " autocomplete="current-password" @input="clearError('loginPassword')" />
              <span class="field-label">密码</span>
              <button type="button" class="toggle-pw" @click="showPw.login = !showPw.login" aria-label="显示密码">👁</button>
              <small class="err" v-if="errors.loginPassword">{{ errors.loginPassword }}</small>
            </label>

            <div class="captcha-row">
              <label class="field" :class="{ error: errors.loginCaptcha }">
                <input v-model="loginForm.captchaCode" type="text" placeholder=" " maxlength="4" autocomplete="off" @input="clearError('loginCaptcha')" />
                <span class="field-label">图形验证码</span>
                <small class="err" v-if="errors.loginCaptcha">{{ errors.loginCaptcha }}</small>
              </label>
              <CaptchaImage v-model:captcha-key="captchaKey" />
            </div>

            <button class="ba-button ba-button--card ba-button--lg ba-button--block btn" type="submit" :class="{ loading: submitting }" :aria-busy="submitting">
              <span v-if="!submitting" class="btn-text">登录</span>
            </button>
          </form>

          <!-- 注册 -->
          <form v-else class="view" novalidate @submit.prevent="submitRegister">
            <p class="ba-eyebrow form-heading">CREATE ACCOUNT · 创建账号</p>

            <label class="field" :class="{ error: errors.regUsername }">
              <input v-model="registerForm.username" type="text" placeholder=" " autocomplete="username" @input="clearError('regUsername')" />
              <span class="field-label">用户名（4-20 位字母数字）</span>
              <small class="err" v-if="errors.regUsername">{{ errors.regUsername }}</small>
            </label>

            <label class="field" :class="{ error: errors.regPhone }">
              <input v-model="registerForm.phone" type="text" placeholder=" " inputmode="numeric" maxlength="11" @input="clearError('regPhone')" />
              <span class="field-label">手机号</span>
              <small class="err" v-if="errors.regPhone">{{ errors.regPhone }}</small>
            </label>

            <label class="field" :class="{ error: errors.regPassword }">
              <input v-model="registerForm.password" :type="showPw.reg ? 'text' : 'password'" placeholder=" " autocomplete="new-password" @input="clearError('regPassword')" />
              <span class="field-label">密码（8-20 位，含字母和数字）</span>
              <button type="button" class="toggle-pw" @click="showPw.reg = !showPw.reg" aria-label="显示密码">👁</button>
              <span class="strength" :class="{ on: registerForm.password }" :data-lv="strength"><i></i><i></i><i></i><i></i></span>
              <small class="err" v-if="errors.regPassword">{{ errors.regPassword }}</small>
            </label>

            <label class="field" :class="{ error: errors.regConfirm }">
              <input v-model="registerForm.confirmPassword" :type="showPw.confirm ? 'text' : 'password'" placeholder=" " autocomplete="new-password" @input="clearError('regConfirm')" />
              <span class="field-label">确认密码</span>
              <button type="button" class="toggle-pw" @click="showPw.confirm = !showPw.confirm" aria-label="显示密码">👁</button>
              <small class="err" v-if="errors.regConfirm">{{ errors.regConfirm }}</small>
            </label>

            <div class="captcha-row">
              <label class="field" :class="{ error: errors.regSms }">
                <input v-model="registerForm.smsCode" type="text" placeholder=" " maxlength="6" inputmode="numeric" @input="clearError('regSms')" />
                <span class="field-label">短信验证码</span>
                <small class="err" v-if="errors.regSms">{{ errors.regSms }}</small>
              </label>
              <button type="button" class="ba-button ba-button--secondary ba-button--sm sms" :disabled="smsCountdown > 0" @click="sendSms">
                {{ smsCountdown > 0 ? `重新获取(${smsCountdown}s)` : '获取验证码' }}
              </button>
            </div>

            <fieldset class="seg">
              <legend class="ba-eyebrow seg-legend">选择你的身份 / ROLE</legend>
              <div class="seg-options">
                <label v-for="opt in USER_TYPES" :key="opt.value" class="ba-choice seg-item">
                  <input v-model="registerForm.userType" type="radio" name="userType" :value="opt.value" />
                  <span class="seg-label">{{ opt.label }}</span>
                </label>
              </div>
            </fieldset>

            <label class="ba-check agreement">
              <input v-model="registerForm.agreement" type="checkbox" @change="clearError('regAgreement')" />
              <span class="ba-check__box"></span>
              <span>我已阅读并同意 <a class="link">《用户协议》</a> 和 <a class="link">《隐私政策》</a></span>
            </label>
            <small class="err err-agreement" v-if="errors.regAgreement">{{ errors.regAgreement }}</small>

            <button class="ba-button ba-button--card ba-button--lg ba-button--block btn" type="submit" :class="{ loading: submitting }" :aria-busy="submitting">
              <span v-if="!submitting" class="btn-text">注册</span>
            </button>
          </form>
        </div>
      </section>
    </div>

    <!-- Toast -->
    <div class="toast-wrap">
      <div v-for="t in toasts" :key="t.id" class="ba-toast toast" :class="t.type">
        <span>{{ t.message }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-scene {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 30px;
  background-color: #b7e0f6;
}
.shell {
  width: min(1120px, 100%);
  height: min(800px, 92vh);
  display: grid;
  grid-template-columns: 0.86fr 1.14fr;
  background: #fff;
  border: 1px solid #fff;
  border-radius: 12px;
  box-shadow: 0 18px 50px rgba(23, 43, 64, 0.28);
  overflow: hidden;
}
.stage {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
}
.tabs {
  display: flex;
  gap: 12px;
  padding: 22px 34px 0;
  border-bottom: 1px solid #e3eef6;
}
.tab {
  flex: 1;
  min-height: 46px;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 0.02em;
}
.stage-body {
  flex: 1;
  overflow: hidden;
  display: flex;
}
.view {
  flex: 1;
  overflow-y: auto;
  padding: 28px 48px 40px;
  scrollbar-width: thin;
  scrollbar-color: #b9dff2 transparent;
}
.form-heading {
  margin-bottom: 24px;
  color: var(--green);
}

.field {
  position: relative;
  display: block;
  margin-bottom: 24px;
}
.field input {
  width: 100%;
  height: 50px;
  padding: 18px 12px 6px;
  font-size: 15px;
  color: var(--ink);
  background: #f3f8fc;
  border: 1px solid #a6bfd1;
  border-radius: 4px;
  outline: none;
  caret-color: var(--accent);
  transition: border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}
.field input:focus {
  border-color: var(--ink);
  background: #fff;
  box-shadow: inset 4px 0 0 var(--accent);
}
.field input::placeholder {
  color: transparent;
}
.field-label {
  position: absolute;
  left: 13px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  color: var(--muted);
  pointer-events: none;
  transition: transform 0.22s ease, font-size 0.22s ease, color 0.22s ease, top 0.22s ease;
}
.field input:focus ~ .field-label,
.field input:not(:placeholder-shown) ~ .field-label {
  top: 9px;
  transform: none;
  font-size: 10.5px;
  letter-spacing: 0.06em;
  color: var(--icon, #466397);
}
.field:has(.toggle-pw) input {
  padding-right: 42px;
}
.toggle-pw {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 30px;
  height: 30px;
  background: transparent;
  border: 0;
  border-radius: 4px;
  color: var(--muted);
  font-size: 15px;
}
.toggle-pw:hover {
  background: var(--accent-soft);
}
.err {
  display: block;
  margin-top: 6px;
  font-size: 11.5px;
  color: var(--danger);
}
.field.error input {
  border-color: var(--danger);
  box-shadow: inset 4px 0 0 var(--danger);
}

.strength {
  position: absolute;
  left: 0;
  right: 0;
  bottom: -8px;
  height: 3px;
  display: flex;
  gap: 3px;
  opacity: 0;
  transition: opacity 0.25s ease;
}
.strength.on {
  opacity: 1;
}
.strength i {
  flex: 1;
  background: #dce9f2;
  border-radius: 2px;
}
.strength[data-lv="1"] i:nth-child(1) { background: #a33b3b; }
.strength[data-lv="2"] i:nth-child(-n+2) { background: var(--yellow); }
.strength[data-lv="3"] i:nth-child(-n+3) { background: #72daff; }
.strength[data-lv="4"] i { background: var(--ink); }

.captcha-row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 14px;
  align-items: start;
}
.sms {
  height: 50px;
  min-height: 50px;
  white-space: nowrap;
  font-size: 12.5px;
  font-weight: 700;
}

.seg {
  border: 0;
  margin: 4px 0 22px;
}
.seg-legend {
  margin-bottom: 10px;
  color: var(--green);
}
.seg-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.seg-item {
  min-height: 54px;
  font-size: 13.5px;
}

.agreement {
  flex-wrap: wrap;
  margin-bottom: 4px;
}
.agreement .link {
  color: var(--ink);
  font-weight: 700;
  border-bottom: 1px solid var(--accent);
}
.err-agreement {
  display: block;
  margin: 4px 0 18px;
}

.btn {
  margin-top: 6px;
  font-size: 16px;
  letter-spacing: 0.12em;
}
.btn.loading {
  pointer-events: none;
  position: relative;
  color: transparent;
}
.btn.loading::before {
  background: var(--accent);
}
.btn.loading .btn-text {
  visibility: hidden;
}
.btn.loading::after {
  content: "";
  position: absolute;
  left: 50%;
  top: 50%;
  width: 22px;
  height: 22px;
  margin: -11px;
  z-index: 1;
  border: 2.5px solid rgba(45, 76, 114, 0.25);
  border-top-color: var(--ink);
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
  transform: none;
  inset: auto;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.toast-wrap {
  position: fixed;
  right: 30px;
  bottom: 30px;
  z-index: 40;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.toast {
  animation: toastIn 0.3s cubic-bezier(0.2, 0.9, 0.3, 1.2);
}
@keyframes toastIn {
  from {
    opacity: 0;
    transform: translateX(40px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

@media (max-width: 860px) {
  .auth-scene {
    padding: 14px;
  }
  .shell {
    grid-template-columns: 1fr;
    height: auto;
  }
  .view {
    padding: 24px 22px 34px;
  }
  .tabs {
    padding: 16px 22px 0;
  }
}
</style>
