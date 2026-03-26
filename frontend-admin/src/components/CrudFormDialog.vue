<template>
  <el-dialog
    :model-value="modelValue"
    :title="title"
    :width="width"
    destroy-on-close
    @update:model-value="onDialogVisibleChange"
  >
    <el-form :model="formModel" :label-width="labelWidth">
      <el-row :gutter="12">
        <el-col
          v-for="field in fields"
          :key="field.prop"
          :md="field.col?.md ?? 24"
          :sm="field.col?.sm ?? 24"
        >
          <el-form-item :label="field.label">
            <el-select
              v-if="field.type === 'select'"
              v-model="formModel[field.prop]"
              :placeholder="field.placeholder || '请选择'"
              :style="field.style"
            >
              <el-option
                v-for="option in field.options || []"
                :key="`${field.prop}-${option.value}`"
                :label="option.label"
                :value="option.value"
              />
            </el-select>

            <el-input
              v-else-if="field.type === 'textarea'"
              v-model="formModel[field.prop]"
              type="textarea"
              :rows="field.rows || 6"
              :placeholder="field.placeholder || ''"
            />

            <div v-else-if="field.type === 'image'" class="image-field-wrap">
              <el-input
                v-model="formModel[field.prop]"
                :placeholder="field.placeholder || '请输入图片URL，或点击右侧上传'"
                clearable
              />
              <el-upload
                :show-file-list="false"
                :accept="field.accept || 'image/*'"
                :disabled="loading || uploadLoading[field.prop]"
                :http-request="(options) => handleImageUpload(field, options)"
              >
                <el-button type="primary" :loading="uploadLoading[field.prop]">
                  本地上传
                </el-button>
              </el-upload>
            </div>

            <el-input
              v-else
              v-model="formModel[field.prop]"
              :type="field.inputType || 'text'"
              :placeholder="field.placeholder || ''"
              :clearable="field.clearable !== false"
              :show-password="field.showPassword === true"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <el-button @click="onCancel">{{ cancelText }}</el-button>
      <el-button type="primary" :loading="loading" @click="onSubmit">{{ confirmText }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadAdminImageApi } from '../api/modules/upload'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: ''
  },
  width: {
    type: String,
    default: '640px'
  },
  labelWidth: {
    type: String,
    default: '80px'
  },
  loading: {
    type: Boolean,
    default: false
  },
  confirmText: {
    type: String,
    default: '保存'
  },
  cancelText: {
    type: String,
    default: '取消'
  },
  formModel: {
    type: Object,
    required: true
  },
  fields: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'submit'])
const uploadLoading = reactive({})

/**
 * 同步弹窗显隐状态到父组件。
 */
const onDialogVisibleChange = (visible) => {
  emit('update:modelValue', visible)
}

/**
 * 取消按钮事件，关闭弹窗。
 */
const onCancel = () => {
  emit('update:modelValue', false)
}

/**
 * 提交按钮事件，通知父组件执行业务保存。
 */
const onSubmit = () => {
  emit('submit')
}

/**
 * 上传图片并将返回URL回填到对应表单字段。
 */
const handleImageUpload = async (field, options) => {
  const file = options.file
  if (!file) {
    ElMessage.warning('请选择图片后再上传')
    return
  }

  uploadLoading[field.prop] = true
  try {
    const imageUrl = await uploadAdminImageApi(file)
    props.formModel[field.prop] = imageUrl
    ElMessage.success('图片上传成功')
    if (typeof options.onSuccess === 'function') {
      options.onSuccess({ url: imageUrl }, file)
    }
  } catch (error) {
    ElMessage.error(error.message || '图片上传失败')
    if (typeof options.onError === 'function') {
      options.onError(error)
    }
  } finally {
    uploadLoading[field.prop] = false
  }
}
</script>

<style scoped>
.image-field-wrap {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-field-wrap :deep(.el-input) {
  flex: 1;
}
</style>
