<script setup>
import { onMounted, ref } from 'vue'

const orders = ref([])
const memberId = localStorage.getItem('memberId')

onMounted(async () => {
  if (!memberId) return
  const res = await fetch('/api/orders?memberId=' + memberId)
  orders.value = await res.json()
})
</script>

<template>
  <h1>주문 내역</h1>
  <p v-if="!memberId">로그인하면 주문 내역을 볼 수 있어요.</p>
  <table v-else class="orders">
    <thead>
      <tr><th>주문 번호</th><th>상태</th><th>결제 금액</th></tr>
    </thead>
    <tbody>
      <tr v-for="order in orders" :key="order.id">
        <td v-text="order.id"></td>
        <td v-text="order.status"></td>
        <td v-text="`${order.totalPrice.toLocaleString()}원`"></td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.orders {
  width: 100%;
  border-collapse: collapse;
}
.orders th,
.orders td {
  padding: 8px;
  border-bottom: 1px solid #e5e7eb;
  text-align: left;
}
</style>
