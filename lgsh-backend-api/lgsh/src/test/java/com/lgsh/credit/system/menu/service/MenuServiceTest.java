package com.lgsh.credit.system.menu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lgsh.credit.system.menu.dto.MenuDTO;
import com.lgsh.credit.system.menu.mapper.MenuMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @InjectMocks
    private MenuService menuService;

    @Mock
    private MenuMapper menuMapper;

    @Test
    @DisplayName("TC-MENU-001: 전체 메뉴 트리 조회 및 계층 구조 정상 여부")
    void getMenuTree_buildsHierarchy() {
        MenuDTO.MenuItem root = MenuDTO.MenuItem.builder()
                .menuId("M01")
                .menuNm("Root")
                .menuLevel(1)
                .build();
        MenuDTO.MenuItem child = MenuDTO.MenuItem.builder()
                .menuId("M0101")
                .menuNm("Child")
                .menuLevel(2)
                .parentMenuId("M01")
                .build();
        List<MenuDTO.MenuItem> flat = Arrays.asList(root, child);

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("oCursor", flat);
            return null;
        }).when(menuMapper).callMenuTree(any(Map.class));

        MenuDTO.MenuTreeResponse response = menuService.getMenuTree();

        assertNotNull(response);
        assertEquals(2, response.getTotalCount());
        assertEquals(1, response.getMenus().size());
        assertEquals(1, response.getMenus().get(0).getChildren().size());
    }

    @Test
    @DisplayName("TC-MENU-002: 신규 메뉴 저장 시 자동 ID 생성 및 DB 반영 확인")
    void createMenu_autoId() {
        MenuDTO.MenuSaveRequest request = MenuDTO.MenuSaveRequest.builder()
                .menuNm("New Menu")
                .menuLevel(1)
                .sortOrder(1)
                .useYn("Y")
                .build();

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("resultCode", 0);
            params.put("outMenuId", "M9999");
            return null;
        }).when(menuMapper).callMenuSave(any(Map.class));

        when(menuMapper.selectMenuById("M9999")).thenReturn(MenuDTO.MenuItem.builder()
                .menuId("M9999")
                .menuNm("New Menu")
                .build());

        MenuDTO.MenuItem result = menuService.createMenu(request, "ADMIN");

        assertNotNull(result);
        assertEquals("M9999", result.getMenuId());
    }

    @Test
    @DisplayName("TC-MENU-005: 하위 메뉴가 있는 메뉴 삭제 시도 시 오류 응답 확인")
    void deleteMenu_hasChildren_throwsException() {
        MenuDTO.MenuItem existing = MenuDTO.MenuItem.builder()
                .menuId("M01")
                .menuLevel(1)
                .build();

        when(menuMapper.selectMenuById("M01")).thenReturn(existing);
        when(menuMapper.countChildMenus("M01")).thenReturn(1);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> menuService.deleteMenu("M01", "ADMIN"));
        assertEquals(ErrorCode.MENU_HAS_CHILDREN, exception.getErrorCode());
    }
}
