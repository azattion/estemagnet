<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import {
  ArrowRight,
  Upload,
  Crop,
  PackageCheck,
  Star,
  Sparkles,
  ShieldCheck,
  Clock,
  Heart,
  Sun,
  Mountain,
  Flower2,
  Coffee,
  Plane,
} from 'lucide-vue-next'
import { api, formatPrice } from '../api/client'
import type { Product } from '../types'

const products = ref<Product[]>([])
const loading = ref(true)
const error = ref<string | null>(null)
const activeFilter = ref<'ALL' | 'ACRYLIC' | 'FLEXIBLE' | 'SPECIAL'>('ALL')

onMounted(async () => {
  try {
    products.value = await api.getProducts()
  } catch (e: any) {
    error.value = e?.message || 'Не удалось загрузить каталог'
  } finally {
    loading.value = false
  }
})

const filteredProducts = computed(() => {
  if (activeFilter.value === 'ALL') return products.value
  if (activeFilter.value === 'SPECIAL') {
    return products.value.filter((p) => p.magnetType === 'PUZZLE' || p.magnetType === 'GIFT_BOX')
  }
  return products.value.filter((p) => p.magnetType === activeFilter.value)
})

const heroTiles = [
  { bg: 'from-amber-200 via-orange-200 to-rose-200', caption: 'Лето 2026', icon: Sun },
  { bg: 'from-sky-200 via-indigo-200 to-purple-200', caption: 'Горы', icon: Mountain },
  { bg: 'from-emerald-200 via-teal-200 to-cyan-200', caption: 'Семья', icon: Heart },
  { bg: 'from-rose-200 via-pink-200 to-amber-100', caption: 'Свадьба', icon: Flower2 },
  { bg: 'from-stone-200 via-amber-100 to-orange-200', caption: 'Кофе утром', icon: Coffee },
  { bg: 'from-violet-200 via-fuchsia-200 to-rose-200', caption: 'Путешествия', icon: Plane },
]

function productCardGradient(type: string, index: number): string {
  const palettes = [
    'from-[#F9E7DC] to-[#F3D5C1]',
    'from-[#E5EEF6] to-[#D2E2F1]',
    'from-[#EFE7F4] to-[#E1D2EC]',
    'from-[#E4F0E8] to-[#CEE4D6]',
    'from-[#F7EBD5] to-[#EDD8B4]',
    'from-[#F6E2E5] to-[#ECCBD0]',
  ]
  if (type === 'PUZZLE') return 'from-[#F7EBD5] to-[#EDD8B4]'
  if (type === 'GIFT_BOX') return 'from-[#F6E2E5] to-[#ECCBD0]'
  return palettes[index % palettes.length]
}
</script>

<template>
  <div>
    <!-- Hero -->
    <section class="relative overflow-hidden border-b border-[#E8E2D9] bg-gradient-to-b from-[#FFFDF9] to-[#FAF8F5]">
      <div class="max-w-6xl mx-auto px-4 sm:px-6 py-14 sm:py-20 grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
        <div class="lg:col-span-6 space-y-6">
          <div class="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#FFF0EA] text-[#B84321] text-xs font-semibold border border-[#F5D3C6]">
            <Sparkles class="w-3.5 h-3.5" />
            Интернет-магазин фотомагнитов в Бишкеке
          </div>

          <h1 class="font-display font-extrabold text-4xl sm:text-5xl tracking-tight leading-[1.1] text-[#1A1816]">
            Ваши лучшие моменты — <span class="text-[#D95D39]">на видном месте</span> каждый день
          </h1>

          <p class="text-base sm:text-lg text-[#5C544B] leading-relaxed max-w-xl">
            Загрузите фотографии прямо с телефона или компьютера, подгоните кадр в онлайн-конструкторе и оформите заказ за 2 минуты. Без онлайн-оплаты — платите после подтверждения.
          </p>

          <div class="flex flex-wrap items-center gap-3 pt-1">
            <RouterLink
              to="/create/square-5x5"
              class="inline-flex items-center gap-2 px-6 py-3.5 rounded-full bg-[#D95D39] text-white font-semibold text-sm sm:text-base hover:bg-[#C24F2E] transition-all shadow-md hover:shadow-lg"
            >
              Загрузить свои фото
              <ArrowRight class="w-4 h-4" />
            </RouterLink>
            <a
              href="#catalog"
              class="inline-flex items-center gap-2 px-6 py-3.5 rounded-full bg-white text-[#1A1816] font-semibold text-sm sm:text-base border border-[#DDD5C9] hover:border-[#1A1816] transition-colors"
            >
              Смотреть форматы
            </a>
          </div>

          <div class="grid grid-cols-3 gap-4 pt-4 border-t border-[#E8E2D9]">
            <div class="flex items-center gap-2 text-xs sm:text-sm text-[#4A443E]">
              <Clock class="w-4 h-4 text-[#1A1816] shrink-0" />
              <span>Готово за 1–2 дня</span>
            </div>
            <div class="flex items-center gap-2 text-xs sm:text-sm text-[#4A443E]">
              <ShieldCheck class="w-4 h-4 text-[#1A1816] shrink-0" />
              <span>Защита от выцветания</span>
            </div>
            <div class="flex items-center gap-2 text-xs sm:text-sm text-[#4A443E]">
              <Heart class="w-4 h-4 text-[#1A1816] shrink-0" />
              <span>Ручная прессовка</span>
            </div>
          </div>
        </div>

        <!-- Visual Fridge Collage -->
        <div class="lg:col-span-6">
          <div class="relative rounded-3xl bg-[#EFEAE2] p-6 sm:p-8 border border-[#E2D9CC] shadow-inner">
            <div class="flex items-center justify-between mb-4 text-xs font-medium text-[#7A7267]">
              <span>Превью набора · 6 фотомагнитов 5×5 см</span>
              <span class="px-2.5 py-0.5 rounded-full bg-white text-[#1A1816] border border-[#E2D9CC]">Глянцевое покрытие</span>
            </div>
            <div class="grid grid-cols-3 gap-3.5 sm:gap-4">
              <div
                v-for="(tile, idx) in heroTiles"
                :key="idx"
                class="relative aspect-square rounded-xl p-2 bg-white magnet-shadow magnet-gloss transition-transform duration-300 hover:-translate-y-1"
                :class="idx % 2 === 0 ? '-rotate-1' : 'rotate-1'"
              >
                <div
                  class="w-full h-full rounded-lg bg-gradient-to-br flex flex-col items-center justify-center text-center p-2"
                  :class="tile.bg"
                >
                  <component :is="tile.icon" class="w-6 h-6 sm:w-7 sm:h-7 mb-1.5 text-[#1A1816]/75 stroke-[1.75]" />
                  <span class="text-[11px] font-semibold text-[#1A1816]/80">{{ tile.caption }}</span>
                </div>
              </div>
            </div>
            <div class="mt-5 flex items-center justify-between bg-white/85 backdrop-blur-xs rounded-2xl px-4 py-3 border border-[#E2D9CC]">
              <div>
                <p class="text-xs text-[#7A7267]">Набор от 6 штук</p>
                <p class="font-display font-bold text-base">от 790 сом</p>
              </div>
              <RouterLink
                to="/create/square-5x5"
                class="inline-flex items-center gap-1.5 text-xs font-semibold text-[#D95D39] hover:underline"
              >
                Собрать свой набор
                <ArrowRight class="w-3.5 h-3.5" />
              </RouterLink>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Catalog -->
    <section id="catalog" class="max-w-6xl mx-auto px-4 sm:px-6 py-16">
      <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-8">
        <div>
          <p class="text-xs font-bold uppercase tracking-widest text-[#D95D39] mb-1">Каталог</p>
          <h2 class="font-display font-extrabold text-3xl tracking-tight">Выберите формат магнитов</h2>
        </div>

        <div class="flex flex-wrap gap-2">
          <button
            v-for="tab in [
              { id: 'ALL', label: 'Все форматы' },
              { id: 'ACRYLIC', label: 'Акриловые' },
              { id: 'FLEXIBLE', label: 'Гибкие' },
              { id: 'SPECIAL', label: 'Пазлы и подарки' },
            ]"
            :key="tab.id"
            type="button"
            @click="activeFilter = tab.id as any"
            class="px-4 py-2 rounded-full text-xs sm:text-sm font-medium border transition-colors cursor-pointer"
            :class="
              activeFilter === tab.id
                ? 'bg-[#1A1816] text-white border-[#1A1816]'
                : 'bg-white text-[#4A443E] border-[#DDD5C9] hover:border-[#1A1816]'
            "
          >
            {{ tab.label }}
          </button>
        </div>
      </div>

      <div v-if="loading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="n in 6"
          :key="n"
          class="h-88 rounded-3xl bg-white border border-[#E8E2D9] animate-pulse p-5"
        />
      </div>

      <div
        v-else-if="error"
        class="rounded-2xl bg-red-50 border border-red-200 p-6 text-red-800 text-sm"
      >
        <p class="font-semibold mb-1">Не удалось подключиться к серверу</p>
        <p>{{ error }}. Убедитесь, что Spring Boot backend запущен на порту 8080.</p>
      </div>

      <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        <article
          v-for="(product, idx) in filteredProducts"
          :key="product.id"
          class="group bg-white rounded-3xl border border-[#E8E2D9] overflow-hidden flex flex-col hover:shadow-xl hover:border-[#D6CCC0] transition-all duration-300"
        >
          <!-- Visual card preview -->
          <div
            class="relative h-52 bg-gradient-to-br p-6 flex items-center justify-center overflow-hidden"
            :class="productCardGradient(product.magnetType, idx)"
          >
            <span
              v-if="product.badge"
              class="absolute top-4 left-4 px-3 py-1 rounded-full bg-white/95 text-[#1A1816] text-xs font-bold shadow-xs"
            >
              {{ product.badge }}
            </span>

            <span class="absolute top-4 right-4 px-2.5 py-1 rounded-full bg-[#1A1816]/80 text-white text-[11px] font-medium">
              {{ product.sizeLabel }}
            </span>

            <!-- Realistic magnet mockup -->
            <div class="flex items-center justify-center gap-3 group-hover:scale-105 transition-transform duration-300">
              <div
                class="bg-white rounded-lg p-1.5 magnet-shadow magnet-gloss relative -rotate-6"
                :style="{
                  width: product.aspectRatio < 0.9 ? '76px' : '92px',
                  height: product.aspectRatio < 0.9 ? '104px' : '92px',
                }"
              >
                <div class="w-full h-full rounded bg-gradient-to-br from-[#D95D39]/25 to-[#1A1816]/15 flex items-center justify-center text-xs font-semibold text-[#5C544B]">
                  Фото 1
                </div>
              </div>
              <div
                class="bg-white rounded-lg p-1.5 magnet-shadow magnet-gloss relative rotate-6 -ml-5 mt-5"
                :style="{
                  width: product.aspectRatio < 0.9 ? '76px' : '92px',
                  height: product.aspectRatio < 0.9 ? '104px' : '92px',
                }"
              >
                <div class="w-full h-full rounded bg-gradient-to-br from-amber-300/40 to-rose-300/40 flex items-center justify-center text-xs font-semibold text-[#5C544B]">
                  Фото 2
                </div>
              </div>
            </div>
          </div>

          <div class="p-6 flex-1 flex flex-col">
            <h3 class="font-display font-bold text-lg leading-snug mb-1">{{ product.name }}</h3>
            <p class="text-xs text-[#7A7267] mb-3">{{ product.subtitle }}</p>
            <p class="text-sm text-[#4A443E] line-clamp-2 mb-5 flex-1">
              {{ product.description }}
            </p>

            <div class="flex items-center justify-between pt-4 border-t border-[#F2ECE3]">
              <div>
                <div class="flex items-baseline gap-2">
                  <span class="font-display font-extrabold text-xl">
                    от {{ formatPrice(product.basePrice) }}
                  </span>
                  <span
                    v-if="product.oldPrice"
                    class="text-xs text-[#9E9487] line-through"
                  >
                    {{ formatPrice(product.oldPrice) }}
                  </span>
                </div>
                <p class="text-[11px] text-[#7A7267]">
                  Наборы: {{ product.packSizes.join(' / ') }} шт.
                </p>
              </div>

              <RouterLink
                :to="`/create/${product.slug}`"
                class="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-[#1A1816] text-white text-xs font-semibold hover:bg-[#D95D39] transition-colors"
              >
                Создать
                <ArrowRight class="w-3.5 h-3.5" />
              </RouterLink>
            </div>
          </div>
        </article>
      </div>
    </section>

    <!-- How it works -->
    <section id="how-it-works" class="bg-white border-y border-[#E8E2D9] py-16">
      <div class="max-w-6xl mx-auto px-4 sm:px-6">
        <div class="text-center max-w-xl mx-auto mb-12">
          <p class="text-xs font-bold uppercase tracking-widest text-[#D95D39] mb-1">Всё просто</p>
          <h2 class="font-display font-extrabold text-3xl tracking-tight">Как заказать фотомагниты</h2>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div class="rounded-3xl bg-[#FAF8F5] p-7 border border-[#E8E2D9]">
            <div class="w-12 h-12 rounded-2xl bg-[#EFEAE2] text-[#1A1816] flex items-center justify-center mb-4">
              <Upload class="w-6 h-6" />
            </div>
            <h3 class="font-display font-bold text-lg mb-2">1. Загрузите фотографии</h3>
            <p class="text-sm text-[#5C544B] leading-relaxed">
              Выберите размер и количество магнитов в наборе, затем загрузите снимки с телефона или компьютера.
            </p>
          </div>

          <div class="rounded-3xl bg-[#FAF8F5] p-7 border border-[#E8E2D9]">
            <div class="w-12 h-12 rounded-2xl bg-[#EFEAE2] text-[#1A1816] flex items-center justify-center mb-4">
              <Crop class="w-6 h-6" />
            </div>
            <h3 class="font-display font-bold text-lg mb-2">2. Настройте кадр</h3>
            <p class="text-sm text-[#5C544B] leading-relaxed">
              Приблизьте, поверните или добавьте белую рамку Polaroid — вы сразу видите, как будет выглядеть каждый магнит.
            </p>
          </div>

          <div class="rounded-3xl bg-[#FAF8F5] p-7 border border-[#E8E2D9]">
            <div class="w-12 h-12 rounded-2xl bg-[#EFEAE2] text-[#1A1816] flex items-center justify-center mb-4">
              <PackageCheck class="w-6 h-6" />
            </div>
            <h3 class="font-display font-bold text-lg mb-2">3. Получите готовый набор</h3>
            <p class="text-sm text-[#5C544B] leading-relaxed">
              Отправьте заявку без предоплаты. Мы проверим качество снимков, свяжемся с вами и изготовим магниты за 1–2 дня.
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- Reviews -->
    <section class="max-w-6xl mx-auto px-4 sm:px-6 pt-16">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div
          v-for="review in [
            {
              name: 'Анна К.',
              text: 'Заказывала набор из 12 магнитов 5×5 см из отпуска. Цвета сочные, глянцевый слой очень приятный, на холодильнике держатся намертво!',
            },
            {
              name: 'Дмитрий М.',
              text: 'Удобный конструктор: сразу обрезал фотки как нужно и добавил рамку. Сделали за один день, забрал самовывозом.',
            },
            {
              name: 'Елена С.',
              text: 'Брала подарочный набор «Воспоминания» для родителей — коробка аккуратная, магниты как маленькие открытки. Очень довольна!',
            },
          ]"
          :key="review.name"
          class="bg-white rounded-3xl p-6 border border-[#E8E2D9]"
        >
          <div class="flex items-center gap-1 text-[#1A1816] mb-3">
            <Star v-for="i in 5" :key="i" class="w-4 h-4 fill-current" />
          </div>
          <p class="text-sm text-[#4A443E] leading-relaxed mb-4">«{{ review.text }}»</p>
          <p class="text-xs font-bold text-[#1A1816]">{{ review.name }}</p>
        </div>
      </div>
    </section>
  </div>
</template>
