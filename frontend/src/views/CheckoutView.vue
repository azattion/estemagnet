<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, CheckCircle2, Truck, Store, Package, AlertCircle } from 'lucide-vue-next'
import { useCartStore } from '../stores/cart'
import { api, formatPrice } from '../api/client'

const cart = useCartStore()
const router = useRouter()

const customerName = ref('')
const customerPhone = ref('')
const customerEmail = ref('')
const deliveryMethod = ref<'PICKUP' | 'COURIER' | 'SHIPPING'>('COURIER')
const deliveryAddress = ref('')
const comment = ref('')

const submitting = ref(false)
const error = ref<string | null>(null)

async function submitOrder() {
  if (cart.items.length === 0) return
  if (!customerName.value.trim() || !customerPhone.value.trim()) {
    error.value = 'Пожалуйста, укажите имя и номер телефона'
    return
  }
  if (deliveryMethod.value !== 'PICKUP' && !deliveryAddress.value.trim()) {
    error.value = 'Укажите адрес доставки'
    return
  }

  submitting.value = true
  error.value = null

  try {
    const order = await api.createOrder({
      customerName: customerName.value.trim(),
      customerPhone: customerPhone.value.trim(),
      customerEmail: customerEmail.value.trim() || undefined,
      deliveryMethod: deliveryMethod.value,
      deliveryAddress: deliveryMethod.value === 'PICKUP' ? 'Самовывоз' : deliveryAddress.value.trim(),
      comment: comment.value.trim() || undefined,
      items: cart.items.map((item) => ({
        productId: item.productId,
        packSize: item.packSize,
        finish: item.finish,
        withBorder: item.withBorder,
        quantity: item.quantity,
        photos: item.photos.map((p) => ({
          fileUrl: p.fileUrl,
          originalFilename: p.originalFilename,
          copies: p.copies,
        })),
      })),
    })

    cart.clear()
    router.push(`/order/${order.orderNumber}`)
  } catch (e: any) {
    error.value = e?.message || 'Не удалось оформить заказ'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="max-w-5xl mx-auto px-4 sm:px-6 py-10">
    <RouterLink
      to="/create/square-5x5"
      class="inline-flex items-center gap-1.5 text-sm text-[#5C544B] hover:text-[#1A1816] mb-6"
    >
      <ArrowLeft class="w-4 h-4" />
      Вернуться в конструктор
    </RouterLink>

    <h1 class="font-display font-extrabold text-3xl tracking-tight mb-8">Оформление заказа</h1>

    <div
      v-if="cart.items.length === 0"
      class="bg-white rounded-3xl border border-[#E8E2D9] p-10 text-center"
    >
      <p class="font-display font-bold text-lg mb-2">Корзина пуста</p>
      <p class="text-sm text-[#7A7267] mb-6">Добавьте хотя бы один набор магнитов, чтобы оформить заявку.</p>
      <RouterLink
        to="/create/square-5x5"
        class="inline-flex px-6 py-3 rounded-full bg-[#D95D39] text-white text-sm font-semibold hover:bg-[#C24F2E]"
      >
        Перейти в конструктор
      </RouterLink>
    </div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Form -->
      <form
        @submit.prevent="submitOrder"
        class="lg:col-span-7 bg-white rounded-3xl border border-[#E8E2D9] p-6 sm:p-8 space-y-6"
      >
        <div
          v-if="error"
          class="rounded-2xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700 flex items-center gap-2"
        >
          <AlertCircle class="w-4 h-4 shrink-0" />
          <span>{{ error }}</span>
        </div>

        <div class="space-y-4">
          <h2 class="font-display font-bold text-lg">Контактные данные</h2>

          <div>
            <label class="block text-xs font-semibold text-[#5C544B] mb-1.5">Ваше имя *</label>
            <input
              v-model="customerName"
              type="text"
              required
              placeholder="Например, Анна Смирнова"
              class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm focus:outline-none focus:border-[#D95D39]"
            />
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label class="block text-xs font-semibold text-[#5C544B] mb-1.5">Телефон / WhatsApp / Telegram *</label>
              <input
                v-model="customerPhone"
                type="tel"
                required
                placeholder="+996 (700) 123-456"
                class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm focus:outline-none focus:border-[#D95D39]"
              />
            </div>

            <div>
              <label class="block text-xs font-semibold text-[#5C544B] mb-1.5">Email (необязательно)</label>
              <input
                v-model="customerEmail"
                type="email"
                placeholder="name@example.com"
                class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm focus:outline-none focus:border-[#D95D39]"
              />
            </div>
          </div>
        </div>

        <div class="space-y-4 pt-2 border-t border-[#F2ECE3]">
          <h2 class="font-display font-bold text-lg">Способ получения</h2>

          <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <button
              v-for="opt in [
                { id: 'COURIER', label: 'Курьером', desc: 'По Бишкеку', icon: Truck },
                { id: 'PICKUP', label: 'Самовывоз', desc: 'Бишкек, бесплатно', icon: Store },
                { id: 'SHIPPING', label: 'Доставка по КР', desc: 'В регионы', icon: Package },
              ]"
              :key="opt.id"
              type="button"
              @click="deliveryMethod = opt.id as any"
              class="p-3.5 rounded-2xl border text-left transition-all cursor-pointer"
              :class="
                deliveryMethod === opt.id
                  ? 'border-[#D95D39] bg-[#FFF5F1]'
                  : 'border-[#DDD5C9] bg-[#FAF8F5] hover:border-[#1A1816]'
              "
            >
              <component :is="opt.icon" class="w-4 h-4 text-[#D95D39] mb-2" />
              <span class="block text-sm font-bold">{{ opt.label }}</span>
              <span class="block text-xs text-[#7A7267]">{{ opt.desc }}</span>
            </button>
          </div>

          <div v-if="deliveryMethod !== 'PICKUP'">
            <label class="block text-xs font-semibold text-[#5C544B] mb-1.5">Адрес доставки *</label>
            <input
              v-model="deliveryAddress"
              type="text"
              required
              placeholder="Бишкек, улица, дом, квартира"
              class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm focus:outline-none focus:border-[#D95D39]"
            />
          </div>

          <div>
            <label class="block text-xs font-semibold text-[#5C544B] mb-1.5">Комментарий к заказу</label>
            <textarea
              v-model="comment"
              rows="3"
              placeholder="Пожелания по упаковке, срокам или звонку..."
              class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm focus:outline-none focus:border-[#D95D39]"
            />
          </div>
        </div>

        <div class="rounded-2xl bg-[#FAF8F5] border border-[#E8E2D9] p-4 flex items-start gap-3">
          <CheckCircle2 class="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
          <div class="text-xs text-[#4A443E] leading-relaxed">
            <strong class="text-[#1A1816] block mb-0.5">Без онлайн-оплаты</strong>
            Сейчас ничего оплачивать не нужно. После отправки заявки мы проверим загруженные фотографии и свяжемся с вами для подтверждения заказа.
          </div>
        </div>

        <button
          type="submit"
          :disabled="submitting"
          class="w-full py-4 px-6 rounded-full bg-[#D95D39] text-white font-semibold text-base hover:bg-[#C24F2E] disabled:opacity-50 transition-colors shadow-md cursor-pointer"
        >
          {{ submitting ? 'Отправляем заказ...' : `Отправить заказ на ${formatPrice(cart.subtotal)}` }}
        </button>
      </form>

      <!-- Summary -->
      <aside class="lg:col-span-5 bg-white rounded-3xl border border-[#E8E2D9] p-6 space-y-4">
        <h2 class="font-display font-bold text-lg">Ваш заказ</h2>

        <div class="space-y-4 divide-y divide-[#F2ECE3]">
          <div v-for="item in cart.items" :key="item.id" class="pt-4 first:pt-0">
            <div class="flex justify-between gap-3">
              <div>
                <p class="font-semibold text-sm">{{ item.productName }}</p>
                <p class="text-xs text-[#7A7267]">
                  {{ item.packSize }} шт. · {{ item.finish === 'GLOSSY' ? 'Глянец' : 'Матовый' }}
                  <span v-if="item.withBorder"> · Рамка</span> · ×{{ item.quantity }}
                </p>
              </div>
              <p class="font-display font-bold text-sm shrink-0">
                {{ formatPrice(item.unitPrice * item.quantity) }}
              </p>
            </div>
            <div class="flex gap-1.5 mt-2.5 overflow-x-auto">
              <img
                v-for="photo in item.photos.slice(0, 5)"
                :key="photo.id"
                :src="api.resolveMediaUrl(photo.fileUrl)"
                class="w-10 h-10 rounded object-cover border border-[#E8E2D9] shrink-0"
              />
            </div>
          </div>
        </div>

        <div class="pt-4 border-t border-[#E8E2D9] space-y-2 text-sm">
          <div class="flex justify-between text-[#5C544B]">
            <span>Товары</span>
            <span>{{ formatPrice(cart.subtotal) }}</span>
          </div>
          <div class="flex justify-between text-[#5C544B]">
            <span>Доставка</span>
            <span>{{ cart.remainingForFreeShipping === 0 || deliveryMethod === 'PICKUP' ? 'Бесплатно' : 'Уточнит менеджер' }}</span>
          </div>
          <div class="flex justify-between items-baseline pt-2 border-t border-[#F2ECE3]">
            <span class="font-semibold">Итого</span>
            <span class="font-display font-extrabold text-xl">{{ formatPrice(cart.subtotal) }}</span>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>
