import api from './api';

export interface SendSmsRequest {
  phone: string;
  message: string;
}

export const sendSms = async (notification: SendSmsRequest) => {
  const response = await api.post('/notifications/sms', notification);
  return response.data;
};
