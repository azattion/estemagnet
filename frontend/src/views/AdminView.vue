<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RefreshCw, ExternalLink, Phone, MapPin, MessageSquare } from 'lucide-vue-next'
import { api, formatPrice } from '../api/client'
import type { OrderDto, OrderStatus } from '../types'

const orders = ref<OrderDto[]>([])
const loading = ref(true)
const error = ref<string | null>(null)
const statusFilter = ref<OrderStatus | ''>('')

const statusLabels: Record<OrderStatus, string> = {
  NEW: 'Новый',
  CONFIRMED: 'Подтверждён',
  IN_PRODUCTION: 'В печати',
  READY: 'Готов',
  COMPLETED: 'Выдан',
  CANCELLED: 'Отменён',
}

const statusColors: Record<OrderStatus, string> = {
  NEW: 'bg-amber-100 text-amber-800',
  CONFIRMED: 'bg-blue-100 text-blue-800',
  IN_PRODUCTION: 'bg-purple-100 text-purple-800',
  READY: 'bg-emerald-100 text-emerald-800',
  COMPLETED: 'bg-stone-200 text-stone-700',
  CANCELLED: 'bg-red-100 text-red-700',
}

async function fetchOrders() {
  loading.value = true
  error.value = null
  try {
    orders.value = await api.getOrders(statusFilter.value || undefined)
  } catch (e: any) {
    error.value = e?.message || 'Не удалось загрузить заказы'
  } finally {
    loading.value = false
  }
}

async function changeStatus(order: OrderDto, nextStatus: OrderStatus) {
  try {
    const updated = await api.updateOrderStatus(order.id, nextStatus)
    order.status = updated.status
  } catch (e: any) {
    error.value = e?.message || 'Ошибка обновления статуса'
  }
}

function formatDate(iso: string) {
  return new Date(iso).toLocaleString('ru-RU', {
    day: '2-digit',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  })
}

onMounted(fetchOrders)
</script>

<template>
  <div class="max-w-6xl mx-auto px-4 sm:px-6 py-10">
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
      <div>
        <p class="text-xs font-bold uppercase tracking-widest text-[#D95D39] mb-1">Панель магазина</p>
        <h1 class="font-display font-extrabold text-3xl tracking-tight">Заказы и макеты на печать</h1>
      </div>

      <div class="flex items-center gap-3">
        <select
          v-model="statusFilter"
          @change="fetchOrders"
          class="rounded-full border border-[#DDD5C9] bg-white px-4 py-2 text-sm font-medium focus:outline-none focus:border-[#D95D39]"
        >
          <option value="">Все статусы</option>
          <option v-for="(label, key) in statusLabels" :key="key" :value="key">
            {{ label }}
          </option>
        </select>

        <button
          type="button"
          @click="fetchOrders"
          class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-[#1A1816] text-white text-sm font-semibold hover:bg-[#D95D39] transition-colors cursor-pointer"
        >
          <RefreshCw class="w-4 h-4" />
          Обновить
        </button>
      </div>
    </div>

    <div v-if="error" class="rounded-2xl bg-red-50 border border-red-200 p-4 text-sm text-red-700 mb-6">
      {{ error }}
    </div>

    <div v-if="loading" class="space-y-4">
      <div v-for="n in 3" :key="n" class="h-44 rounded-3xl bg-white border border-[#E8E2D9] animate-pulse" />
    </div>

    <div
      v-else-if="orders.length === 0"
      class="bg-white rounded-3xl border border-[#E8E2D9] p-12 text-center"
    >
      <p class="font-display font-bold text-lg mb-1">Заказов пока нет</p>
      <p class="text-sm text-[#7A7267]">Как только клиент оформит набор в конструкторе, он сразу появится здесь.</p>
    </div>

    <div v-else class="space-y-5">
      <article
        v-for="order in orders"
        :key="order.id"
        class="bg-white rounded-3xl border border-[#E8E2D9] p-6 shadow-xs space-y-5"
      >
        <div class="flex flex-wrap items-start justify-between gap-4 border-b border-[#F2ECE3] pb-4">
          <div>
            <div class="flex items-center gap-2.5 flex-wrap">
              <span class="font-mono font-bold text-base">{{ order.orderNumber }}</span>
              <span
                class="text-xs px-2.5 py-0.5 rounded-full font-semibold"
                :class="statusColors[order.status]"
              >
                {{ statusLabels[order.status] }}
              </span>
              <span class="text-xs text-[#7A7267]">{{ formatDate(order.createdAt) }}</span>
            </div>
            <p class="font-semibold text-base mt-1">{{ order.customerName }}</p>
            <div class="flex flex-wrap items-center gap-4 text-xs text-[#5C544B] mt-1">
              <span class="inline-flex items-center gap-1">
                <Phone class="w-3.5 h-3.5 text-[#5C544B]" />
                {{ order.customerPhone }}
              </span>
              <span v-if="order.deliveryAddress" class="inline-flex items-center gap-1">
                <MapPin class="w-3.5 h-3.5 text-[#5C544B]" />
                {{ order.deliveryMethod }}: {{ order.deliveryAddress }}
              </span>
            </div>
            <p v-if="order.comment" class="text-xs text-[#5C544B] mt-2 inline-flex items-center gap-1.5 bg-[#FAF8F5] px-3 py-1.5 rounded-xl border border-[#E8E2D9]">
              <MessageSquare class="w-3.5 h-3.5 text-[#7A7267]" />
              {{ order.comment }}
            </p>
          </div>

          <div class="flex flex-col items-end gap-2">
            <span class="font-display font-extrabold text-xl">{{ formatPrice(order.totalAmount) }}</span>
            <select
              :value="order.status"
              @change="changeStatus(order, ($event.target as HTMLSelectElement).value as OrderStatus)"
              class="rounded-full border border-[#DDD5C9] bg-[#FAF8F5] px-3 py-1.5 text-xs font-semibold focus:outline-none focus:border-[#D95D39]"
            >
              <option v-for="(label, key) in statusLabels" :key="key" :value="key">
                {{ label }}
              </option>
            </select>
          </div>
        </div>

        <!-- Order items & downloadable photos -->
        <div class="space-y-4">
          <div
            v-for="item in order.items"
            :key="item.id"
            class="rounded-2xl bg-[#FAF8F5] p-4 border border-[#E8E2D9]"
          >
            <div class="flex flex-wrap justify-between gap-2 mb-3">
              <div>
                <p class="font-semibold text-sm">{{ item.productName }}</p>
                <p class="text-xs text-[#7A7267]">
                  {{ item.sizeLabel }} · Набор {{ item.packSize }} шт. ·
                  {{ item.finish === 'GLOSSY' ? 'Глянцевый' : 'Матовый' }}
                  <span v-if="item.withBorder"> · С белой рамкой</span>
                  · Кол-во наборов: {{ item.quantity }}
                </p>
              </div>
              <span class="font-semibold text-sm">{{ formatPrice(item.lineTotal) }}</span>
            </div>

            <div class="flex flex-wrap gap-3">
              <a
                v-for="photo in item.photos"
                :key="photo.id"
                :href="api.resolveMediaUrl(photo.fileUrl)"
                target="_blank"
                rel="noopener"
                class="group relative w-20 h-20 rounded-xl overflow-hidden border border-[#DDD5C9] bg-white block"
                :title="`Открыть ${photo.originalFilename} (копий: ${photo.copies})`"
              >
                <img
                  :src="api.resolveMediaUrl(photo.fileUrl)"
                  :alt="photo.originalFilename"
                  class="w-full h-full object-cover"
                />
                <span class="absolute top-1 left-1 bg-black/75 text-white text-[10px] font-bold px-1.5 py-0.5 rounded">
                  ×{{ photo.copies }}
                </span>
                <span class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center text-white">
                  <ExternalLink class="w-4 h-4" />
                </span>
              </a>
            </div>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>
