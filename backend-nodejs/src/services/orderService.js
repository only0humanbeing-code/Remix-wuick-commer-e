import { buildCartSummary } from "./cartService.js";

export function placeOrderFromState(state, { addressId, slotId, paymentMethodLabel, useWallet = false, buyNowItem = null }) {
  const address = state.addresses.find((a) => a.id === addressId) || state.addresses.find((a) => a.isDefault) || state.addresses[0];
  if (!address) {
    const err = new Error("A delivery address is required to place an order.");
    err.status = 400;
    throw err;
  }

  const slot = state.deliverySlots.find((s) => s.id === slotId && s.isEnabled) || state.deliverySlots.find((s) => s.isEnabled);
  if (!slot) {
    const err = new Error("No active delivery slot selected.");
    err.status = 400;
    throw err;
  }

  const sourceCart = buyNowItem ? [buyNowItem] : state.cartItems;
  const summary = buildCartSummary(sourceCart, state.products, state.storeConfig);
  if (summary.items.length === 0) {
    const err = new Error("Cart is empty.");
    err.status = 400;
    throw err;
  }

  for (const line of summary.items) {
    if (line.variant.stock < line.quantity) {
      const err = new Error(`Insufficient stock for ${line.product.name} (${line.variant.label}).`);
      err.status = 409;
      throw err;
    }
  }

  const totalDeliveryFee = Number((summary.deliveryFee + Number(slot.fee || 0)).toFixed(2));
  const grandTotal = Number((summary.itemTotal + totalDeliveryFee).toFixed(2));

  let walletDeducted = 0;
  if (useWallet || paymentMethodLabel === "QuickKart Wallet") {
    if (state.userProfile.walletBalance < grandTotal && paymentMethodLabel === "QuickKart Wallet") {
      const err = new Error("Insufficient QuickKart Wallet balance.");
      err.status = 400;
      throw err;
    }
    walletDeducted = Math.min(state.userProfile.walletBalance, grandTotal);
    state.userProfile.walletBalance = Number((state.userProfile.walletBalance - walletDeducted).toFixed(2));
  }

  for (const line of summary.items) {
    line.variant.stock = Math.max(0, line.variant.stock - line.quantity);
  }

  const order = {
    id: `QK-${Math.floor(10000 + Math.random() * 90000)}`,
    createdAtMillis: Date.now(),
    status: "PLACED",
    addressSnapshot: `${address.houseFlat}, ${address.streetArea}, ${address.city} - ${address.pincode}`,
    deliverySlotLabel: `${slot.label} (${slot.timeRange})`,
    paymentMethodLabel: paymentMethodLabel || "Cash on Delivery",
    paymentRef: `PAY_${Date.now()}`,
    items: summary.items.map((line) => ({
      productId: line.product.id,
      productName: line.product.name,
      variantId: line.variant.id,
      variantLabel: line.variant.label,
      mrp: line.variant.mrp,
      unitPrice: line.variant.sellingPrice,
      quantity: line.quantity,
      imageKey: line.product.imageKey,
      colorHex: line.product.colorHex
    })),
    itemTotal: summary.itemTotal,
    deliveryFee: totalDeliveryFee,
    totalSavings: summary.itemSavings,
    grandTotal,
    walletDeducted
  };

  state.orders.unshift(order);
  if (!buyNowItem) {
    state.cartItems = [];
  }

  return order;
}
