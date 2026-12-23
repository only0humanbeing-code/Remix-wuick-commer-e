export function buildCartSummary(cartItems, products, storeConfig) {
  const productMap = new Map(products.map((p) => [p.id, p]));
  const items = [];

  for (const ci of cartItems) {
    const product = productMap.get(ci.productId);
    if (!product) continue;
    const variant = product.variants.find((v) => v.id === ci.variantId);
    if (!variant) continue;

    const lineMrpTotal = Number((variant.mrp * ci.quantity).toFixed(2));
    const lineSellingTotal = Number((variant.sellingPrice * ci.quantity).toFixed(2));
    const lineSavings = Number((Math.max(0, variant.mrp - variant.sellingPrice) * ci.quantity).toFixed(2));

    items.push({
      productId: product.id,
      variantId: variant.id,
      quantity: ci.quantity,
      product,
      variant,
      lineMrpTotal,
      lineSellingTotal,
      lineSavings
    });
  }

  const totalCount = items.reduce((sum, i) => sum + i.quantity, 0);
  const mrpTotal = Number(items.reduce((sum, i) => sum + i.lineMrpTotal, 0).toFixed(2));
  const itemTotal = Number(items.reduce((sum, i) => sum + i.lineSellingTotal, 0).toFixed(2));
  const itemSavings = Number(items.reduce((sum, i) => sum + i.lineSavings, 0).toFixed(2));
  const threshold = Number(storeConfig?.freeDeliveryThreshold ?? 199);
  const baseFee = Number(storeConfig?.baseDeliveryFee ?? 25);

  const deliveryFee =
    items.length === 0 ? 0 : itemTotal >= threshold ? 0 : baseFee;

  return {
    items,
    totalCount,
    mrpTotal,
    itemTotal,
    itemSavings,
    deliveryFee,
    freeDeliveryThreshold: threshold,
    amountForFreeDelivery: Number(Math.max(0, threshold - itemTotal).toFixed(2)),
    grandTotal: Number((itemTotal + deliveryFee).toFixed(2))
  };
}

export function setCartItemQuantity(state, { productId, variantId, quantity }) {
  const product = state.products.find((p) => p.id === productId);
  if (!product) {
    const err = new Error(`Product not found: ${productId}`);
    err.status = 404;
    throw err;
  }
  const variant = product.variants.find((v) => v.id === variantId);
  if (!variant) {
    const err = new Error(`Variant not found: ${variantId}`);
    err.status = 404;
    throw err;
  }

  const normalizedQty = Math.max(0, Math.min(Number(quantity || 0), variant.stock));
  const idx = state.cartItems.findIndex(
    (c) => c.productId === productId && c.variantId === variantId
  );

  if (normalizedQty === 0) {
    if (idx !== -1) state.cartItems.splice(idx, 1);
  } else if (idx !== -1) {
    state.cartItems[idx].quantity = normalizedQty;
  } else {
    state.cartItems.push({ productId, variantId, quantity: normalizedQty });
  }

  return buildCartSummary(state.cartItems, state.products, state.storeConfig);
}
