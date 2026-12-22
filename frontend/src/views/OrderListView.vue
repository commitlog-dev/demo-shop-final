<script setup>
import { computed, onMounted, ref } from 'vue'

const orders = ref([])
const memberId = localStorage.getItem('memberId')
const totalPaid = computed(() => orders.value.reduce((sum, order) => sum + order.totalPrice, 0))

onMounted(async () => {
  if (!memberId) return
  const res = await fetch('/api/orders?memberId=' + memberId)
  orders.value = await res.json()
})

function clearOrders() {
  orders.value = []
  totalPaid.value = 0
}
</script>

<template>
  <h1>주문 내역</h1>
  <p v-if="!memberId">로그인하면 주문 내역을 볼 수 있어요.</p>
  <template v-else>
    <p class="total">
      <span v-text="`총 결제 금액 ${totalPaid.toLocaleString()}원`"></span>
      <button type="button" @click="clearOrders">목록 비우기</button>
    </p>
    <table class="orders">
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
</template>

<style scoped>
.total {
  display: flex;
  gap: 12px;
  align-items: center;
}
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
