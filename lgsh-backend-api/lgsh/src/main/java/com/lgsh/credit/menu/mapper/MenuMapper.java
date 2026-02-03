package com.lgsh.credit.menu.mapper;

import com.lgsh.credit.menu.dto.MenuDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 메뉴 MyBatis Mapper
 */
@Mapper
public interface MenuMapper {

    List<MenuDTO.MenuItem> selectMenusByRole(@Param("roleId") String roleId);

    List<MenuDTO.MenuPermission> selectMenuPermissionsByRole(@Param("roleId") String roleId);

    List<MenuDTO.MenuItem> selectAllMenus();

    MenuDTO.MenuItem selectMenuById(@Param("menuId") String menuId);

    int insertMenu(MenuDTO.MenuRequest menu);

    int updateMenu(MenuDTO.MenuRequest menu);

    int deleteMenu(@Param("menuId") String menuId);

    int countChildMenus(@Param("menuId") String menuId);
}
