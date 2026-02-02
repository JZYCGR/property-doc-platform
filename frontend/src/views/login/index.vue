<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>物业集团标准文档智能制作平台</h2>
        <p>Property Document Intelligent Platform</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        size="large"
      >
        <el-form-item prop="tenantId">
          <el-input
            v-model="loginForm.tenantId"
            placeholder="租户ID"
            prefix-icon="OfficeBuilding"
          />
        </el-form-item>

        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登  录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p>默认账号: admin / admin123</p>
        <p>租户ID: GROUP_HQ (集团总部)</p>
      </div>
    </div>

    <div class="login-bg">
      <div class="feature-card">
        <el-icon :size="40"><Document /></el-icon>
        <h3>智能生成</h3>
        <p>问卷式引导，一键生成专业文档</p>
      </div>
      <div class="feature-card">
        <el-icon :size="40"><Connection /></el-icon>
        <h3>流程协同</h3>
        <p>审批流程自动化，多人协同编辑</p>
      </div>
      <div class="feature-card">
        <el-icon :size="40"><Lock /></el-icon>
        <h3>安全合规</h3>
        <p>多租户隔离，数据安全可控</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  tenantId: 'GROUP_HQ',
  username: 'admin',
  password: '',
  rememberMe: false
})

const loginRules: FormRules = {
  tenantId: [{ required: true, message: '请输入租户ID', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true

    try {
      // 模拟登录
      await new Promise(resolve => setTimeout(resolve, 1000))

      // 保存token
      localStorage.setItem('token', 'mock-token-12345')
      localStorage.setItem('userInfo', JSON.stringify({
        id: 1,
        username: loginForm.username,
        tenantId: loginForm.tenantId,
        tenantName: '世纪金源物业服务集团'
      }))

      ElMessage.success('登录成功')
      router.push('/')
    } catch (error) {
      ElMessage.error('登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  display: flex;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 450px;
  margin: auto;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 2;

  .login-header {
    text-align: center;
    margin-bottom: 40px;

    h2 {
      font-size: 24px;
      color: #333;
      margin-bottom: 10px;
    }

    p {
      font-size: 14px;
      color: #999;
    }
  }

  .login-form {
    .login-btn {
      width: 100%;
      height: 44px;
      font-size: 16px;
      font-weight: 600;
    }
  }

  .login-footer {
    margin-top: 20px;
    text-align: center;
    font-size: 13px;
    color: #999;

    p {
      margin: 5px 0;
    }
  }
}

.login-bg {
  position: fixed;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 30px;
  z-index: 1;

  .feature-card {
    width: 200px;
    padding: 30px 20px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 12px;
    text-align: center;
    transition: transform 0.3s;

    &:hover {
      transform: translateY(-5px);
    }

    .el-icon {
      color: #667eea;
      margin-bottom: 15px;
    }

    h3 {
      font-size: 18px;
      color: #333;
      margin: 10px 0;
    }

    p {
      font-size: 14px;
      color: #666;
    }
  }
}
</style>
