<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const productId = route.params.id
const product = ref(null)
const quantity = ref(1)
watch(quantity.value, (count) => {
  if (count < 1) quantity.value = 1
})

async function load() {
  const res = await fetch('/api/products/' + productId)
  product.value = await res.json()
}

function addToCart() {
  localStorage.setItem('cart-' + productId, String(quantity.value))
}

onMounted(load)
</script>

<template>
  <section v-if="product">
    <h1 v-text="product.name"></h1>
    <p v-text="`${product.price.toLocaleString()}원 · 재고 ${product.stock}개`"></p>
    <label>수량 <input v-model.number="quantity" type="number" min="1" /></label>
    <button type="button" @click="addToCart">장바구니에 담기</button>
  </section>
</template>
