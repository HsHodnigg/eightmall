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
