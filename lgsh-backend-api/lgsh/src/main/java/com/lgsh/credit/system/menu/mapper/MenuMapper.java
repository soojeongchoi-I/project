package com.lgsh.credit.system.menu.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.lgsh.credit.system.menu.dto.MenuDTO;

@Mapper
@Repository("systemMenuMapper")
public interface MenuMapper {

    void callMenuTree(Map<String, Object> params);

    List<MenuDTO.MenuItem> selectAllMenus();

    Integer selectNextSortOrder(@Param("parentMenuId") String parentMenuId);

    MenuDTO.MenuItem selectMenuById(@Param("menuId") String menuId);

    void callMenuSave(Map<String, Object> params);

    int updateMenuOrder(Map<String, Object> params);

    int deleteMenu(Map<String, Object> params);

    int countChildMenus(@Param("menuId") String menuId);
}
