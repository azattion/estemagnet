<script setup lang="ts">
import { ShoppingBag, Sparkles, LayoutGrid, ClipboardList } from 'lucide-vue-next'
import { useCartStore } from '../stores/cart'

const cart = useCartStore()
</script>

<template>
  <header class="sticky top-0 z-40">
    <!-- Announcement bar -->
    <div class="bg-[#1A1816] text-[#FAF8F5] text-xs sm:text-sm py-2 px-4 text-center tracking-wide">
      <span>Работаем в Бишкеке · Бесплатная доставка по городу от 3 000 сом · Печать за 1–2 дня</span>
    </div>

    <!-- Main nav -->
    <div class="bg-[#FAF8F5]/95 backdrop-blur-md border-b border-[#E8E2D9]">
      <div class="max-w-6xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-4">
        <RouterLink to="/" class="flex items-center gap-2.5 group">
          <div class="w-9 h-9 rounded-xl bg-[#1A1816] text-white flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform">
            <Sparkles class="w-5 h-5" />
          </div>
          <div class="leading-tight">
            <span class="font-display font-extrabold text-lg tracking-tight block">EsteMagnet</span>
            <span class="text-[10px] uppercase tracking-widest text-[#7A7267] block -mt-0.5">Бишкек · Фотомагниты</span>
          </div>
        </RouterLink>

        <nav class="hidden md:flex items-center gap-7 text-sm font-medium text-[#4A443E]">
          <RouterLink to="/#catalog" class="hover:text-[#D95D39] transition-colors flex items-center gap-1.5">
            <LayoutGrid class="w-4 h-4" />
            Каталог
          </RouterLink>
          <RouterLink to="/create/square-5x5" class="hover:text-[#D95D39] transition-colors">
            Конструктор
          </RouterLink>
          <RouterLink to="/#how-it-works" class="hover:text-[#D95D39] transition-colors">
            Как это работает
          </RouterLink>
          <RouterLink to="/admin" class="hover:text-[#D95D39] transition-colors flex items-center gap-1.5">
            <ClipboardList class="w-4 h-4" />
            Заказы (Админ)
          </RouterLink>
        </nav>

        <div class="flex items-center gap-3">
          <RouterLink
            to="/create/square-5x5"
            class="hidden sm:inline-flex items-center px-4 py-2 rounded-full bg-[#D95D39] text-white text-sm font-semibold hover:bg-[#C24F2E] transition-colors shadow-sm"
          >
            Создать магниты
          </RouterLink>

          <button
            type="button"
            @click="cart.openDrawer()"
            class="relative inline-flex items-center gap-2 px-3.5 py-2 rounded-full border border-[#DDD5C9] bg-white hover:border-[#1A1816] transition-colors text-sm font-medium cursor-pointer"
            aria-label="Открыть корзину"
          >
            <ShoppingBag class="w-4 h-4" />
            <span class="hidden sm:inline">Корзина</span>
            <span
              v-if="cart.totalCount > 0"
              class="min-w-5 h-5 px-1.5 rounded-full bg-[#D95D39] text-white text-xs font-bold flex items-center justify-center"
            >
              {{ cart.totalCount }}
            </span>
          </button>
        </div>
      </div>
    </div>
  </header>
</template>
