package com.lgsh.credit.menu.service;

import com.lgsh.credit.menu.dto.MenuDTO;
import com.lgsh.credit.menu.mapper.MenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 메뉴 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuMapper menuMapper;

    @Transactional(readOnly = true)
    public MenuDTO.UserMenuResponse getUserMenus(String roleId) {
        log.info("사용자 메뉴 조회 - roleId: {}", roleId);

        List<MenuDTO.MenuItem> flatMenus = menuMapper.selectMenusByRole(roleId);
        List<MenuDTO.MenuPermission> permissions = menuMapper.selectMenuPermissionsByRole(roleId);
        List<MenuDTO.MenuItem> menuTree = buildMenuTree(flatMenus);

        return MenuDTO.UserMenuResponse.builder()
                .menus(menuTree)
                .permissions(permissions)
                .build();
    }

    @Transactional(readOnly = true)
    public MenuDTO.MenuTreeResponse getAllMenuTree() {
        List<MenuDTO.MenuItem> flatMenus = menuMapper.selectAllMenus();
        List<MenuDTO.MenuItem> menuTree = buildMenuTree(flatMenus);

        return MenuDTO.MenuTreeResponse.builder()
                .menus(menuTree)
                .totalCount(flatMenus.size())
                .build();
    }

    @Transactional(readOnly = true)
    public MenuDTO.MenuItem getMenuById(String menuId) {
        return menuMapper.selectMenuById(menuId);
    }

    @Transactional
    public int createMenu(MenuDTO.MenuRequest request) {
        log.info("메뉴 등록 - menuId: {}", request.getMenuId());
        return menuMapper.insertMenu(request);
    }

    @Transactional
    public int updateMenu(MenuDTO.MenuRequest request) {
        log.info("메뉴 수정 - menuId: {}", request.getMenuId());
        return menuMapper.updateMenu(request);
    }

    @Transactional
    public int deleteMenu(String menuId) {
        int childCount = menuMapper.countChildMenus(menuId);
        if (childCount > 0) {
            throw new IllegalStateException("하위 메뉴가 존재하여 삭제할 수 없습니다.");
        }
        log.info("메뉴 삭제 - menuId: {}", menuId);
        return menuMapper.deleteMenu(menuId);
    }

    private List<MenuDTO.MenuItem> buildMenuTree(List<MenuDTO.MenuItem> flatMenus) {
        if (flatMenus == null || flatMenus.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, MenuDTO.MenuItem> menuMap = new HashMap<>();
        for (MenuDTO.MenuItem menu : flatMenus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getMenuId(), menu);
        }

        List<MenuDTO.MenuItem> rootMenus = new ArrayList<>();

        for (MenuDTO.MenuItem menu : flatMenus) {
            String parentId = menu.getParentMenuId();
            if (parentId == null || parentId.isEmpty()) {
                rootMenus.add(menu);
            } else {
                MenuDTO.MenuItem parent = menuMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(menu);
                } else {
                    rootMenus.add(menu);
                }
            }
        }

        sortMenus(rootMenus);
        return rootMenus;
    }

    private void sortMenus(List<MenuDTO.MenuItem> menus) {
        if (menus == null)
            return;
        menus.sort(Comparator.comparing(
                MenuDTO.MenuItem::getSortOrder,
                Comparator.nullsLast(Comparator.naturalOrder())));
        for (MenuDTO.MenuItem menu : menus) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                sortMenus(menu.getChildren());
            }
        }
    }
}
