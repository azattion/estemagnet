<script setup lang="ts">
import { X, Trash2, Plus, Minus, ShoppingBag, ArrowRight, Truck } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { api, formatPrice } from '../api/client'

const cart = useCartStore()
const router = useRouter()

function goToCheckout() {
  cart.closeDrawer()
  router.push('/checkout')
}
</script>

<template>
  <Teleport to="body">
    <Transition
      enter-active-class="transition-opacity duration-200"
      enter-from-class="opacity-0"
      enter-to-class="opacity-100"
      leave-active-class="transition-opacity duration-200"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div
        v-if="cart.isDrawerOpen"
        class="fixed inset-0 z-50 bg-black/40 backdrop-blur-[2px]"
        @click="cart.closeDrawer()"
      />
    </Transition>

    <Transition
      enter-active-class="transition-transform duration-300 ease-out"
      enter-from-class="translate-x-full"
      enter-to-class="translate-x-0"
      leave-active-class="transition-transform duration-200 ease-in"
      leave-from-class="translate-x-0"
      leave-to-class="translate-x-full"
    >
      <aside
        v-if="cart.isDrawerOpen"
        class="fixed right-0 top-0 bottom-0 z-50 w-full max-w-md bg-[#FAF8F5] shadow-2xl flex flex-col border-l border-[#E8E2D9]"
      >
        <div class="px-6 py-4 bg-white border-b border-[#E8E2D9] flex items-center justify-between">
          <div class="flex items-center gap-2.5">
            <ShoppingBag class="w-5 h-5 text-[#1A1816]" />
            <h2 class="font-display font-bold text-lg">Ваша корзина</h2>
            <span class="text-xs px-2 py-0.5 rounded-full bg-[#F2ECE3] text-[#5C544B] font-semibold">
              {{ cart.totalCount }}
            </span>
          </div>
          <button
            type="button"
            @click="cart.closeDrawer()"
            class="p-2 rounded-full hover:bg-[#F2ECE3] transition-colors cursor-pointer"
          >
            <X class="w-5 h-5" />
          </button>
        </div>

        <!-- Free shipping progress -->
        <div v-if="cart.items.length > 0" class="px-6 py-3 bg-[#FFF5F1] border-b border-[#F5DCD2]">
          <div class="flex items-center gap-2 text-xs font-medium text-[#7A3520] mb-1.5">
            <Truck class="w-4 h-4 shrink-0" />
            <span v-if="cart.remainingForFreeShipping > 0">
              Добавьте ещё на <strong>{{ formatPrice(cart.remainingForFreeShipping) }}</strong> для бесплатной доставки
            </span>
            <span v-else>
              <strong>Бесплатная доставка</strong> активирована!
            </span>
          </div>
          <div class="h-1.5 bg-[#F5DCD2] rounded-full overflow-hidden">
            <div
              class="h-full bg-[#D95D39] rounded-full transition-all duration-300"
              :style="{ width: `${Math.min(100, (cart.subtotal / cart.freeShippingThreshold) * 100)}%` }"
            />
          </div>
        </div>

        <!-- Items -->
        <div class="flex-1 overflow-y-auto p-6 space-y-4">
          <div v-if="cart.items.length === 0" class="h-full flex flex-col items-center justify-center text-center py-12">
            <div class="w-16 h-16 rounded-2xl bg-[#F2ECE3] flex items-center justify-center mb-4 text-[#8C8275]">
              <ShoppingBag class="w-8 h-8" />
            </div>
            <p class="font-display font-bold text-lg mb-1">Корзина пока пуста</p>
            <p class="text-sm text-[#7A7267] max-w-xs mb-6">
              Выберите формат магнитов и загрузите любимые фотографии в конструкторе.
            </p>
            <RouterLink
              to="/create/square-5x5"
              @click="cart.closeDrawer()"
              class="inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-[#D95D39] text-white text-sm font-semibold hover:bg-[#C24F2E] transition-colors"
            >
              Перейти в конструктор
              <ArrowRight class="w-4 h-4" />
            </RouterLink>
          </div>

          <div
            v-for="item in cart.items"
            :key="item.id"
            class="bg-white rounded-2xl p-4 border border-[#E8E2D9] shadow-xs"
          >
            <div class="flex items-start justify-between gap-3">
              <div>
                <h3 class="font-semibold text-sm leading-snug">{{ item.productName }}</h3>
                <p class="text-xs text-[#7A7267] mt-0.5">
                  {{ item.sizeLabel }} · Набор {{ item.packSize }} шт. ·
                  {{ item.finish === 'GLOSSY' ? 'Глянец' : 'Матовый' }}
                  <span v-if="item.withBorder"> · Рамка</span>
                </p>
              </div>
              <button
                type="button"
                @click="cart.removeItem(item.id)"
                class="text-[#9E9487] hover:text-red-600 p-1 transition-colors cursor-pointer"
                title="Удалить"
              >
                <Trash2 class="w-4 h-4" />
              </button>
            </div>

            <!-- Photo thumbs -->
            <div class="flex items-center gap-1.5 mt-3 overflow-x-auto pb-1">
              <div
                v-for="photo in item.photos.slice(0, 6)"
                :key="photo.id"
                class="relative w-11 h-11 rounded-md overflow-hidden border border-[#E8E2D9] shrink-0 bg-[#F2ECE3]"
              >
                <img
                  :src="api.resolveMediaUrl(photo.fileUrl)"
                  :alt="photo.originalFilename"
                  class="w-full h-full object-cover"
                />
                <span
                  v-if="photo.copies > 1"
                  class="absolute bottom-0 right-0 bg-black/70 text-white text-[10px] px-1 rounded-tl"
                >
                  ×{{ photo.copies }}
                </span>
              </div>
              <div
                v-if="item.photos.length > 6"
                class="w-11 h-11 rounded-md bg-[#F2ECE3] text-[#5C544B] text-xs font-semibold flex items-center justify-center shrink-0"
              >
                +{{ item.photos.length - 6 }}
              </div>
            </div>

            <div class="mt-3 pt-3 border-t border-[#F2ECE3] flex items-center justify-between">
              <div class="inline-flex items-center border border-[#DDD5C9] rounded-full bg-[#FAF8F5]">
                <button
                  type="button"
                  @click="cart.updateQuantity(item.id, -1)"
                  class="p-1.5 hover:text-[#D95D39] cursor-pointer"
                >
                  <Minus class="w-3.5 h-3.5" />
                </button>
                <span class="px-2.5 text-xs font-semibold">{{ item.quantity }}</span>
                <button
                  type="button"
                  @click="cart.updateQuantity(item.id, 1)"
                  class="p-1.5 hover:text-[#D95D39] cursor-pointer"
                >
                  <Plus class="w-3.5 h-3.5" />
                </button>
              </div>
              <div class="font-display font-bold text-sm">
                {{ formatPrice(item.unitPrice * item.quantity) }}
              </div>
            </div>
          </div>
        </div>

        <!-- Footer -->
        <div v-if="cart.items.length > 0" class="p-6 bg-white border-t border-[#E8E2D9] space-y-3">
          <div class="flex items-center justify-between text-base">
            <span class="text-[#5C544B]">Итого</span>
            <span class="font-display font-extrabold text-xl">{{ formatPrice(cart.subtotal) }}</span>
          </div>
          <p class="text-xs text-[#7A7267]">
            Оплата онлайн не требуется — мы подтвердим заказ и уточним детали доставки.
          </p>
          <button
            type="button"
            @click="goToCheckout"
            class="w-full py-3.5 px-6 rounded-full bg-[#1A1816] text-white font-semibold text-sm hover:bg-[#D95D39] transition-colors flex items-center justify-center gap-2 cursor-pointer"
          >
            Оформить заказ
            <ArrowRight class="w-4 h-4" />
          </button>
        </div>
      </aside>
    </Transition>
  </Teleport>
</template>
