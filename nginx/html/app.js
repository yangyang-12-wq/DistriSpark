const state = {
    selectedProductId: 1
};

async function requestJson(url, options = {}) {
    const response = await fetch(url, options);
    const data = await response.json();
    if (!response.ok || data.code !== 0) {
        throw new Error(data.message || '请求失败');
    }
    return data.data;
}

function formatPrice(value) {
    return `¥${Number(value).toFixed(2)}`;
}

function renderProducts(products) {
    const container = document.getElementById('productList');
    if (!products.length) {
        container.innerHTML = '<div class="empty-state">暂无商品数据。</div>';
        return;
    }

    container.innerHTML = products.map((product) => `
        <article class="product-card ${product.productId === state.selectedProductId ? 'active' : ''}" data-id="${product.productId}">
            <h3>${product.productName}</h3>
            <div class="muted">${product.description}</div>
            <div class="tag">原价 ${formatPrice(product.price)} / 秒杀价 ${formatPrice(product.seckillPrice)}</div>
        </article>
    `).join('');

    container.querySelectorAll('.product-card').forEach((card) => {
        card.addEventListener('click', () => {
            state.selectedProductId = Number(card.dataset.id);
            renderProducts(products);
        });
    });
}

function renderDetail(detail) {
    const container = document.getElementById('productDetail');
    container.innerHTML = `
        <h3>${detail.productName}</h3>
        <p class="muted">${detail.description}</p>
        <div class="detail-grid">
            <div class="detail-item"><strong>商品 ID</strong>${detail.productId}</div>
            <div class="detail-item"><strong>原价</strong>${formatPrice(detail.price)}</div>
            <div class="detail-item"><strong>秒杀价</strong>${formatPrice(detail.seckillPrice)}</div>
            <div class="detail-item"><strong>服务实例</strong>${detail.servedBy}</div>
            <div class="detail-item"><strong>是否命中缓存</strong>${detail.fromCache ? '是' : '否'}</div>
            <div class="detail-item"><strong>活动 ID</strong>${detail.activityId ?? '-'}</div>
        </div>
    `;
}

function renderInstanceStats(stats) {
    const container = document.getElementById('instanceStats');
    container.innerHTML = stats.map((item) => `
        <div class="detail-item">
            <strong>${item.instanceId}</strong>
            商品详情请求数：${item.productDetailRequestCount}<br>
            商品列表请求数：${item.productListRequestCount}
        </div>
    `).join('');
}

async function loadProducts() {
    const products = await requestJson('/api/products');
    if (!products.some((item) => item.productId === state.selectedProductId) && products.length) {
        state.selectedProductId = products[0].productId;
    }
    renderProducts(products);
}

async function loadProductDetail() {
    const detail = await requestJson(`/api/products/${state.selectedProductId}`);
    renderDetail(detail);
}

async function clearProductCache() {
    await requestJson(`/api/products/cache/${state.selectedProductId}`, { method: 'DELETE' });
    document.getElementById('productDetail').innerHTML = '<div class="empty-state">缓存已清理，请重新读取详情观察是否回源。</div>';
}

async function loadInstanceStats() {
    const direct1 = await requestJson('/instance-1/api/products/stats/instance');
    const direct2 = await requestJson('/instance-2/api/products/stats/instance');
    renderInstanceStats([direct1, direct2]);
}

document.getElementById('refreshProducts').addEventListener('click', loadProducts);
document.getElementById('loadDetail').addEventListener('click', loadProductDetail);
document.getElementById('clearCache').addEventListener('click', clearProductCache);
document.getElementById('loadStats').addEventListener('click', loadInstanceStats);

loadProducts().catch((error) => {
    document.getElementById('productList').innerHTML = `<div class="empty-state">${error.message}</div>`;
});
