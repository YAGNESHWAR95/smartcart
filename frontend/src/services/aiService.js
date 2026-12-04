import api from './api';

export const aiService = {
  async askAssistant(message) {
    const { data } = await api.post('/ai/assistant', { message });
    return data;
  }
};
