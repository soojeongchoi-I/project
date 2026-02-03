package com.lgsh.credit.system.menu.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.lgsh.credit.system.menu.dto.MenuDTO;
import com.lgsh.credit.system.menu.mapper.MenuMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service("systemMenuService")
@RequiredArgsConstructor
public class MenuService {

    private static final int MAX_MENU_LEVEL = 3;

    @Qualifier("systemMenuMapper")
    private final MenuMapper menuMapper;

    public MenuDTO.MenuTreeResponse getMenuTree() {
        List<MenuDTO.MenuItem> flatMenus = fetchAllMenus();
        List<MenuDTO.MenuItem> menuTree = buildMenuTree(flatMenus);
        return MenuDTO.MenuTreeResponse.builder()
                .menus(menuTree)
                .totalCount(flatMenus.size())
                .build();
    }

    public MenuDTO.MenuItem getMenuById(String menuId) {
        if (!StringUtils.hasText(menuId)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "menuId는 필수입니다.");
        }
        MenuDTO.MenuItem menu = menuMapper.selectMenuById(menuId);
        if (menu == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        return menu;
    }

    public MenuDTO.MenuItem createMenu(MenuDTO.MenuSaveRequest request, String userId) {
        validateRequired(request);
        normalizeAndValidateLevel(request);
        applyAutoSortOrder(request);

        if (StringUtils.hasText(request.getMenuId())) {
            MenuDTO.MenuItem existing = menuMapper.selectMenuById(request.getMenuId());
            if (existing != null) {
                throw new BusinessException(ErrorCode.DUPLICATE_MENU_ID);
            }
        }

        MenuSaveResult saveResult = callMenuSave("I", request, userId);
        if (saveResult.getMenuId() == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "메뉴 저장에 실패했습니다.");
        }

        log.info("[SystemMenu] created menuId={}", saveResult.getMenuId());
        return menuMapper.selectMenuById(saveResult.getMenuId());
    }

    public MenuDTO.MenuItem updateMenu(String menuId, MenuDTO.MenuSaveRequest request, String userId) {
        if (!StringUtils.hasText(menuId)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "menuId는 필수입니다.");
        }
        MenuDTO.MenuItem existing = menuMapper.selectMenuById(menuId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }

        request.setMenuId(menuId);
        validateRequired(request);
        normalizeAndValidateLevel(request);

        if (StringUtils.hasText(request.getParentMenuId())) {
            validateNoCycle(menuId, request.getParentMenuId());
        }

        applyAutoSortOrder(request);

        MenuSaveResult saveResult = callMenuSave("U", request, userId);
        log.info("[SystemMenu] updated menuId={}", saveResult.getMenuId());
        return menuMapper.selectMenuById(saveResult.getMenuId());
    }

    public void deleteMenu(String menuId, String userId) {
        if (!StringUtils.hasText(menuId)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "menuId는 필수입니다.");
        }
        MenuDTO.MenuItem existing = menuMapper.selectMenuById(menuId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        int childCount = menuMapper.countChildMenus(menuId);
        if (childCount > 0) {
            throw new BusinessException(ErrorCode.MENU_HAS_CHILDREN);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("menuId", menuId);
        params.put("userId", userId);
        int result = menuMapper.deleteMenu(params);
        if (result == 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "메뉴 삭제에 실패했습니다.");
        }
        log.info("[SystemMenu] deleted menuId={}", menuId);
    }

    @Transactional
    public void updateMenuOrder(MenuDTO.MenuOrderRequest request, String userId) {
        if (request == null || request.getOrders() == null || request.getOrders().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "정렬 요청이 비어있습니다.");
        }

        List<MenuDTO.MenuItem> existingMenus = fetchAllMenus();
        Map<String, MenuDTO.MenuItem> existingMap = new HashMap<>();
        for (MenuDTO.MenuItem menu : existingMenus) {
            existingMap.put(menu.getMenuId(), menu);
        }

        Map<String, String> parentMap = new HashMap<>();
        Map<String, Integer> sortMap = new HashMap<>();

        for (MenuDTO.MenuItem menu : existingMenus) {
            parentMap.put(menu.getMenuId(), menu.getParentMenuId());
            sortMap.put(menu.getMenuId(), menu.getSortOrder());
        }

        for (MenuDTO.MenuOrderItem item : request.getOrders()) {
            if (item == null || !StringUtils.hasText(item.getMenuId())) {
                throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "menuId는 필수입니다.");
            }
            if (!existingMap.containsKey(item.getMenuId())) {
                throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
            }
            parentMap.put(item.getMenuId(), StringUtils.hasText(item.getParentMenuId()) ? item.getParentMenuId() : null);
            sortMap.put(item.getMenuId(), item.getSortOrder());
        }

        validateNoCycle(parentMap, existingMap.keySet());

        Map<String, Integer> levelMemo = new HashMap<>();
        for (MenuDTO.MenuOrderItem item : request.getOrders()) {
            String menuId = item.getMenuId();
            Integer sortOrder = sortMap.get(menuId);
            Integer menuLevel = resolveLevel(menuId, parentMap, levelMemo, existingMap);

            Map<String, Object> params = new HashMap<>();
            params.put("menuId", menuId);
            params.put("parentMenuId", parentMap.get(menuId));
            params.put("sortOrder", sortOrder != null ? sortOrder : 1);
            params.put("menuLevel", menuLevel);
            params.put("userId", userId);

            int updated = menuMapper.updateMenuOrder(params);
            if (updated == 0) {
                throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "메뉴 정렬 업데이트에 실패했습니다.");
            }
        }
    }

    private void validateRequired(MenuDTO.MenuSaveRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "요청 값이 비어있습니다.");
        }
        if (!StringUtils.hasText(request.getMenuNm())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "MENU_NM은 필수입니다.");
        }
    }

    private void normalizeAndValidateLevel(MenuDTO.MenuSaveRequest request) {
        String parentMenuId = request.getParentMenuId();
        Integer menuLevel = request.getMenuLevel();

        if (!StringUtils.hasText(parentMenuId)) {
            if (menuLevel == null) {
                request.setMenuLevel(1);
            }
            if (request.getMenuLevel() != 1) {
                throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "최상위 메뉴는 MENU_LEVEL=1이어야 합니다.");
            }
            validateMenuLevel(request.getMenuLevel());
            return;
        }

        MenuDTO.MenuItem parent = menuMapper.selectMenuById(parentMenuId);
        if (parent == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND, "상위 메뉴를 찾을 수 없습니다.");
        }

        int expectedLevel = parent.getMenuLevel() == null ? 2 : parent.getMenuLevel() + 1;
        if (menuLevel == null) {
            request.setMenuLevel(expectedLevel);
        } else if (menuLevel != expectedLevel) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "MENU_LEVEL이 상위 메뉴 레벨과 맞지 않습니다.");
        }

        validateMenuLevel(request.getMenuLevel());
    }

    private void applyAutoSortOrder(MenuDTO.MenuSaveRequest request) {
        Integer nextSortOrder = menuMapper.selectNextSortOrder(request.getParentMenuId());
        request.setSortOrder(nextSortOrder != null ? nextSortOrder : 1);
    }

    private void validateNoCycle(String menuId, String newParentId) {
        if (menuId.equals(newParentId)) {
            throw new BusinessException(ErrorCode.MENU_CYCLE_DETECTED);
        }

        List<MenuDTO.MenuItem> allMenus = fetchAllMenus();
        Map<String, MenuDTO.MenuItem> menuMap = new HashMap<>();
        for (MenuDTO.MenuItem menu : allMenus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getMenuId(), menu);
        }
        for (MenuDTO.MenuItem menu : allMenus) {
            String parentId = menu.getParentMenuId();
            if (StringUtils.hasText(parentId)) {
                MenuDTO.MenuItem parent = menuMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(menu);
                }
            }
        }

        MenuDTO.MenuItem root = menuMap.get(menuId);
        if (root == null) {
            return;
        }
        if (isDescendant(root, newParentId)) {
            throw new BusinessException(ErrorCode.MENU_CYCLE_DETECTED);
        }
    }

    private void validateNoCycle(Map<String, String> parentMap, Set<String> menuIds) {
        Set<String> visiting = new HashSet<>();
        Set<String> visited = new HashSet<>();
        for (String menuId : menuIds) {
            if (detectCycle(menuId, parentMap, visiting, visited)) {
                throw new BusinessException(ErrorCode.MENU_CYCLE_DETECTED);
            }
        }
    }

    private boolean detectCycle(String menuId, Map<String, String> parentMap, Set<String> visiting, Set<String> visited) {
        if (visited.contains(menuId)) {
            return false;
        }
        if (visiting.contains(menuId)) {
            return true;
        }
        visiting.add(menuId);
        String parentId = parentMap.get(menuId);
        if (StringUtils.hasText(parentId)) {
            if (detectCycle(parentId, parentMap, visiting, visited)) {
                return true;
            }
        }
        visiting.remove(menuId);
        visited.add(menuId);
        return false;
    }

    private Integer resolveLevel(
            String menuId,
            Map<String, String> parentMap,
            Map<String, Integer> memo,
            Map<String, MenuDTO.MenuItem> existingMap) {
        if (memo.containsKey(menuId)) {
            return memo.get(menuId);
        }
        String parentId = parentMap.get(menuId);
        int level;
        if (!StringUtils.hasText(parentId)) {
            level = 1;
        } else {
            if (!existingMap.containsKey(parentId)) {
                throw new BusinessException(ErrorCode.MENU_NOT_FOUND, "상위 메뉴를 찾을 수 없습니다.");
            }
            int parentLevel = resolveLevel(parentId, parentMap, memo, existingMap);
            level = parentLevel + 1;
        }
        if (level < 1 || level > MAX_MENU_LEVEL) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "MENU_LEVEL은 1~3만 허용됩니다.");
        }
        memo.put(menuId, level);
        return level;
    }

    private boolean isDescendant(MenuDTO.MenuItem root, String targetId) {
        if (root.getChildren() == null) {
            return false;
        }
        for (MenuDTO.MenuItem child : root.getChildren()) {
            if (targetId.equals(child.getMenuId())) {
                return true;
            }
            if (isDescendant(child, targetId)) {
                return true;
            }
        }
        return false;
    }

    private void validateMenuLevel(Integer menuLevel) {
        if (menuLevel == null || menuLevel < 1 || menuLevel > MAX_MENU_LEVEL) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "MENU_LEVEL은 1~3 단계만 허용됩니다.");
        }
    }

    private List<MenuDTO.MenuItem> fetchAllMenus() {
        Map<String, Object> params = new HashMap<>();
        try {
            menuMapper.callMenuTree(params);
            Object cursor = params.get("oCursor");
            if (cursor instanceof List) {
                return (List<MenuDTO.MenuItem>) cursor;
            }
            log.warn("[SystemMenu] SP_MENU_GET_TREE returned unexpected cursor type={}",
                    cursor != null ? cursor.getClass().getName() : "null");
        } catch (Exception ex) {
            log.error("[SystemMenu] SP_MENU_GET_TREE failed. Fallback to direct select.", ex);
        }

        return menuMapper.selectAllMenus();
    }

    private MenuSaveResult callMenuSave(String action, MenuDTO.MenuSaveRequest request, String userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("action", action);
        params.put("menuId", request.getMenuId());
        params.put("menuNm", request.getMenuNm());
        params.put("menuLevel", request.getMenuLevel());
        params.put("parentMenuId", request.getParentMenuId());
        params.put("sortOrder", request.getSortOrder());
        params.put("menuUrl", request.getMenuUrl());
        params.put("menuIcon", request.getMenuIcon());
        params.put("menuDesc", request.getMenuDesc());
        params.put("useYn", StringUtils.hasText(request.getUseYn()) ? request.getUseYn() : "Y");
        params.put("userId", userId);

        menuMapper.callMenuSave(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = null;
        if (resultCodeObj instanceof Number) {
            resultCode = ((Number) resultCodeObj).intValue();
        }
        String resultMsg = (String) params.get("resultMsg");
        String outMenuId = (String) params.get("outMenuId");

        if (resultCode != null && resultCode != 0) {
            if (resultCode == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_MENU_ID);
            }
            if (resultCode == -2) {
                throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR,
                    resultMsg != null ? resultMsg : "메뉴 저장에 실패했습니다.");
        }

        return new MenuSaveResult(outMenuId, resultCode, resultMsg);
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
            if (!StringUtils.hasText(parentId)) {
                rootMenus.add(menu);
                continue;
            }

            MenuDTO.MenuItem parent = menuMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(menu);
            } else {
                rootMenus.add(menu);
            }
        }

        sortMenus(rootMenus);
        return rootMenus;
    }

    private void sortMenus(List<MenuDTO.MenuItem> menus) {
        if (menus == null || menus.isEmpty()) {
            return;
        }
        menus.sort((a, b) -> {
            Integer aOrder = a.getSortOrder() == null ? Integer.MAX_VALUE : a.getSortOrder();
            Integer bOrder = b.getSortOrder() == null ? Integer.MAX_VALUE : b.getSortOrder();
            return aOrder.compareTo(bOrder);
        });
        for (MenuDTO.MenuItem menu : menus) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                sortMenus(menu.getChildren());
            }
        }
    }

    private static class MenuSaveResult {
        private final String menuId;
        private final Integer resultCode;
        private final String resultMsg;

        private MenuSaveResult(String menuId, Integer resultCode, String resultMsg) {
            this.menuId = menuId;
            this.resultCode = resultCode;
            this.resultMsg = resultMsg;
        }

        public String getMenuId() {
            return menuId;
        }
    }
}
