<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  form: {
    type: Object,
    required: true
  },
  ageMin: {
    type: Number,
    required: true
  },
  ageMax: {
    type: Number,
    required: true
  },
  bioRows: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'save'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>

<template>
  <el-dialog v-model="visible" title="编辑资料" width="520px">
    <el-form label-position="top">
      <el-form-item label="昵称/姓名">
        <el-input v-model="props.form.nickname" maxlength="32" show-word-limit />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="props.form.gender">
          <el-radio :label="0">保密</el-radio>
          <el-radio :label="1">男</el-radio>
          <el-radio :label="2">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="年龄">
        <el-input-number v-model="props.form.age" :min="props.ageMin" :max="props.ageMax" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="props.form.email" maxlength="64" show-word-limit />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="props.form.phone" maxlength="16" show-word-limit />
      </el-form-item>
      <el-form-item label="个人简介">
        <el-input v-model="props.form.bio" type="textarea" :rows="props.bioRows" maxlength="200" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="emit('save')">保存</el-button>
    </template>
  </el-dialog>
</template>