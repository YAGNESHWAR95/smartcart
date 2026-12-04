import api from './api';

export const orderService = {
  async checkout(payload) {
    const { data } = await api.post('/orders/checkout', payload);
    return data;
  },
  async getMyOrders() {
    const { data } = await api.get('/orders/my');
    return data;
  },
  async getOrderById(id) {
    const { data } = await api.get(`/orders/${id}`);
    return data;
  }
};
