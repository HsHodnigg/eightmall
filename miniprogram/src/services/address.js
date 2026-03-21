"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.fetchAddresses = fetchAddresses;
exports.fetchDefaultAddress = fetchDefaultAddress;
exports.fetchAddressDetail = fetchAddressDetail;
exports.createAddress = createAddress;
exports.updateAddress = updateAddress;
exports.deleteAddress = deleteAddress;
const request_1 = require("../utils/request");
function fetchAddresses() {
    return (0, request_1.request)({
        url: "/api/app/addresses",
        method: "GET",
    });
}
function fetchDefaultAddress() {
    return (0, request_1.request)({
        url: "/api/app/addresses/default",
        method: "GET",
    });
}
function fetchAddressDetail(id) {
    return (0, request_1.request)({
        url: `/api/app/addresses/${id}`,
        method: "GET",
    });
}
function createAddress(payload) {
    return (0, request_1.request)({
        url: "/api/app/addresses",
        method: "POST",
        data: payload,
    });
}
function updateAddress(id, payload) {
    return (0, request_1.request)({
        url: `/api/app/addresses/${id}`,
        method: "PUT",
        data: payload,
    });
}
function deleteAddress(id) {
    return (0, request_1.request)({
        url: `/api/app/addresses/${id}`,
        method: "DELETE",
    });
}
