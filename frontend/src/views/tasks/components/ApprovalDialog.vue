<template>
  <el-dialog
    v-model="dialogVisible"
    title="审批任务"
    width="600px"
    :before-close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="任务标题">
        <el-input :value="task?.title" disabled />
      </el-form-item>

      <el-form-item label="审批结果" prop="approvalResult">
        <el-radio-group v-model="formData.approvalResult">
          <el-radio label="approve">同意</el-radio>
          <el-radio label="reject">驳回</el-radio>
          <el-radio label="transfer">转交</el-radio>
          <el-radio label="defer">暂缓</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item
        v-if="formData.approvalResult === 'transfer'"
        label="转交对象"
        prop="transferTo"
      >
        <el-select v-model="formData.transferTo" placeholder="请选择转交对象" style="width: 100%">
          <el-option label="张三" value="USER001" />
          <el-option label="李四" value="USER003" />
          <el-option label="赵六" value="USER004" />
        </el-select>
      </el-form-item>

      <el-form-item label="审批意见" prop="opinion">
        <el-input
          v-model="formData.opinion"
          type="textarea"
          :rows="5"
          placeholder="请输入审批意见..."
          maxlength="500"
          show-word-limit
        />
        <div class="opinion-templates">
          <span class="template-label">常用意见:</span>
          <el-button
            v-for="template in opinionTemplates"
            :key="template"
            size="small"
            text
            @click="formData.opinion = template"
          >
            {{ template }}
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="附件上传">
        <el-upload
          :file-list="fileList"
          :on-change="handleFileChange"
          :auto-upload="false"
        >
          <el-button :icon="Upload">选择文件</el-button>
        </el-upload>
      </el-form-item>

      <el-form-item label="通知设置">
        <el-checkbox v-model="formData.notifyRelated">通知相关人员</el-checkbox>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        提交
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import * as taskApi from '@/api/task'
import type { TaskVO, ApprovalActionDTO } from '@/api/task'
import type { FormInstance, FormRules, UploadUserFile } from 'element-plus'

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
const fileList = ref<UploadUserFile[]>([])

const formData = reactive<ApprovalActionDTO>({
  approvalResult: 'approve',
  opinion: '',
  notifyRelated: true
})

const opinionTemplates = [
  '同意，请继续推进',
  '材料齐全，同意办理',
  '驳回，请补充材料后重新提交',
  '建议修改后重新提交'
]

const rules: FormRules = {
  approvalResult: [{ required: true, message: '请选择审批结果', trigger: 'change' }],
  opinion: [{ required: true, message: '请输入审批意见', trigger: 'blur' }],
  transferTo: [
    { required: true, message: '请选择转交对象', trigger: 'change' }
  ]
}

watch(() => props.modelValue, (val) => {
  dialogVisible.value = val
})

watch(dialogVisible, (val) => {
  emit('update:modelValue', val)
})

const handleFileChange = (file: UploadUserFile) => {
  fileList.value.push(file)
}

const handleClose = () => {
  dialogVisible.value = false
  formRef.value?.resetFields()
  fileList.value = []
}

const handleSubmit = async () => {
  if (!formRef.value || !props.task) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        submitting.value = true
        await taskApi.executeApproval(props.task!.taskId, formData)
        ElMessage.success('审批提交成功')
        emit('success')
        handleClose()
      } catch (error) {
        ElMessage.error('审批提交失败')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped lang="scss">
.opinion-templates {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;

  .template-label {
    font-size: 12px;
    color: #909399;
  }
}
</style>
