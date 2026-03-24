import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { login, register } from '../../api'
import tracker from '../../tracker'

export default {
  name: 'UserLogin',
  emits: ['login-success', 'guest-enter'],
  setup(props, { emit }) {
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
        return
      }
      callback()
    }

    const registerRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
      ],
      nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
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

    const handleGuestEnter = () => {
      localStorage.removeItem('token')
      emit('guest-enter')
      ElMessage.success('已进入演示模式')
    }

    const handleLogin = () => {
      loginFormRef.value.validate(async valid => {
        if (!valid) return
        loading.value = true
        try {
          const res = await login(loginForm)
          if (res.code !== 200) {
            tracker.track('login_fail', { username: loginForm.username, reason: res.message })
            ElMessage.error(res.message || '登录失败')
            return
          }
          localStorage.setItem('token', res.data)
          tracker.track('login_success', { username: loginForm.username })
          emit('login-success', { username: loginForm.username, token: res.data, guest: false })
          ElMessage.success('登录成功')
        } catch (error) {
          tracker.track('login_error', { username: loginForm.username, error: error.message })
          ElMessage.error(error.message || '登录失败，请检查服务状态')
        } finally {
          loading.value = false
        }
      })
    }

    const handleRegister = () => {
      registerFormRef.value.validate(async valid => {
        if (!valid) return
        loading.value = true
        try {
          const res = await register({
            username: registerForm.username,
            password: registerForm.password,
            nickname: registerForm.nickname
          })
          if (res.code !== 200) {
            tracker.track('register_fail', { username: registerForm.username, reason: res.message })
            ElMessage.error(res.message || '注册失败')
            return
          }
          tracker.track('register_success', { username: registerForm.username, nickname: registerForm.nickname })
          ElMessage.success('注册成功，请登录')
          isLogin.value = true
        } catch (error) {
          tracker.track('register_error', { username: registerForm.username, error: error.message })
          ElMessage.error(error.message || '注册失败，请检查服务状态')
        } finally {
          loading.value = false
        }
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
      handleRegister,
      handleGuestEnter
    }
  }
}
