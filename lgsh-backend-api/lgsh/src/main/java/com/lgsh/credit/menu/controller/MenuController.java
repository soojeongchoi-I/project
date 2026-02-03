package com.lgsh.credit.menu.controller;

import com.lgsh.credit.menu.dto.MenuDTO;
import com.lgsh.credit.menu.service.MenuService;
import com.lgsh.credit.menu.service.RecentMenuService;
import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 메뉴 API 컨트롤러
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;
    private final RecentMenuService recentMenuService;

    /**
     * 사용자 메뉴 조회
     * GET /api/v1/menus/user
     */
    @GetMapping("/menus/user")
    public ResponseEntity<ApiResponse<MenuDTO.UserMenuResponse>> getUserMenus() {
        String roleId = getCurrentUserRole();
        log.info("사용자 메뉴 조회 - roleId: {}", roleId);

        if (roleId == null || roleId.isEmpty()) {
            ErrorCode error = ErrorCode.NO_ROLE_INFO;
            return ResponseEntity.ok(ApiResponse.error(error.getCode(), error.getMessage()));
        }

        MenuDTO.UserMenuResponse response = menuService.getUserMenus(roleId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }






    /**
     * 메뉴 접근 기록 (Redis 저장)
     * POST /api/v1/menus/access
     */
    @PostMapping("/menus/access")
    public ResponseEntity<ApiResponse<Void>> recordMenuAccess(
            @RequestBody MenuAccessRequest request) {
        String userId = getCurrentUserId();
        if (userId == null || userId.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error("ERR_AUTH", "인증 정보가 없습니다."));
        }

        log.debug("메뉴 접근 기록 - userId: {}, menuId: {}", userId, request.getMenuId());
        recentMenuService.recordMenuAccess(userId, request.getMenuId());
        return ResponseEntity.ok(ApiResponse.success("SUCCESS", "메뉴 접근이 기록되었습니다."));
    }

    private String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().isEmpty()) {
            return null;
        }

        for (GrantedAuthority authority : auth.getAuthorities()) {
            String role = authority.getAuthority();
            if (role.startsWith("ROLE_")) {
                return role.substring(5);
            }
            return role;
        }
        return null;
    }

    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        return auth.getName();
    }

    /**
     * 메뉴 접근 요청 DTO
     */
    @lombok.Data
    public static class MenuAccessRequest {
        private String menuId;
    }
}
