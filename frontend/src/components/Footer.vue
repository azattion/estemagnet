<script setup lang="ts">
import { Sparkles } from 'lucide-vue-next'
</script>

<template>
  <footer class="bg-[#1A1816] text-[#D8D1C7] mt-20">
    <div class="max-w-6xl mx-auto px-4 sm:px-6 py-12 grid grid-cols-1 md:grid-cols-3 gap-8">
      <div>
        <div class="flex items-center gap-2.5 text-white mb-3">
          <div class="w-8 h-8 rounded-lg bg-white/15 text-white flex items-center justify-center">
            <Sparkles class="w-4 h-4" />
          </div>
          <span class="font-display font-bold text-lg">EsteMagnet</span>
        </div>
        <p class="text-sm text-[#A39B90] leading-relaxed">
          Интернет-магазин фотомагнитов в Бишкеке. Превращаем любимые фотографии со смартфона в плотные, яркие магниты ручной сборки.
        </p>
      </div>

      <div>
        <h4 class="text-white font-semibold text-sm mb-3">Разделы</h4>
        <ul class="space-y-2 text-sm text-[#A39B90]">
          <li><RouterLink to="/#catalog" class="hover:text-white transition-colors">Каталог магнитов</RouterLink></li>
          <li><RouterLink to="/create/square-5x5" class="hover:text-white transition-colors">Конструктор магнитов</RouterLink></li>
          <li><RouterLink to="/#how-it-works" class="hover:text-white transition-colors">Как это работает</RouterLink></li>
          <li><RouterLink to="/admin" class="hover:text-white transition-colors">Панель заказов (Админ)</RouterLink></li>
        </ul>
      </div>

      <div>
        <h4 class="text-white font-semibold text-sm mb-3">Работаем в Бишкеке · Без предоплаты</h4>
        <p class="text-sm text-[#A39B90] leading-relaxed">
          Самовывоз и курьерская доставка по г. Бишкек, а также отправка по Кыргызстану. Оформите заявку на сайте — менеджер проверит макеты и свяжется с вами для подтверждения.
        </p>
      </div>
    </div>
    <div class="border-t border-white/10 py-4 text-center text-xs text-[#7A7267]">
      © {{ new Date().getFullYear() }} EsteMagnet · Бишкек, Кыргызстан
    </div>
  </footer>
</template>
