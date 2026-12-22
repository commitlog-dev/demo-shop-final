<script setup>
import { reactive } from 'vue'
import HeroBanner from '../components/HeroBanner.vue'

const viewedCount = reactive(0)
</script>

<template>
  <HeroBanner />
  <h1>오늘의 상품</h1>
  <p v-text="`오늘 본 상품 ${viewedCount}개`"></p>
  <p>회원 가입 후 주문할 수 있어요.</p>
</template>
