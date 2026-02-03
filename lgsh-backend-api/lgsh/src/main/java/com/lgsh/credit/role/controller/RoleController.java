package com.lgsh.credit.role.controller;

import com.lgsh.credit.role.dto.RoleResponse;
import com.lgsh.credit.role.dto.RoleRequest;
import com.lgsh.credit.role.dto.RoleMenuDto;
import com.lgsh.credit.role.service.RoleService;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.security.domain.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 역할 조회 API Controller
 * SP 호출 방식으로 구현
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

        private final RoleService roleService;

        /**
         * 역할 목록 조회 (SP 호출)
         * GET /api/v1/roles?roleId={}&roleNm={}&useYn={}
         *
         * @param roleId 역할ID (LIKE 검색)
         * @param roleNm 역할명 (LIKE 검색)
         * @param useYn  사용여부 필터 (null=전체, Y=사용중, N=미사용)
         * @return 역할 목록
         */
        @GetMapping
        public ResponseEntity<ApiResponse<List<RoleResponse>>> getRoleList(
                        @RequestParam(required = false) String roleId,
                        @RequestParam(required = false) String roleNm,
                        @RequestParam(required = false, defaultValue = "Y") String useYn) {
                log.info("[API] GET /api/v1/roles - roleId: {}, roleNm: {}, useYn: {}", roleId, roleNm, useYn);

                List<RoleResponse> list = roleService.getRoleList(roleId, roleNm, useYn);

                return ResponseEntity.ok(
                                ApiResponse.success("SUC_ROLE_001", "역할 목록 조회 성공", list));
        }

        /**
         * 역할 단건 조회
         * GET /api/v1/roles/{roleId}
         *
         * @param roleId 역할 ID
         * @return 역할 정보
         */
        @GetMapping("/{roleId}")
        public ResponseEntity<ApiResponse<RoleResponse>> getRole(
                        @PathVariable String roleId) {
                log.info("[API] GET /api/v1/roles/{}", roleId);

                RoleResponse role = roleService.getRole(roleId);

                return ResponseEntity.ok(
                                ApiResponse.success("SUC_ROLE_002", "역할 조회 성공", role));
        }

        /**
         * 역할 등록/수정
         * POST /api/v1/roles
         */
        @PostMapping
        public ResponseEntity<ApiResponse<Void>> saveRole(
                        @RequestBody RoleRequest request,
                        @AuthenticationPrincipal CustomUserDetails userDetails) {
                log.info("[API] POST /api/v1/roles - roleId: {}", request.getRoleId());

                String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
                roleService.saveRole(request, userId);

                return ResponseEntity.ok(
                                ApiResponse.success("SUC_ROLE_003", "역할이 저장되었습니다.", null));
        }

        /**
         * 역할 메뉴 권한 조회
         * GET /api/v1/roles/{roleId}/menus
         */
        @GetMapping("/{roleId}/menus")
        public ResponseEntity<ApiResponse<List<RoleMenuDto>>> getRoleMenus(
                        @PathVariable String roleId) {
                log.info("[API] GET /api/v1/roles/{}/menus", roleId);

                List<RoleMenuDto> menus = roleService.getRoleMenus(roleId);

                return ResponseEntity.ok(
                                ApiResponse.success("SUC_ROLE_004", "역할 메뉴 권한 조회 성공", menus));
        }

        /**
         * 역할 메뉴 권한 저장
         * PUT /api/v1/roles/{roleId}/menus
         */
        @PutMapping("/{roleId}/menus")
        public ResponseEntity<ApiResponse<Void>> saveRoleMenus(
                        @PathVariable String roleId,
                        @RequestBody List<RoleMenuDto> menus,
                        @AuthenticationPrincipal CustomUserDetails userDetails) {
                log.info("[API] PUT /api/v1/roles/{}/menus", roleId);

                String userId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
                roleService.saveRoleMenus(roleId, menus, userId);

                return ResponseEntity.ok(
                                ApiResponse.success("SUC_ROLE_005", "메뉴 권한이 저장되었습니다.", null));
        }
}
