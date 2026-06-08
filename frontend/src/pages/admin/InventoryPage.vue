<template>
  <q-page class="page-container">
    <div class="row items-center q-mb-lg">
      <div class="col">
        <div class="text-h5 text-weight-bold text-grey-9">
          <q-icon name="warehouse" color="primary" class="q-mr-sm" />Inventory
        </div>
        <div class="text-caption text-grey-6">Stock management by company</div>
      </div>
    </div>

    <!-- Company selector + actions -->
    <q-card flat bordered class="q-mb-md">
      <q-card-section>
        <div class="row q-gutter-md items-center">
          <div class="col-12 col-md-5">
            <q-select v-model="selectedCompany" :options="companyOptions" label="Select Company *"
              outlined emit-value map-options @update:model-value="loadInventory(true)" />
          </div>
          <div class="col-auto" v-if="selectedCompany">
            <q-btn color="primary" icon="add" label="Add to Inventory" aria-label="Add product to inventory" rounded unelevated
              class="q-mr-sm" @click="openDialog()" />
            <q-btn color="green-7" icon="picture_as_pdf" label="Download PDF" aria-label="Download inventory PDF" rounded unelevated
              class="q-mr-sm" @click="downloadPdf" :loading="pdfLoading" />
            <q-btn color="orange-7" icon="email" label="Send PDF" aria-label="Send inventory PDF by email" rounded unelevated
              @click="emailDialog = true" />
          </div>
        </div>
      </q-card-section>
    </q-card>

    <!-- Summary cards -->
    <div class="row q-gutter-md q-mb-md" v-if="selectedCompany && rows.length">
      <q-card flat bordered class="col-auto">
        <q-card-section class="q-pa-md">
          <div class="text-caption text-grey-6">Total Items</div>
          <div class="text-h5 text-weight-bold text-primary">{{ pagination.rowsNumber }}</div>
        </q-card-section>
      </q-card>
      <q-card flat bordered class="col-auto">
        <q-card-section class="q-pa-md">
          <div class="text-caption text-grey-6">Low Stock Alerts</div>
          <div class="text-h5 text-weight-bold text-red">{{ lowStockCount }}</div>
        </q-card-section>
      </q-card>
    </div>

    <!-- Inventory table -->
    <q-card flat bordered v-if="selectedCompany">
      <q-table :rows="rows" :columns="columns" row-key="id" :loading="loading"
        v-model:pagination="pagination" @request="onRequest" flat
        :rows-per-page-options="[10,20,50]">
        <template #body-cell-quantity="props">
          <q-td :props="props">
            <span :class="props.row.lowStock ? 'text-red text-weight-bold' : ''">
              {{ props.row.quantity }}
              <q-icon v-if="props.row.lowStock" name="warning" color="red" size="xs" class="q-ml-xs">
                <q-tooltip>Low stock!</q-tooltip>
              </q-icon>
            </span>
          </q-td>
        </template>
        <template #body-cell-productPriceCop="props">
          <q-td :props="props">{{ formatCurrency(props.row.productPriceCop) }}</q-td>
        </template>
        <template #body-cell-actions="props">
          <q-td :props="props">
            <q-btn flat round dense icon="edit" color="orange" size="sm"
              :aria-label="`Edit ${props.row.name || props.row.productName}`" @click="openDialog(props.row)">
              <q-tooltip>Edit quantity</q-tooltip>
            </q-btn>
            <q-btn flat round dense icon="delete" color="red" size="sm"
                :aria-label="`Delete ${props.row.name || props.row.productName}`"
                @click="confirmDelete(props.row)">
              <q-tooltip>Remove</q-tooltip>
            </q-btn>
          </q-td>
        </template>
      </q-table>
    </q-card>

    <div v-else class="text-center text-grey-5 q-mt-xl">
      <q-icon name="warehouse" size="80px" />
      <div class="text-h6 q-mt-md">Select a company to view inventory</div>
    </div>

    <!-- Add/Edit Dialog -->
    <q-dialog v-model="dialog" persistent>
      <q-card style="min-width: 420px; border-radius: 16px">
        <q-card-section class="bg-primary text-white" style="border-radius: 16px 16px 0 0">
          <div class="text-h6">{{ editingItem ? 'Update Stock' : 'Add to Inventory' }}</div>
        </q-card-section>
        <q-card-section class="q-pt-lg">
          <q-form @submit="saveInventory" class="q-gutter-md">
            <q-select v-if="!editingItem" v-model="form.productId" :options="productOptions"
              label="Product *" outlined emit-value map-options
              :rules="[v => !!v || 'Product required']" />
            <div v-else class="text-subtitle2 text-grey-7 q-mb-sm">
              Product: <b>{{ editingItem.productName }}</b>
            </div>
            <q-input v-model.number="form.quantity" label="Quantity *" outlined type="number"
              :rules="[v => v >= 0 || 'Must be >= 0']" />
            <q-input v-model.number="form.minStock" label="Min Stock Alert" outlined type="number"
              :rules="[v => v >= 0 || 'Must be >= 0']" hint="Alert when stock falls below this" />
            <div class="row justify-end q-gutter-sm">
              <q-btn flat label="Cancel" v-close-popup />
              <q-btn type="submit" color="primary" :label="editingItem ? 'Update' : 'Add'"
                :loading="saving" unelevated rounded />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Email Dialog -->
    <q-dialog v-model="emailDialog" persistent>
      <q-card style="min-width: 440px; border-radius: 16px">
        <q-card-section class="bg-orange-7 text-white" style="border-radius: 16px 16px 0 0">
          <div class="text-h6"><q-icon name="email" class="q-mr-sm" />Send Inventory PDF</div>
        </q-card-section>
        <q-card-section class="q-pt-lg">
          <q-form @submit="sendEmail" class="q-gutter-md">
            <q-input v-model="emailForm.to" label="Recipient Email *" outlined type="email"
              :rules="[v => !!v || 'Required', v => /.+@.+/.test(v) || 'Invalid email']" />
            <q-input v-model="emailForm.subject" label="Subject *" outlined
              :rules="[v => !!v || 'Subject required']" />
            <q-input v-model="emailForm.body" label="Message (optional)" outlined type="textarea" rows="3" />
            <div class="row justify-end q-gutter-sm">
              <q-btn flat label="Cancel" v-close-popup />
              <q-btn type="submit" color="orange-7" label="Send PDF" :loading="emailSending"
                unelevated rounded icon="send" />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { inventoryService, companyService, productService } from 'src/services'
import type { InventoryItem } from 'src/types'

const $q = useQuasar()
const rows = ref<InventoryItem[]>([])
const loading = ref(false); const saving = ref(false); const pdfLoading = ref(false); const emailSending = ref(false)
const dialog = ref(false); const emailDialog = ref(false)
const selectedCompany = ref<string | null>(null)
const editingItem = ref<InventoryItem | null>(null)
const companyOptions = ref<{ label: string; value: string }[]>([])
const productOptions = ref<{ label: string; value: number }[]>([])
const pagination = ref({ page: 1, rowsPerPage: 10, rowsNumber: 0 })

const form = reactive({ productId: null as number | null, quantity: 0, minStock: 0 })
const emailForm = reactive({ to: '', subject: 'Inventory Report', body: '' })
const lowStockCount = computed(() => rows.value.filter(r => r.lowStock).length)

const columns = [
  { name: 'productCode', label: 'Code', field: 'productCode', align: 'left' as const },
  { name: 'productName', label: 'Product', field: 'productName', align: 'left' as const },
  { name: 'quantity', label: 'Stock', field: 'quantity', align: 'center' as const },
  { name: 'minStock', label: 'Min Stock', field: 'minStock', align: 'center' as const },
  { name: 'productPriceCop', label: 'Price COP', field: 'productPriceCop', align: 'right' as const },
  { name: 'actions', label: 'Actions', field: 'actions', align: 'center' as const },
]

async function loadInventory(reset = false) {
  if (!selectedCompany.value) return
  if (reset) pagination.value.page = 1
  loading.value = true
  try {
    const { data } = await inventoryService.getByCompany(selectedCompany.value, {
      page: pagination.value.page - 1, size: pagination.value.rowsPerPage,
    })
    rows.value = data.data.content
    pagination.value.rowsNumber = data.data.totalElements
  } finally { loading.value = false }
}

function onRequest(props: any) { pagination.value = props.pagination; loadInventory() }
function formatCurrency(val: number) {
  return new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', minimumFractionDigits: 0 }).format(val)
}

function openDialog(item?: InventoryItem) {
  editingItem.value = item ?? null
  if (item) { form.quantity = item.quantity; form.minStock = item.minStock }
  else { form.productId = null; form.quantity = 0; form.minStock = 0 }
  dialog.value = true
}

async function saveInventory() {
  if (!selectedCompany.value) return
  saving.value = true
  try {
    if (editingItem.value) {
      await inventoryService.update(editingItem.value.id, { productId: editingItem.value.productId, companyNit: selectedCompany.value, quantity: form.quantity, minStock: form.minStock })
      $q.notify({ type: 'positive', message: 'Stock updated!' })
    } else {
      await inventoryService.save({ productId: form.productId!, companyNit: selectedCompany.value, quantity: form.quantity, minStock: form.minStock })
      $q.notify({ type: 'positive', message: 'Product added to inventory!' })
    }
    dialog.value = false; loadInventory()
  } catch (e: any) {
    $q.notify({ type: 'negative', message: e?.response?.data?.message || 'Error saving inventory' })
  } finally { saving.value = false }
}

function confirmDelete(item: InventoryItem) {
  $q.dialog({ title: 'Remove from Inventory', message: `Remove <b>${item.productName}</b>?`, html: true, cancel: true })
    .onOk(async () => {
      try { await inventoryService.delete(item.id); $q.notify({ type: 'positive', message: 'Removed.' }); loadInventory() }
      catch { $q.notify({ type: 'negative', message: 'Error removing item.' }) }
    })
}

async function downloadPdf() {
  if (!selectedCompany.value) return
  pdfLoading.value = true
  try {
    const { data } = await inventoryService.downloadPdf(selectedCompany.value)
    const url = window.URL.createObjectURL(new Blob([data], { type: 'application/pdf' }))
    const link = document.createElement('a'); link.href = url
    link.download = `inventory_${selectedCompany.value}.pdf`; link.click()
    window.URL.revokeObjectURL(url)
    $q.notify({ type: 'positive', message: 'PDF downloaded!' })
  } catch { $q.notify({ type: 'negative', message: 'Error generating PDF.' }) }
  finally { pdfLoading.value = false }
}

async function sendEmail() {
  if (!selectedCompany.value) return
  emailSending.value = true
  try {
    await inventoryService.sendEmail(selectedCompany.value, { ...emailForm, companyNit: selectedCompany.value })
    $q.notify({ type: 'positive', message: `PDF sent to ${emailForm.to}!` })
    emailDialog.value = false
  } catch (e: any) {
    $q.notify({ type: 'negative', message: e?.response?.data?.message || 'Error sending email.' })
  } finally { emailSending.value = false }
}

onMounted(async () => {
  const comp = await companyService.getAll({ size: 100 })
  companyOptions.value = comp.data.data.content.map(c => ({ label: c.name, value: c.nit }))
})

// Load product options when company changes
async function loadProducts() {
  if (!selectedCompany.value) return
  const { data } = await productService.getByCompany(selectedCompany.value, { size: 200 })
  productOptions.value = data.data.content.map(p => ({ label: `${p.code} – ${p.name}`, value: p.id }))
}
</script>
