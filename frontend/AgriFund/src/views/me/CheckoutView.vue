<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { cartApi, userApi, orderApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const items = ref([])
const addresses = ref([])
const addressId = ref('')
const remark = ref('')
const payType = ref(1)
const submitting = ref(false)
const ids = String(route.query.ids || '').split(',').filter(Boolean)

const total = computed(() => items.value.reduce((s, i) => s + Number(i.price || 0) * Number(i.quantity || 0), 0))

onMounted(async () => {
  try {
    const [cart, addrs] = await Promise.all([cartApi.list(), userApi.addresses()])
    items.value = (cart || []).filter((i) => ids.includes(i.id))
    addresses.value = addrs || []
    addressId.value = addresses.value.find((a) => a.isDefault === '1' || a.isDefault === 1)?.id || addresses.value[0]?.id || ''
  } catch (e) { toast(e.message || '结算信息加载失败', 'error') }
})

async function submit() {
  if (!items.value.length) return toast('没有可结算的商品', 'error')
  if (!addressId.value) return toast('请选择收货地址', 'error')
  submitting.value = true
  try {
    await orderApi.create({
      source: 'cart',
      items: items.value.map((i) => ({ goodsId: i.goodsId, quantity: Number(i.quantity), price: Number(i.price) })),
      addressId: addressId.value,
      remark: remark.value,
      payType: payType.value,
    })
    toast('订单创建成功', 'success')
    router.push('/me/orders')
  } catch (e) { toast(e.message || '下单失败', 'error') } finally { submitting.value = false }
}
</script>

<template>
  <div>
    <PageHead eyebrow="CHECKOUT" title="确认订单" desc="请选择收货地址并核对商品信息。" />
    <EmptyState v-if="!items.length" title="没有待结算商品" desc="请从购物车选择商品后结算。">
      <router-link class="ba-button ba-button--sm" to="/me/cart">返回购物车</router-link>
    </EmptyState>
    <template v-else>
      <div class="wb-section">
        <h3>收货地址</h3>
        <div v-if="!addresses.length" class="wb-empty__desc">暂无地址，请先<router-link to="/me/addresses" style="color:#226b8f;text-decoration:underline">新增收货地址</router-link>。</div>
        <div v-else class="wb-cards">
          <label v-for="a in addresses" :key="a.id" class="wb-article" :class="{ 'is-picked': addressId === a.id }" style="cursor:pointer">
            <span class="ba-check"><input v-model="addressId" type="radio" :value="a.id" name="address" /><span class="ba-check__box"></span>{{ a.receiver }} {{ a.phone }}</span>
            <p>{{ a.province }} {{ a.city }} {{ a.district }} {{ a.detail }}</p>
          </label>
        </div>
      </div>

      <div class="wb-section">
        <h3>商品清单</h3>
        <div class="wb-table-wrap">
          <table class="wb-table"><thead><tr><th>商品</th><th>单价</th><th>数量</th><th>小计</th></tr></thead>
            <tbody><tr v-for="i in items" :key="i.id"><td class="wb-table__strong">{{ i.title }}</td><td class="num">¥{{ i.price }}</td><td class="num">{{ i.quantity }}</td><td class="num">¥{{ (Number(i.price) * Number(i.quantity)).toFixed(2) }}</td></tr></tbody>
          </table>
        </div>
      </div>

      <div class="wb-section">
        <div class="wb-form">
          <label class="full">订单备注<textarea v-model="remark" class="ba-input" placeholder="选填，如送货时间要求" /></label>
          <label>支付方式<select v-model.number="payType" class="ba-input"><option :value="1">在线支付</option><option :value="2">货到付款</option></select></label>
        </div>
        <div style="display:flex;align-items:center;justify-content:space-between;gap:16px;margin-top:20px;flex-wrap:wrap">
          <div>应付总额 <span class="wb-price">¥ {{ total.toFixed(2) }}</span></div>
          <button class="ba-button ba-button--accent" type="button" :disabled="submitting" @click="submit">{{ submitting ? '提交中…' : '提交订单' }}</button>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.wb-article.is-picked {
  border-color: var(--ba-cyan);
  background: #f3fbff;
  box-shadow: inset 0 0 0 1px var(--ba-cyan);
}
</style>
