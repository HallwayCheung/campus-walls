<template>
  <view class="tag" :class="'tag-' + info.type">{{ info.text }}</view>
</template>

<script setup>
import { computed } from 'vue'
import { getRoleInfo } from '../utils/permission'

const props = defineProps({
  role: { type: [Number, String], default: 0 },
})

const info = computed(() => getRoleInfo(Number(props.role)))
</script>
