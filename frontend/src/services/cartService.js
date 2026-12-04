import api from './api';

export const cartService = {
  async getCart() {
    const { data } = await api.get('/cart');
    return data;
  },
  async addItem(productId, quantity = 1) {
    const { data } = await api.post('/cart/items', { productId, quantity });
    return data;
  },
  async updateQuantity(productId, quantity) {
    const { data } = await api.patch(`/cart/items/${productId}`, { quantity });
    return data;
  },
  async removeItem(productId) {
    const { data } = await api.delete(`/cart/items/${productId}`);
    return data;
  }
};
