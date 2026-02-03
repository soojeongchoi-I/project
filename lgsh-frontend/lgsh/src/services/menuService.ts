
/**
 * ?? API ???
 */
import api from './api';
import mockMenuService from './mockMenu';
import type { MenuItem, MenuPermission, ApiResponse } from '@/types';

export interface MenuResponse {
  menus: MenuItem[];
  permissions: MenuPermission[];
}

export interface AdminMenuTreeResponse {
  menus: MenuItem[];
  totalCount: number;
}

export const menuService = {
  // ??? ?? ?? (?? ??)
  // ??: ?? API? ???? ? Mock ??
  getUserMenus: async (): Promise<ApiResponse<MenuResponse>> => {
    try {
      const response = await api.get<ApiResponse<MenuResponse>>('/menus/user');
      return response.data;
    } catch (error) {
      console.warn('?? API ??? Mock ?? ??');
      return mockMenuService.getUserMenus();
    }
  },

  // ?? ?? ?? (Redis ??)
  recordMenuAccess: async (menuId: string): Promise<void> => {
    try {
      await api.post('/menus/access', { menuId });
    } catch (error) {
      console.debug('?? ?? ?? ??:', error);
    }
  },

  // ??? ?? ?? ??
  getAdminMenuTree: async (): Promise<ApiResponse<AdminMenuTreeResponse>> => {
    const response = await api.get<ApiResponse<AdminMenuTreeResponse>>('/admin/menus/tree');
    return response.data;
  },

  // ??? ?? ?? ??
  getAdminMenuDetail: async (menuId: string): Promise<ApiResponse<MenuItem>> => {
    const response = await api.get<ApiResponse<MenuItem>>(`/admin/menus/${menuId}`);
    return response.data;
  },

  // ??? ?? ??
  saveAdminMenu: async (menuId: string | null, payload: Partial<MenuItem>): Promise<ApiResponse<MenuItem>> => {
    if (menuId) {
      const response = await api.put<ApiResponse<MenuItem>>(`/admin/menus/${menuId}`, payload);
      return response.data;
    }
    const response = await api.post<ApiResponse<MenuItem>>('/admin/menus', payload);
    return response.data;
  },

  // ??? ?? ??
  deleteAdminMenu: async (menuId: string): Promise<ApiResponse<void>> => {
    const response = await api.delete<ApiResponse<void>>(`/admin/menus/${menuId}`);
    return response.data;
  },

  // ??? ?? ?? ??
  updateAdminMenuOrder: async (payload: { orders: { menuId: string; parentMenuId: string | null; sortOrder: number }[] }): Promise<ApiResponse<void>> => {
    const response = await api.put<ApiResponse<void>>('/admin/menus/order', payload);
    return response.data;
  },
};

export default menuService;
