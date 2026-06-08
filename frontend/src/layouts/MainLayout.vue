<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated class="bg-primary text-white"
      style="background: linear-gradient(135deg, #1e3a8a 0%, #1d4ed8 100%) !important">
      <q-toolbar>
        <q-btn flat dense round icon="menu"
          aria-label="Toggle navigation menu"
          @click="drawer = !drawer" />
        <q-avatar square size="32px" class="q-ml-sm q-mr-xs">
          <q-icon name="inventory_2" size="28px" aria-hidden="true" />
        </q-avatar>
        <q-toolbar-title class="text-weight-bold">Inventory System</q-toolbar-title>
        <q-space />
        <q-chip
          :color="authStore.isAdmin ? 'amber-8' : 'green-7'"
          text-color="white"
          :icon="authStore.isAdmin ? 'admin_panel_settings' : 'person_outline'"
          :label="authStore.user?.role"
          class="q-mr-sm"
          :aria-label="`User role: ${authStore.user?.role}`"
        />
        <span class="q-mr-md gt-sm text-body2" aria-label="User name">
          {{ authStore.user?.name }}
        </span>
        <q-btn flat round dense icon="logout"
          aria-label="Logout from application"
          @click="logout">
          <q-tooltip>Logout</q-tooltip>
        </q-btn>
      </q-toolbar>
    </q-header>

    <q-drawer v-model="drawer" show-if-above :width="240" bordered class="bg-grey-1"
      aria-label="Main navigation">
      <nav class="q-pa-md q-pt-lg" aria-label="Site navigation">
        <div class="text-overline text-weight-bold text-primary q-mb-md">NAVIGATION</div>
        <q-list separator>
          <q-item
            v-for="link in visibleLinks"
            :key="link.to"
            :to="link.to"
            exact
            clickable
            active-class="bg-blue-1 text-primary"
            class="rounded-borders q-mb-xs"
            :aria-label="link.label"
          >
            <q-item-section avatar>
              <q-icon :name="link.icon" aria-hidden="true" />
            </q-item-section>
            <q-item-section>
              <q-item-label class="text-weight-medium">{{ link.label }}</q-item-label>
              <q-item-label caption>{{ link.caption }}</q-item-label>
            </q-item-section>
          </q-item>
        </q-list>
      </nav>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from 'src/stores/auth'
import { useQuasar } from 'quasar'

const authStore = useAuthStore()
const router    = useRouter()
const $q        = useQuasar()
const drawer    = ref(false)

const links = [
  { label: 'Companies', caption: 'View & manage companies', icon: 'business',  to: '/companies', adminOnly: false },
  { label: 'Products',  caption: 'Product catalogue',       icon: 'inventory', to: '/products',  adminOnly: true  },
  { label: 'Inventory', caption: 'Stock management',        icon: 'warehouse', to: '/inventory', adminOnly: true  },
]
const visibleLinks = computed(() => links.filter(l => !l.adminOnly || authStore.isAdmin))

function logout() {
  $q.dialog({ title: 'Logout', message: 'Are you sure?', cancel: true })
    .onOk(() => { authStore.logout(); router.push('/login') })
}
</script>
