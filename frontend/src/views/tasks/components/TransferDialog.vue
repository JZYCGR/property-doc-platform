<template>
  <el-dialog
    v-model="dialogVisible"
    title="转交任务"
    width="500px"
    :before-close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="任务标题">
        <el-input :value="task?.title" disabled />
      </el-form-item>

      <el-form-item label="转交给" prop="transferTo">
        <el-select v-model="formData.transferTo" placeholder="请选择转交对象" style="width: 100%">
          <el-option label="张三" value="USER001" />
          <el-option label="李四" value="USER003" />
          <el-option label="赵六" value="USER004" />
          <el-option label="刘总" value="USER005" />
        </el-select>
      </el-form-item>

      <el-form-item label="转交原因" prop="reason">
        <el-input
          v-model="formData.reason"
          type="textarea"
          :rows="4"
          placeholder="请说明转交原因..."
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        确定转交
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as taskApi from '@/api/task'
import type { TaskVO } from '@/api/task'
import type { FormInstance, FormRules } from 'element-plus'

const props = defineProps<{
  modelValue: boolean
  task: TaskVO | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  success: []
}>()

const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = reactive({
  transferTo: '',
  reason: ''
})

const rules: FormRules = {
  transferTo: [{ required: true, message: '请选择转交对象', trigger: 'change' }],
  reason: [{ required: true, message: '请输入转交原因', trigger: 'blur' }]
}

watch(() => props.modelValue, (val) => {
  dialogVisible.value = val
})

watch(dialogVisible, (val) => {
  emit('update:modelValue', val)
})

const handleClose = () => {
  dialogVisible.value = false
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value || !props.task) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        submitting.value = true
        await taskApi.transferTask(
          props.task!.taskId,
          formData.transferTo,
          formData.reason
        )
        ElMessage.success('转交成功')
        emit('success')
        handleClose()
      } catch (error) {
        ElMessage.error('转交失败')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>
