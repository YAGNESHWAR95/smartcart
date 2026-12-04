import api from './api';

export const productService = {
  async getProducts(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined)
    );
    const { data } = await api.get('/products', { params: cleanParams });
    return data;
  },
  async getFeaturedProducts() {
    const { data } = await api.get('/products/featured');
    return data;
  },
  async getLatestProducts() {
    const { data } = await api.get('/products/latest');
    return data;
  },
  async getProductById(id) {
    const { data } = await api.get(`/products/${id}`);
    return data;
  },
  async getCategories() {
    const { data } = await api.get('/categories');
    return data;
  }
};
