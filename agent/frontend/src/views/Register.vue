<template>
  <div class="register-container">
    <div class="register-box">
      <h2 class="title">医疗问答AI助手</h2>
      <h3 class="subtitle">用户注册</h3>
      
      <form @submit.prevent="handleRegister" class="register-form">
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            id="username"
            v-model="form.username"
            type="text"
            placeholder="请输入用户名（3-50个字符）"
            required
            minlength="3"
            maxlength="50"
            class="input"
          />
        </div>
        
        <div class="form-group">
          <label for="password">密码</label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            placeholder="请输入密码（至少6个字符）"
            required
            minlength="6"
            class="input"
          />
        </div>
        
        <div class="form-group">
          <label for="email">邮箱</label>
          <input
            id="email"
            v-model="form.email"
            type="email"
            placeholder="请输入邮箱地址"
            required
            class="input"
          />
        </div>
        
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>
        
        <button type="submit" :disabled="loading" class="btn btn-primary">
          {{ loading ? '注册中...' : '注册' }}
        </button>
        
        <div class="footer">
          <span>已有账号？</span>
          <router-link to="/login" class="link">立即登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register as registerApi } from '../api/user'

const router = useRouter()

const form = ref({
  username: '',
  password: '',
  email: ''
})

const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const handleRegister = async () => {
  errorMessage.value = ''
  successMessage.value = ''
  loading.value = true
  
  try {
    const response = await registerApi(form.value)
    if (response.code === 200) {
      successMessage.value = '注册成功！正在跳转到登录页...'
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      errorMessage.value = response.message || '注册失败'
    }
  } catch (error) {
    errorMessage.value = error.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f0f7ff 0%, #e0effe 50%, #f0fdf4 100%);
  padding: var(--space-6);
  position: relative;
  overflow: hidden;
}

.register-container::before {
  content: '';
  position: absolute;
  top: -20%;
  left: -10%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(14, 165, 233, 0.15) 0%, transparent 70%);
  filter: blur(60px);
  pointer-events: none;
  animation: float 22s ease-in-out infinite;
}

.register-container::after {
  content: '';
  position: absolute;
  bottom: -20%;
  right: -10%;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(6, 182, 212, 0.12) 0%, transparent 70%);
  filter: blur(60px);
  pointer-events: none;
  animation: float 28s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

.register-box {
  background: rgba(255, 255, 255, 0.98);
  border-radius: var(--radius-2xl);
  padding: var(--space-12);
  width: 100%;
  max-width: 420px;
  box-shadow: var(--shadow-2xl);
  border: 1px solid rgba(255, 255, 255, 0.8);
  position: relative;
  z-index: 1;
  backdrop-filter: blur(var(--blur-lg)) saturate(180%);
}

.title {
  text-align: center;
  color: var(--text-primary);
  margin-bottom: var(--space-2);
  font-size: var(--text-3xl);
  font-weight: var(--font-weight-bold);
  letter-spacing: -0.02em;
}

.subtitle {
  text-align: center;
  color: var(--text-secondary);
  margin-bottom: var(--space-10);
  font-size: var(--text-lg);
  font-weight: var(--font-weight-medium);
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.form-group label {
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  font-size: var(--text-sm);
  letter-spacing: 0.01em;
}

.input {
  padding: var(--space-4);
  border: 1.5px solid var(--gray-200);
  border-radius: var(--radius-lg);
  font-size: var(--text-base);
  font-family: var(--font-system);
  color: var(--gray-900);
  background: var(--color-white);
  transition: all var(--transition-base);
}

.input::placeholder {
  color: var(--gray-400);
}

.input:hover {
  border-color: var(--gray-300);
}

.input:focus {
  outline: none;
  border-color: var(--accent-500);
  box-shadow: 0 0 0 3px var(--accent-50);
}

.error-message {
  color: var(--color-error);
  font-size: var(--text-sm);
  text-align: center;
  padding: var(--space-3);
  background: rgba(239, 68, 68, 0.08);
  border-radius: var(--radius-md);
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.success-message {
  color: var(--color-success);
  font-size: var(--text-sm);
  text-align: center;
  padding: var(--space-3);
  background: rgba(16, 185, 129, 0.08);
  border-radius: var(--radius-md);
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.btn {
  padding: var(--space-4);
  border: none;
  border-radius: var(--radius-lg);
  font-size: var(--text-base);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  transition: all var(--transition-base);
  font-family: var(--font-system);
}

.btn-primary {
  background: linear-gradient(135deg, var(--secondary-500) 0%, var(--secondary-600) 100%);
  color: var(--color-white);
  box-shadow: 0 4px 14px 0 rgba(6, 182, 212, 0.25);
  position: relative;
  overflow: hidden;
}

.btn-primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.btn-primary:hover:not(:disabled)::before {
  left: 100%;
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--secondary-400) 0%, var(--secondary-500) 100%);
  box-shadow: 0 6px 20px 0 rgba(6, 182, 212, 0.35);
  transform: translateY(-2px);
}

.btn-primary:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px 0 rgba(6, 182, 212, 0.25);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.footer {
  text-align: center;
  color: var(--text-muted);
  font-size: var(--text-sm);
  margin-top: var(--space-4);
  font-weight: var(--font-weight-medium);
}

.link {
  color: var(--accent-600);
  text-decoration: none;
  margin-left: var(--space-1);
  font-weight: var(--font-weight-medium);
  transition: color var(--transition-fast);
}

.link:hover {
  color: var(--accent-700);
}

@media (max-width: 480px) {
  .register-box {
    padding: var(--space-8);
  }
  
  .title {
    font-size: var(--text-2xl);
  }
  
  .subtitle {
    font-size: var(--text-base);
  }
}
</style>
