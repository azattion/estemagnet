import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import CustomizerView from '../views/CustomizerView.vue'
import CheckoutView from '../views/CheckoutView.vue'
import OrderSuccessView from '../views/OrderSuccessView.vue'
import AdminView from '../views/AdminView.vue'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to) {
    if (to.hash) {
      return { el: to.hash, behavior: 'smooth' }
    }
    return { top: 0 }
  },
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/create/:slug?', name: 'customizer', component: CustomizerView },
    { path: '/checkout', name: 'checkout', component: CheckoutView },
    { path: '/order/:orderNumber', name: 'order-success', component: OrderSuccessView },
    { path: '/admin', name: 'admin', component: AdminView },
  ],
})

export default router
