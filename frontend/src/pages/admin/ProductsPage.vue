<template>
  <q-page class="page-container">
    <div class="row items-center q-mb-lg">
      <div class="col">
        <div class="text-h5 text-weight-bold text-grey-9">
          <q-icon name="inventory" color="primary" class="q-mr-sm" />Products
        </div>
        <div class="text-caption text-grey-6">Manage product catalogue by company</div>
      </div>
      <div class="col-auto">
        <q-btn color="primary" icon="add" label="New Product" rounded unelevated @click="openDialog()" />
      </div>
    </div>

    <!-- Filters -->
    <q-card flat bordered class="q-mb-md">
      <q-card-section>
        <div class="row q-gutter-md">
          <div class="col-12 col-md-5">
            <q-input v-model="search" placeholder="Search products…" dense outlined clearable
              debounce="400" @update:model-value="loadData(true)">
              <template #prepend><q-icon name="search" /></template>
            </q-input>
          </div>
          <div class="col-12 col-md-4">
            <q-select v-model="filterCompany" :options="companyOptions" label="Filter by company"
              dense outlined clearable emit-value map-options
              @update:model-value="loadData(true)" />
          </div>
        </div>
      </q-card-section>
    </q-card>

    <q-card flat bordered>
      <q-table :rows="rows" :columns="columns" row-key="id" :loading="loading"
        v-model:pagination="pagination" @request="onRequest" flat
        :rows-per-page-options="[10,20,50]">
        <template #body-cell-priceCop="props">
          <q-td :props="props">{{ formatCurrency(props.row.priceCop, 'COP') }}</q-td>
        </template>
        <template #body-cell-priceUsd="props">
          <q-td :props="props">{{ props.row.priceUsd ? formatCurrency(props.row.priceUsd, 'USD') : '-' }}</q-td>
        </template>
        <template #body-cell-active="props">
          <q-td :props="props">
            <q-badge :color="props.row.active ? 'green' : 'red'"
              :label="props.row.active ? 'Active' : 'Inactive'" />
          </q-td>
        </template>
        <template #body-cell-actions="props">
          <q-td :props="props">
            <q-btn flat round dense icon="edit" color="orange" size="sm"
              :aria-label="`Edit ${props.row.name || props.row.productName}`" @click="openDialog(props.row)">
              <q-tooltip>Edit</q-tooltip>
            </q-btn>
            <q-btn flat round dense icon="delete" color="red" size="sm"
                :aria-label="`Delete ${props.row.name || props.row.productName}`"
                @click="confirmDelete(props.row)">
              <q-tooltip>Delete</q-tooltip>
            </q-btn>
          </q-td>
        </template>
      </q-table>
    </q-card>

    <!-- Dialog -->
    <q-dialog v-model="dialog" persistent>
      <q-card style="min-width: 560px; border-radius: 16px; max-width: 90vw">
        <q-card-section class="bg-primary text-white" style="border-radius: 16px 16px 0 0">
          <div class="text-h6">{{ editing ? 'Edit Product' : 'New Product' }}</div>
        </q-card-section>
        <q-card-section class="q-pt-lg">
          <q-form @submit="saveProduct" class="q-gutter-md">
            <div class="row q-gutter-md">
              <q-input class="col" v-model="form.code" label="Code *" outlined :disable="editing"
                :rules="[v => !!v || 'Code required']" />
              <q-input class="col" v-model="form.name" label="Product Name *" outlined
                :rules="[v => !!v || 'Name required']" />
            </div>
            <q-input v-model="form.characteristics" label="Characteristics" outlined type="textarea" rows="3" />
            <div class="row q-gutter-md">
              <q-input class="col" v-model.number="form.priceCop" label="Price COP *" outlined type="number"
                :rules="[v => v > 0 || 'Price must be > 0']" prefix="$" />
              <q-input class="col" v-model.number="form.priceUsd" label="Price USD" outlined type="number" prefix="$" />
            </div>
            <div class="row q-gutter-md">
              <q-input class="col" v-model.number="form.priceEur" label="Price EUR" outlined type="number" prefix="€" />
              <q-input class="col" v-model.number="form.priceGbp" label="Price GBP" outlined type="number" prefix="£" />
            </div>
            <q-select v-model="form.companyNit" :options="companyOptions" label="Company *" outlined
              emit-value map-options :rules="[v => !!v || 'Company required']" />
            <q-select v-model="form.categoryIds" :options="categoryOptions" label="Categories" outlined
              multiple emit-value map-options />

            <div class="row justify-end q-gutter-sm">
              <q-btn flat label="Cancel" v-close-popup />
              <q-btn type="submit" color="primary" :label="editing ? 'Update' : 'Create'"
                :loading="saving" unelevated rounded />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { productService, companyService, categoryService } from 'src/services'
import type { Product } from 'src/types'

const $q = useQuasar()
const rows = ref<Product[]>([])
const loading = ref(false); const saving = ref(false); const dialog = ref(false); const editing = ref(false)
const search = ref(''); const filterCompany = ref<string | null>(null)
const pagination = ref({ page: 1, rowsPerPage: 10, rowsNumber: 0 })
const companyOptions = ref<{ label: string; value: string }[]>([])
const categoryOptions = ref<{ label: string; value: number }[]>([])

const form = reactive({
  id: 0, code: '', name: '', characteristics: '',
  priceCop: 0, priceUsd: null as number | null, priceEur: null as number | null, priceGbp: null as number | null,
  companyNit: '', categoryIds: [] as number[],
})

const columns = [
  { name: 'code', label: 'Code', field: 'code', align: 'left' as const, sortable: true },
  { name: 'name', label: 'Name', field: 'name', align: 'left' as const, sortable: true },
  { name: 'companyName', label: 'Company', field: 'companyName', align: 'left' as const },
  { name: 'priceCop', label: 'COP', field: 'priceCop', align: 'right' as const },
  { name: 'priceUsd', label: 'USD', field: 'priceUsd', align: 'right' as const },
  { name: 'active', label: 'Status', field: 'active', align: 'center' as const },
  { name: 'actions', label: 'Actions', field: 'actions', align: 'center' as const },
]

async function loadData(reset = false) {
  if (reset) pagination.value.page = 1
  loading.value = true
  try {
    const params: any = { page: pagination.value.page - 1, size: pagination.value.rowsPerPage }
    if (search.value) params.search = search.value
    const response = filterCompany.value
      ? await productService.getByCompany(filterCompany.value, params)
      : await productService.getAll(params)
    rows.value = response.data.data.content
    pagination.value.rowsNumber = response.data.data.totalElements
  } finally { loading.value = false }
}

function onRequest(props: any) { pagination.value = props.pagination; loadData() }

function formatCurrency(val: number, currency: string) {
  return new Intl.NumberFormat('es-CO', { style: 'currency', currency, minimumFractionDigits: 0 }).format(val)
}

function openDialog(product?: Product) {
  editing.value = !!product
  if (product) {
    Object.assign(form, {
      id: product.id, code: product.code, name: product.name,
      characteristics: product.characteristics || '',
      priceCop: product.priceCop, priceUsd: product.priceUsd ?? null,
      priceEur: product.priceEur ?? null, priceGbp: product.priceGbp ?? null,
      companyNit: product.companyNit, categoryIds: product.categories?.map(c => c.id) ?? [],
    })
  } else {
    Object.assign(form, { id: 0, code: '', name: '', characteristics: '', priceCop: 0, priceUsd: null, priceEur: null, priceGbp: null, companyNit: '', categoryIds: [] })
  }
  dialog.value = true
}

async function saveProduct() {
  saving.value = true
  try {
    const payload = { code: form.code, name: form.name, characteristics: form.characteristics, priceCop: form.priceCop, priceUsd: form.priceUsd ?? undefined, priceEur: form.priceEur ?? undefined, priceGbp: form.priceGbp ?? undefined, companyNit: form.companyNit, categoryIds: form.categoryIds }
    if (editing.value) { await productService.update(form.id, payload) }
    else { await productService.create(payload) }
    $q.notify({ type: 'positive', message: `Product ${editing.value ? 'updated' : 'created'}!` })
    dialog.value = false; loadData()
  } catch (e: any) {
    $q.notify({ type: 'negative', message: e?.response?.data?.message || 'Error saving product' })
  } finally { saving.value = false }
}

function confirmDelete(product: Product) {
  $q.dialog({ title: 'Delete Product', message: `Delete <b>${product.name}</b>?`, html: true, cancel: true })
    .onOk(async () => {
      try { await productService.delete(product.id); $q.notify({ type: 'positive', message: 'Product deleted.' }); loadData() }
      catch { $q.notify({ type: 'negative', message: 'Could not delete product.' }) }
    })
}

onMounted(async () => {
  const [comp, cats] = await Promise.all([companyService.getAll({ size: 100 }), categoryService.getAll()])
  companyOptions.value = comp.data.data.content.map(c => ({ label: c.name, value: c.nit }))
  categoryOptions.value = cats.data.data.map(c => ({ label: c.name, value: c.id }))
  loadData()
})
</script>
