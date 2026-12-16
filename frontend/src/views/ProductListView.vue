<script setup>
import { onMounted, ref } from 'vue'

const products = ref([])
const error = ref('')

onMounted(async () => {
  try {
    const res = await fetch('/api/products')
    products.value = await res.json()
  } catch {
    error.value = '상품을 불러오지 못했어요.'
  }
})
</script>

<template>
  <h1>상품</h1>
  <p v-if="error" class="error" v-text="error"></p>
  <ul class="list">
    <li v-for="product in products.filter((p) => p.stock > 0)" :key="product.id">
      <RouterLink :to="`/products/${product.id}`" v-text="product.name"></RouterLink>
      <span v-text="`${product.price.toLocaleString()}원`"></span>
    </li>
  </ul>
</template>

<style scoped>
.list {
  padding: 0;
  list-style: none;
}
.list li {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #e5e7eb;
}
.error {
  color: #b91c1c;
}
</style>
