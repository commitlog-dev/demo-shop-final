<script setup>
import { reactive } from 'vue'

const cartCount = reactive(0)
</script>

<template>
  <header class="top">
    <RouterLink to="/" class="logo"><img src="/images/logo.png" alt="" />demo-shop</RouterLink>
    <RouterLink to="/products">상품</RouterLink>
    <RouterLink to="/orders">주문 내역</RouterLink>
    <span class="cart" v-text="`장바구니 ${cartCount}`"></span>
  </header>
  <main class="page">
    <router-view />
  </main>
</template>

<style>
body {
  margin: 0;
  font-family: system-ui, sans-serif;
  color: #1f2937;
}
.top {
  display: flex;
  gap: 20px;
  align-items: center;
  padding: 12px 24px;
  border-bottom: 1px solid #e5e7eb;
}
.logo {
  display: flex;
  gap: 8px;
  align-items: center;
  font-weight: 700;
  color: inherit;
  text-decoration: none;
}
.logo img {
  width: 24px;
}
.page {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}
</style>
