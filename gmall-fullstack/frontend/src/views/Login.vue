<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <span>{{ isLogin ? '用户登录' : '用户注册' }}</span>
        </div>
      </template>

      <el-form
        v-if="isLogin"
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            style="width: 100%"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="switch-tip">
            还没有账号？
            <el-link type="primary" @click="switchMode">立即注册</el-link>
          </div>
        </el-form-item>
      </el-form>

      <el-form
        v-else
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            clearable
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="请输入昵称"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            style="width: 100%"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="switch-tip">
            已有账号？
            <el-link type="primary" @click="switchMode">返回登录</el-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

export default {
  name: 'UserLogin',
  setup() {
    const isLogin = ref(true)
    const loading = ref(false)
    const loginFormRef = ref(null)
    const registerFormRef = ref(null)

    const loginForm = reactive({ username: '', password: '' })
    const registerForm = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })

    const loginRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 4, max: 20, message: '长度在 4 到 20 个字符', trigger: 'blur' }
      ]
    }

    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== registerForm.password) {
        callback(new Error('两次密码不一致'))
      } else {
        callback()
      }
    }

    const registerRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
      ],
      nickname: [
        { required: true, message: '请输入昵称', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 4, max: 20, message: '长度在 4 到 20 个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }

    const switchMode = () => {
      isLogin.value = !isLogin.value
    }

    const handleLogin = () => {
      loginFormRef.value.validate(valid => {
        if (!valid) return
        loading.value = true
        axios.post('http://localhost:8081/api/user/login', {
          username: loginForm.username,
          password: loginForm.password
        }).then(res => {
          if (res.data.code === 200) {
            localStorage.setItem('token', res.data.data)
            ElMessage.success('登录成功')
          } else {
            ElMessage.error(res.data.message)
          }
        }).catch(() => {
          ElMessage.error('登录失败，请检查网络')
        }).finally(() => {
          loading.value = false
        })
      })
    }

    const handleRegister = () => {
      registerFormRef.value.validate(valid => {
        if (!valid) return
        loading.value = true
        axios.post('http://localhost:8081/api/user/register', {
          username: registerForm.username,
          password: registerForm.password,
          nickname: registerForm.nickname
        }).then(res => {
          if (res.data.code === 200) {
            ElMessage.success('注册成功，请登录')
            switchMode()
          } else {
            ElMessage.error(res.data.message)
          }
        }).catch(() => {
          ElMessage.error('注册失败，请检查网络')
        }).finally(() => {
          loading.value = false
        })
      })
    }

    return {
      isLogin,
      loading,
      loginFormRef,
      registerFormRef,
      loginForm,
      registerForm,
      loginRules,
      registerRules,
      switchMode,
      handleLogin,
      handleRegister
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f0f2f5;
}

.login-card {
  width: 420px;
}

.card-header {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
}

.switch-tip {
  width: 100%;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>
