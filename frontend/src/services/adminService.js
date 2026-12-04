import api from './api';

export const adminService = {
  async getDashboard() {
    const { data } = await api.get('/admin/dashboard');
    return data;
  },
  async getCustomers() {
    const { data } = await api.get('/admin/customers');
    return data;
  },
  async getCategories() {
    const { data } = await api.get('/admin/categories');
    return data;
  },
  async createCategory(payload) {
    const { data } = await api.post('/admin/categories', payload);
    return data;
  },
  async updateCategory(id, payload) {
    const { data } = await api.put(`/admin/categories/${id}`, payload);
    return data;
  },
  async setCategoryStatus(id, active) {
    const { data } = await api.patch(`/admin/categories/${id}/status`, null, {
      params: { active }
    });
    return data;
  },
  async getProducts(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined)
    );
    const { data } = await api.get('/admin/products', { params: cleanParams });
    return data;
  },
  async getProductById(id) {
    const { data } = await api.get(`/admin/products/${id}`);
    return data;
  },
  async createProduct(payload) {
    const { data } = await api.post('/admin/products', payload);
    return data;
  },
  async updateProduct(id, payload) {
    const { data } = await api.put(`/admin/products/${id}`, payload);
    return data;
  },
  async updateStock(id, stockQuantity) {
    const { data } = await api.patch(`/admin/products/${id}/stock`, { stockQuantity });
    return data;
  },
  async setProductStatus(id, active) {
    const { data } = await api.patch(`/admin/products/${id}/status`, null, {
      params: { active }
    });
    return data;
  },
  async getOrders(page = 0, size = 20) {
    const { data } = await api.get('/admin/orders', { params: { page, size } });
    return data;
  },
  async getOrderById(id) {
    const { data } = await api.get(`/admin/orders/${id}`);
    return data;
  },
  async updateOrderStatus(id, status) {
    const { data } = await api.patch(`/admin/orders/${id}/status`, { status });
    return data;
  }
};
