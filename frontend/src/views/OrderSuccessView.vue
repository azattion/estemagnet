<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { CheckCircle2, ArrowRight, ClipboardList } from 'lucide-vue-next'
import { api, formatPrice } from '../api/client'
import type { OrderDto } from '../types'

const route = useRoute()
const order = ref<OrderDto | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

onMounted(async () => {
  const num = route.params.orderNumber as string
  try {
    order.value = await api.getOrderByNumber(num)
  } catch (e: any) {
    error.value = e?.message || 'Заказ не найден'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="max-w-2xl mx-auto px-4 sm:px-6 py-14">
    <div v-if="loading" class="h-64 rounded-3xl bg-white border border-[#E8E2D9] animate-pulse" />

    <div
      v-else-if="error"
      class="bg-white rounded-3xl border border-[#E8E2D9] p-8 text-center"
    >
      <p class="font-display font-bold text-lg text-red-700 mb-2">{{ error }}</p>
      <RouterLink to="/" class="text-sm text-[#D95D39] font-semibold hover:underline">
        На главную
      </RouterLink>
    </div>

    <div
      v-else-if="order"
      class="bg-white rounded-3xl border border-[#E8E2D9] p-8 sm:p-10 shadow-sm space-y-6"
    >
      <div class="text-center space-y-3">
        <div class="w-16 h-16 rounded-full bg-emerald-100 text-emerald-600 flex items-center justify-center mx-auto">
          <CheckCircle2 class="w-9 h-9" />
        </div>
        <h1 class="font-display font-extrabold text-3xl tracking-tight">Заказ принят!</h1>
        <p class="text-sm text-[#5C544B]">
          Номер вашей заявки:
          <span class="font-mono font-bold text-[#1A1816] bg-[#FAF8F5] px-2.5 py-1 rounded-lg border border-[#E8E2D9]">
            {{ order.orderNumber }}
          </span>
        </p>
        <p class="text-sm text-[#7A7267] max-w-md mx-auto">
          Спасибо, <strong>{{ order.customerName }}</strong>! Мы проверим ваши фотографии и свяжемся по номеру
          <strong>{{ order.customerPhone }}</strong> для подтверждения заказа.
        </p>
      </div>

      <div class="border-t border-[#E8E2D9] pt-5 space-y-4">
        <div
          v-for="item in order.items"
          :key="item.id"
          class="rounded-2xl bg-[#FAF8F5] p-4 border border-[#E8E2D9]"
        >
          <div class="flex justify-between gap-3">
            <div>
              <p class="font-semibold text-sm">{{ item.productName }}</p>
              <p class="text-xs text-[#7A7267]">
                {{ item.sizeLabel }} · Набор {{ item.packSize }} шт. · {{ item.finish === 'GLOSSY' ? 'Глянец' : 'Матовый' }}
              </p>
            </div>
            <p class="font-display font-bold text-sm">{{ formatPrice(item.lineTotal) }}</p>
          </div>
          <div class="flex flex-wrap gap-2 mt-3">
            <img
              v-for="photo in item.photos"
              :key="photo.id"
              :src="api.resolveMediaUrl(photo.fileUrl)"
              class="w-12 h-12 rounded-lg object-cover border border-[#E8E2D9]"
            />
          </div>
        </div>

        <div class="flex items-center justify-between pt-2">
          <span class="text-sm text-[#5C544B]">Сумма заказа (без онлайн-оплаты)</span>
          <span class="font-display font-extrabold text-xl">{{ formatPrice(order.totalAmount) }}</span>
        </div>
      </div>

      <div class="flex flex-wrap items-center justify-center gap-3 pt-2">
        <RouterLink
          to="/"
          class="inline-flex items-center gap-2 px-6 py-3 rounded-full bg-[#1A1816] text-white text-sm font-semibold hover:bg-[#D95D39] transition-colors"
        >
          На главную
          <ArrowRight class="w-4 h-4" />
        </RouterLink>
        <RouterLink
          to="/admin"
          class="inline-flex items-center gap-2 px-5 py-3 rounded-full border border-[#DDD5C9] text-sm font-semibold hover:border-[#1A1816] transition-colors"
        >
          <ClipboardList class="w-4 h-4" />
          Открыть в админке
        </RouterLink>
      </div>
    </div>
  </div>
</template>
