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

export interface ComplaintUpdateResult {
  complaintId: string;
  status: string;
  priority: string;
}

export interface ComplaintUpdatePayload {
  status?: string;
  priority?: string;
}

export const updateComplaint = async (
  complaintId: string,
  updates: ComplaintUpdatePayload,
) => {
  const response = await api.put<{ data: ComplaintUpdateResult }>(
    `/complaints/${complaintId}`,
    updates,
  );
  return response.data.data;
};
