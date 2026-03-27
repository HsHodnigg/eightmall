# Demand Address Unification Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让定制需求页复用现有地址簿选择逻辑，移除手填联系人/电话/地区地址，并同步后台需求单详情的展示口径。

**Architecture:** 小程序侧复用 checkout 已有的“默认地址 + 选中地址缓存”模式，定制需求提交时继续展开为现有 `CustomDemandCreateRequest` 字段，不立即引入 `addressId`。后台保持接口兼容，只调整需求单详情的地址展示和空值处理。

**Tech Stack:** 微信原生小程序 TypeScript/CommonJS、React + Ant Design、Spring Boot 现有需求单接口、Node `--test` 作为轻量前端工具函数测试。

---

### Task 1: Lock Down Shared Address Mapping With A Failing Test

**Files:**
- Modify: `miniprogram/src/utils/address.ts`
- Modify: `miniprogram/src/utils/address.js`
- Create: `miniprogram/src/utils/address.test.cjs`

- [ ] **Step 1: Write the failing test**

```js
const test = require("node:test");
const assert = require("node:assert/strict");
const { buildDemandContactPayload, buildAddressSummary } = require("./address.js");

test("buildDemandContactPayload maps selected address to demand request fields", () => {
  const payload = buildDemandContactPayload({
    id: 11,
    receiverName: "张三",
    phone: "13800000000",
    province: "上海市",
    city: "上海市",
    district: "浦东新区",
    detailAddress: "花木路 88 号 2 幢 301",
    fullAddress: "上海市上海市浦东新区 花木路 88 号 2 幢 301",
    isDefault: true,
  });

  assert.deepEqual(payload, {
    contactName: "张三",
    contactPhone: "13800000000",
    province: "上海市",
    city: "上海市",
    district: "浦东新区",
    detailAddress: "花木路 88 号 2 幢 301",
  });
});

test("buildAddressSummary falls back safely when no address exists", () => {
  assert.deepEqual(buildAddressSummary(null), {
    contactLine: "",
    addressLine: "",
  });
});
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test miniprogram/src/utils/address.test.cjs`
Expected: FAIL because `buildDemandContactPayload` / `buildAddressSummary` do not exist yet

- [ ] **Step 3: Write minimal implementation**

```ts
export function buildDemandContactPayload(address: AddressItem) {
  return {
    contactName: address.receiverName,
    contactPhone: address.phone,
    province: address.province,
    city: address.city,
    district: address.district,
    detailAddress: address.detailAddress,
  };
}

export function buildAddressSummary(address?: AddressItem | null) {
  if (!address) {
    return { contactLine: "", addressLine: "" };
  }
  return {
    contactLine: `${address.receiverName} ${address.phone}`,
    addressLine: address.fullAddress,
  };
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `node --test miniprogram/src/utils/address.test.cjs`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add miniprogram/src/utils/address.ts miniprogram/src/utils/address.js miniprogram/src/utils/address.test.cjs
git commit -m "test: cover demand address mapping helpers"
```

### Task 2: Refactor Demand Form To Use Address Book

**Files:**
- Modify: `miniprogram/src/pages/demand-form/index.ts`
- Modify: `miniprogram/src/pages/demand-form/index.wxml`
- Modify: `miniprogram/src/pages/demand-form/index.js`
- Modify: `miniprogram/src/pages/demand-form/index.wxss` (only if layout needs it)
- Modify: `miniprogram/src/utils/address.ts`
- Modify: `miniprogram/src/types/demand.ts`

- [ ] **Step 1: Extend page state for selected address**

```ts
interface DemandFormPageData {
  selectedAddress: AddressItem | null;
  addressContactLine: string;
  addressLine: string;
}
```

- [ ] **Step 2: Reuse checkout address loading logic**

```ts
async loadSelectedAddress() {
  const selectedAddressId = getSelectedAddressId();
  if (selectedAddressId) {
    const addresses = await fetchAddresses();
    const selected = addresses.find((item) => item.id === selectedAddressId) || null;
    if (selected) return selected;
    clearSelectedAddressId();
  }
  return fetchDefaultAddress();
}
```

- [ ] **Step 3: Remove manual contact/address form fields from WXML and replace with one card**

```xml
<view class="address-card" bindtap="chooseAddress">
  <view wx:if="{{selectedAddress}}">
    <view class="strong-line">{{addressContactLine}}</view>
    <view class="summary-line">{{addressLine}}</view>
  </view>
  <view wx:else class="placeholder">请选择服务地址</view>
  <view class="address-link">切换地址</view>
</view>
```

- [ ] **Step 4: Submit demand from selected address instead of manual fields**

```ts
const addressPayload = buildDemandContactPayload(this.data.selectedAddress!);
const requestData: CustomDemandCreateRequest = {
  ...addressPayload,
  productId: this.data.productId || undefined,
};
```

- [ ] **Step 5: Gate submission on address existence**

```ts
if (!this.data.selectedAddress) {
  wx.showToast({ title: "请先选择服务地址", icon: "none" });
  return false;
}
```

- [ ] **Step 6: Run typecheck/build to verify mini-program compiles**

Run: `npm run typecheck`
Expected: PASS

Run: `npm run build`
Expected: PASS and `.js` companions updated

- [ ] **Step 7: Commit**

```bash
git add miniprogram/src/pages/demand-form miniprogram/src/utils/address.ts miniprogram/src/utils/address.js miniprogram/src/types/demand.ts miniprogram/src/types/demand.js
git commit -m "feat: use saved addresses in demand form"
```

### Task 3: Adapt Admin Demand Detail Display

**Files:**
- Modify: `admin-web/src/pages/demands/index.tsx`

- [ ] **Step 1: Replace split community/detail emphasis with service-address-first rendering**

```tsx
<Descriptions.Item label="服务地址" span={2}>
  {[currentDemand.province, currentDemand.city, currentDemand.district, currentDemand.detailAddress]
    .filter(Boolean)
    .join(" ")}
</Descriptions.Item>
```

- [ ] **Step 2: Only render legacy community field when historical data still has it**

```tsx
{currentDemand.communityName && (
  <Descriptions.Item label="历史小区字段" span={2}>
    {currentDemand.communityName}
  </Descriptions.Item>
)}
```

- [ ] **Step 3: Run admin build**

Run: `npm run build`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add admin-web/src/pages/demands/index.tsx
git commit -m "feat: align demand detail address display"
```

### Task 4: Sync Docs And Final Verification

**Files:**
- Modify: `docs/api-commercial-v2.md`
- Modify: `docs/requirements-commercial-v2.md`
- Modify: `docs/checklist-phase2-commercial-v2.md` (only if address behavior needs explicit acceptance notes)

- [ ] **Step 1: Update docs to state demand form now uses address book selection**

```md
- 定制需求页复用地址簿选择，不再手填联系人、电话和地区地址
- 需求单提交时联系人与地址字段来自所选地址
```

- [ ] **Step 2: Run final verification**

Run: `node scripts/validate-domain-contracts.mjs`
Expected: PASS

Run: `node --test miniprogram/src/utils/address.test.cjs`
Expected: PASS

Run: `cd miniprogram && npm run typecheck && npm run build`
Expected: PASS

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 3: Commit**

```bash
git add docs/api-commercial-v2.md docs/requirements-commercial-v2.md docs/checklist-phase2-commercial-v2.md miniprogram/src/utils/address.test.cjs
git commit -m "docs: sync demand address selection flow"
```
