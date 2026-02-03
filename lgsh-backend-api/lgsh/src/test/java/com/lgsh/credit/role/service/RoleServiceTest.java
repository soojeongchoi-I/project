package com.lgsh.credit.role.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lgsh.credit.role.dto.RoleRequest;
import com.lgsh.credit.role.dto.RoleMenuDto;
import com.lgsh.credit.role.mapper.RoleMapper;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @InjectMocks
    private RoleService roleService;

    @Mock
    private RoleMapper roleMapper;

    @Test
    @DisplayName("Save Role - Success")
    void saveRole_Success() {
        // Given
        RoleRequest request = RoleRequest.builder()
                .roleId("TEST_ROLE")
                .roleNm("Test Role")
                .useYn("Y")
                .build();
        String userId = "ADMIN";

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("resultCode", 0);
            return null;
        }).when(roleMapper).saveRole(any(Map.class));

        // When
        roleService.saveRole(request, userId);

        // Then
        verify(roleMapper, times(1)).saveRole(any(Map.class));
    }

    @Test
    @DisplayName("Get Role Menus - Success")
    void getRoleMenus_Success() {
        // Given
        String roleId = "TEST_ROLE";
        List<RoleMenuDto> flatList = new ArrayList<>();
        // Root
        flatList.add(RoleMenuDto.builder().menuId("M1").menuNm("Root").build());
        // Child
        flatList.add(RoleMenuDto.builder().menuId("M2").menuNm("Child").parentMenuId("M1").build());

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("oCursor", flatList);
            return null;
        }).when(roleMapper).getRoleMenus(any(Map.class));

        // When
        List<RoleMenuDto> result = roleService.getRoleMenus(roleId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size()); // Root only
        assertEquals(1, result.get(0).getChildren().size()); // Child
    }

    @Test
    @DisplayName("Save Role Menus - Success")
    void saveRoleMenus_Success() {
        // Given
        String roleId = "TEST_ROLE";
        String userId = "ADMIN";
        List<RoleMenuDto> menus = new ArrayList<>();
        RoleMenuDto menu1 = RoleMenuDto.builder().menuId("M1").canRead("Y").build();
        menus.add(menu1);

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("resultCode", 0);
            return null;
        }).when(roleMapper).saveRoleMenuPerm(any(Map.class));

        // When
        roleService.saveRoleMenus(roleId, menus, userId);

        // Then
        verify(roleMapper, times(1)).saveRoleMenuPerm(any(Map.class));
    }
}
