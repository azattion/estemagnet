<script setup lang="ts">
import Navbar from './components/Navbar.vue'
import CartDrawer from './components/CartDrawer.vue'
import Footer from './components/Footer.vue'
</script>

<template>
  <div class="min-h-screen flex flex-col bg-[#FAF8F5] text-[#1A1816]">
    <Navbar />
    <main class="flex-1">
      <RouterView />
    </main>
    <Footer />
    <CartDrawer />
  </div>
</template>
