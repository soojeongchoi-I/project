package com.lgsh.credit.system.menu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lgsh.credit.system.menu.dto.MenuDTO;
import com.lgsh.credit.system.menu.service.MenuService;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.security.domain.CustomUserDetails;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController("systemMenuController")
@RequestMapping("/api/v1/admin/menus")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<MenuDTO.MenuTreeResponse>> getMenuTree() {
        log.info("[SystemMenu] GET /api/v1/admin/menus/tree");
        return ResponseEntity.ok(ApiResponse.success(menuService.getMenuTree()));
    }

    @GetMapping("/{menuId}")
    public ResponseEntity<ApiResponse<MenuDTO.MenuItem>> getMenuById(@PathVariable String menuId) {
        log.info("[SystemMenu] GET /api/v1/admin/menus/{}", menuId);
        return ResponseEntity.ok(ApiResponse.success(menuService.getMenuById(menuId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MenuDTO.MenuItem>> createMenu(
            @RequestBody MenuDTO.MenuSaveRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[SystemMenu] POST /api/v1/admin/menus");
        String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        return ResponseEntity.ok(ApiResponse.success(menuService.createMenu(request, userId)));
    }

    @PutMapping("/{menuId}")
    public ResponseEntity<ApiResponse<MenuDTO.MenuItem>> updateMenu(
            @PathVariable String menuId,
            @RequestBody MenuDTO.MenuSaveRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[SystemMenu] PUT /api/v1/admin/menus/{}", menuId);
        String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        return ResponseEntity.ok(ApiResponse.success(menuService.updateMenu(menuId, request, userId)));
    }

    @DeleteMapping("/{menuId}")
    public ResponseEntity<ApiResponse<Void>> deleteMenu(
            @PathVariable String menuId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[SystemMenu] DELETE /api/v1/admin/menus/{}", menuId);
        String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        menuService.deleteMenu(menuId, userId);
        return ResponseEntity.ok(ApiResponse.success("SUCCESS", "삭제 성공"));
    }


    @PutMapping("/order")
    public ResponseEntity<ApiResponse<Void>> updateMenuOrder(
            @RequestBody MenuDTO.MenuOrderRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[SystemMenu] PUT /api/v1/admin/menus/order");
        String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        menuService.updateMenuOrder(request, userId);
        return ResponseEntity.ok(ApiResponse.success("SUCCESS", "?? ?? ??"));
    }
}

