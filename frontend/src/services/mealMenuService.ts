import api from './api';

export interface DailyMealMenu {
  date: string;
  breakfast: string | null;
  lunch: string | null;
  dinner: string | null;
}

export interface DailyMealMenuPayload {
  breakfast: string;
  lunch: string;
  dinner: string;
}

export const getDailyMealMenu = async (date: string) => {
  const response = await api.get<DailyMealMenu>('/meal-menus', {
    params: { date },
  });
  return response.data;
};

export const saveDailyMealMenu = async (
  date: string,
  menu: DailyMealMenuPayload,
) => {
  const response = await api.put<DailyMealMenu>(`/meal-menus/${date}`, menu);
  return response.data;
};

export function getLocalDateKey(date = new Date()) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}
