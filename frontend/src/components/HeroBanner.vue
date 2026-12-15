<script setup>
import { onMounted, ref } from 'vue'

const slides = ['오늘의 상품', '무료 배송 3만 원 이상', '첫 주문 쿠폰']
const index = ref(0)

function next() {
  index.value = (index.value + 1) % slides.length
}

onMounted(() => {
  setInterval(next, 4000)
})
</script>

<template>
  <section class="hero">
    <img src="/images/hero.jpg" alt="오늘의 상품" />
    <p class="caption" v-text="slides[index]"></p>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
}
.hero img {
  width: 100%;
  border-radius: 8px;
}
.caption {
  position: absolute;
  left: 16px;
  bottom: 8px;
  margin: 0;
  padding: 4px 10px;
  border-radius: 4px;
  background: rgb(0 0 0 / 55%);
  color: #fff;
}
</style>
