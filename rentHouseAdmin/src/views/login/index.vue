<template>
  <div class="login-container">
    <div class="login-content">
      <!-- Right Side: Login Form -->
      <div class="login-form-wrapper">
        <div class="login-header">
          <div class="logo-text">寓见</div>
          <div class="welcome-text">欢迎回来</div>
          <div class="sub-text">请登录您的账户以继续管理</div>
        </div>

        <el-form
          ref="ruleFormRef"
          :model="ruleForm"
          status-icon
          :rules="rules"
          class="login-form"
          size="large"
        >
          <el-form-item prop="username">
            <el-input
              v-model.trim="ruleForm.username"
              :prefix-icon="User"
              placeholder="请输入用户名"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model.trim="ruleForm.password"
              type="password"
              show-password
              :prefix-icon="Lock"
              placeholder="请输入密码"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="captchaCode">
            <div class="captcha-wrapper">
              <el-input
                v-model.trim="ruleForm.captchaCode"
                placeholder="验证码"
                class="custom-input captcha-input"
              />
              <div class="captcha-image" @click="getCaptcha">
                <el-image
                  v-if="captcha.image"
                  :src="captcha.image"
                  fit="contain"
                  style="width: 100%; height: 100%"
                />
                <div v-else class="captcha-placeholder">获取中...</div>
              </div>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button
              class="login-btn"
              type="primary"
              :loading="loading"
              @click="submitForm(ruleFormRef)"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- Left Side: Visual -->
      <div class="login-visual">
        <div class="visual-content">
          <h1 class="visual-title">智慧公寓<br/>一站式管理</h1>
          <p class="visual-desc">高效 • 便捷 • 智能</p>
        </div>
        <div class="visual-bg"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import type { FormInstance } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { ElNotification } from 'element-plus'
import { HOME_URL } from '@/config/config'
import { timeFix } from '@/utils/index'
import { getCode, getUserInfo, login } from '@/api/user'

const router = useRouter()
const route = useRoute()
const ruleFormRef = ref<FormInstance>()
const userStore = useUserStore()
const ruleForm = reactive({
  username: '',
  password: '',
  captchaKey: '',
  captchaCode: '',
})
const loading = ref(false)

const validateUsername = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('用户名不能为空'))
  } else if (value.length < 4) {
    callback(new Error('用户名长度不能小于4位'))
  } else {
    callback()
  }
}

const validatePassword = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('密码不能为空'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能小于6位'))
  } else {
    callback()
  }
}

const validateCaptchaCode = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('验证码不能为空'))
  } else {
    callback()
  }
}

const rules = reactive({
  username: [{ required: true, validator: validateUsername }],
  password: [{ required: true, validator: validatePassword }],
  captchaCode: [{ required: true, validator: validateCaptchaCode }],
})

// 验证码数据
const captcha = ref({
  image: '',
  key: '',
})

// 获取验证码
const getCaptcha = async () => {
  try {
    const { data } = await getCode()
    captcha.value = data
    ruleForm.captchaKey = data.key
  } catch (error) {
    console.log(error)
  }
}

const submitForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (!valid) return
    try {
      loading.value = true
      const { data } = await login(ruleForm)
      userStore.setToken(data)
      router.replace((route.query.redirect as string) || HOME_URL)

      const userInfo = await getUserInfo()
      userStore.setUserInfo(userInfo.data)

      ElNotification({
        title: `Hi, ${timeFix()}!`,
        message: `欢迎回来`,
        type: 'success',
      })
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  getCaptcha()
})
</script>

<style scoped lang="scss">
@import './index';
</style>
