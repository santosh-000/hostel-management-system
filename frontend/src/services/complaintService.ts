import api from './api';

export const getComplaints = async () => {
  const response = await api.get('/complaints');
  return response.data;
};

export const createComplaint = async (complaint: {
  guestName: string;
  roomNumber: string;
  category: string;
  priority: string;
  description: string;
}) => {
  const response = await api.post('/complaints', complaint);
  return response.data;
};
