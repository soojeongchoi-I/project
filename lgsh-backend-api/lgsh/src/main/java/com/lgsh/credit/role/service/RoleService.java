package com.lgsh.credit.role.service;

import com.lgsh.credit.role.dto.RoleResponse;
import com.lgsh.credit.role.dto.RoleRequest;
import com.lgsh.credit.role.dto.RoleMenuDto;
import com.lgsh.credit.role.mapper.RoleMapper;
import com.lgsh.credit.role.vo.RoleVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 역할 조회 Service
 * SP 호출 방식으로 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;

    /**
     * 역할 목록 조회 (SP 호출)
     * 
     * @param roleId 역할ID (LIKE 검색)
     * @param roleNm 역할명 (LIKE 검색)
     * @param useYn  사용여부
     * @return 역할 목록
     */
    @Transactional(readOnly = true)
    public List<RoleResponse> getRoleList(String roleId, String roleNm, String useYn) {
        log.info("[Role] 역할 목록 조회 - roleId: {}, roleNm: {}, useYn: {}", roleId, roleNm, useYn);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("roleId", roleId);
        params.put("roleNm", roleNm);
        params.put("useYn", useYn);

        // SP 호출
        roleMapper.selectRoleList(params);

        // 결과 추출
        @SuppressWarnings("unchecked")
        List<RoleVO> voList = (List<RoleVO>) params.get("result");

        log.info("[Role] 조회 결과 건수: {}", voList != null ? voList.size() : 0);

        return voList != null
                ? voList.stream().map(RoleResponse::from).collect(Collectors.toList())
                : new ArrayList<>();
    }

    /**
     * 역할 단건 조회
     * 
     * @param roleId 역할 ID
     * @return 역할 정보
     */
    @Transactional(readOnly = true)
    public RoleResponse getRole(String roleId) {
        log.info("[Role] 역할 단건 조회 - roleId: {}", roleId);

        RoleVO vo = roleMapper.findByRoleId(roleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));

        return RoleResponse.from(vo);
    }

    /**
     * 역할 저장 (등록/수정 Merge)
     */
    @Transactional
    public void saveRole(RoleRequest request, String userId) {
        log.info("[Role] 역할 저장 - roleId: {}, userId: {}", request.getRoleId(), userId);

        Map<String, Object> params = new HashMap<>();
        params.put("roleId", request.getRoleId());
        params.put("roleNm", request.getRoleNm());
        params.put("roleDesc", request.getRoleDesc());
        params.put("useYn", request.getUseYn());
        params.put("userId", userId);

        roleMapper.saveRole(params);

        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode != null && resultCode.intValue() != 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, resultMsg);
        }
    }

    /**
     * 역할별 메뉴 권한 조회
     */
    @Transactional(readOnly = true)
    public List<RoleMenuDto> getRoleMenus(String roleId) {
        log.info("[Role] 역할 메뉴 조회 - roleId: {}", roleId);

        Map<String, Object> params = new HashMap<>();
        params.put("roleId", roleId);

        roleMapper.getRoleMenus(params);

        @SuppressWarnings("unchecked")
        List<RoleMenuDto> flatList = (List<RoleMenuDto>) params.get("oCursor");

        return buildMenuTree(flatList);
    }

    /**
     * 역할 메뉴 권한 저장 (일괄 처리)
     */
    @Transactional
    public void saveRoleMenus(String roleId, List<RoleMenuDto> menus, String userId) {
        log.info("[Role] 역할 메뉴 권한 저장 - roleId: {}, count: {}, userId: {}", roleId, menus.size(), userId);

        // Flatten the tree if the input is a tree, but here we assume the Controller
        // receives a flat list of changed items
        // OR the user might send a tree.
        // However, usually permission saves are sent as modified items or full list.
        // Let's recursively process if it includes children, or just process the list
        // if it's flat.
        // The implementation_plan said "loop calling saveRoleMenuPerm".

        // Recursive helper
        saveMenuRecursive(roleId, menus, userId);
    }

    private void saveMenuRecursive(String roleId, List<RoleMenuDto> menus, String userId) {
        if (menus == null || menus.isEmpty())
            return;

        for (RoleMenuDto menu : menus) {
            // Save current menu permission
            Map<String, Object> params = new HashMap<>();
            params.put("roleId", roleId);
            params.put("menuId", menu.getMenuId());
            params.put("canRead", menu.getCanRead());
            params.put("canWrite", menu.getCanWrite());
            params.put("canDelete", menu.getCanDelete());
            params.put("exportYn", menu.getExportYn());
            params.put("userId", userId);

            roleMapper.saveRoleMenuPerm(params);

            Number resultCode = (Number) params.get("resultCode");
            if (resultCode != null && resultCode.intValue() != 0) {
                throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, (String) params.get("resultMsg"));
            }

            // Process children
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                saveMenuRecursive(roleId, menu.getChildren(), userId);
            }
        }
    }

    // Helper to build tree from flat list (same logic as MenuService, duplicated
    // for DTO mismatch usually,
    // or can be extracted to utility. Keeping valid standalone here.)
    private List<RoleMenuDto> buildMenuTree(List<RoleMenuDto> flatMenus) {
        if (flatMenus == null || flatMenus.isEmpty())
            return new ArrayList<>();

        Map<String, RoleMenuDto> menuMap = new HashMap<>();
        List<RoleMenuDto> rootMenus = new ArrayList<>();

        // First pass: put all in map and init children
        for (RoleMenuDto menu : flatMenus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getMenuId(), menu);
        }

        // Second pass: build hierarchy
        for (RoleMenuDto menu : flatMenus) {
            String parentId = menu.getParentMenuId();
            if (parentId == null || parentId.isEmpty() || !menuMap.containsKey(parentId)) {
                rootMenus.add(menu);
            } else {
                RoleMenuDto parent = menuMap.get(parentId);
                parent.getChildren().add(menu);
            }
        }
        return rootMenus;
    }
}
