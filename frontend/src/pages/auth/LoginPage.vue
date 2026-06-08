<template>
  <q-layout view="hHh lpr fFf">
    <q-page-container>
      <q-page
        class="flex flex-center"
        style="background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%); min-height: 100vh"
      >
        <q-card style="width: 420px; max-width: 95vw; border-radius: 20px" class="q-pa-lg shadow-10">
          <!-- Header -->
          <q-card-section class="text-center q-pb-sm">
            <q-icon name="inventory_2" size="56px" color="primary" />
            <div class="text-h5 text-weight-bold text-primary q-mt-sm">Inventory System</div>
            <div class="text-caption text-grey-6 q-mt-xs">Sign in to your account</div>
          </q-card-section>

          <!-- Form -->
          <q-card-section>
            <q-form @submit="handleLogin" class="q-gutter-md">
              <q-input
                v-model="form.email"
                label="Email address"
                type="email"
                outlined
                :rules="[v => !!v || 'Email is required', v => /.+@.+/.test(v) || 'Invalid email']"
              >
                <template #prepend><q-icon name="email" /></template>
              </q-input>

              <q-input
                v-model="form.password"
                label="Password"
                :type="showPwd ? 'text' : 'password'"
                outlined
                :rules="[v => !!v || 'Password is required']"
              >
                <template #prepend><q-icon name="lock" /></template>
                <template #append>
                  <q-icon
                    :name="showPwd ? 'visibility_off' : 'visibility'"
                    class="cursor-pointer"
                    @click="showPwd = !showPwd"
                  />
                </template>
              </q-input>

              <q-btn
                type="submit"
                label="Sign In"
                color="primary"
                class="full-width q-mt-md"
                size="lg"
                :loading="loading"
                rounded
                unelevated
              />
            </q-form>
          </q-card-section>

          <!-- Hint -->
          <q-card-section class="q-pt-none">
            <div class="text-caption text-grey-6 text-center">
              <q-icon name="info" size="xs" class="q-mr-xs" />
              Admin: admin@inventory.com | Externos: user1@inventory.com / user2@inventory.com
            </div>
          </q-card-section>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useAuthStore } from 'src/stores/auth'

const router = useRouter()
const $q = useQuasar()
const authStore = useAuthStore()

const form = reactive({ email: '', password: '' })
const showPwd = ref(false)
const loading = ref(false)

async function handleLogin() {
  loading.value = true
  try {
    await authStore.login({ email: form.email, password: form.password })
    $q.notify({ type: 'positive', message: `Welcome, ${authStore.user?.name}!`, icon: 'check_circle' })
    await router.push('/companies')
  } catch (e: any) {
    const msg = e?.response?.data?.message || 'Invalid credentials. Please try again.'
    $q.notify({ type: 'negative', message: msg, icon: 'error' })
  } finally {
    loading.value = false
  }
}
</script>
