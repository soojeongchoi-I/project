package com.lgsh.credit.role.mapper;

import com.lgsh.credit.role.vo.RoleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;
import java.util.Optional;

/**
 * [Role Mapper] TB_SYS_ROLE 테이블 접근 인터페이스
 * SP 호출 방식으로 구현
 */
@Mapper
public interface RoleMapper {

    /**
     * 역할 목록 조회 (SP 호출)
     * 
     * @param params roleId, roleNm, useYn
     *               OUT: result (커서)
     */
    void selectRoleList(Map<String, Object> params);

    /**
     * 역할 단건 조회 (직접 SQL)
     * 
     * @param roleId 역할 ID
     * @return 역할 정보
     */
    Optional<RoleVO> findByRoleId(String roleId);

    // ROLE-001: Save Role (Merge)
    void saveRole(Map<String, Object> params);

    // ROLE-001: Get Role Menus
    void getRoleMenus(Map<String, Object> params);

    // ROLE-001: Save Role Menu Permission
    void saveRoleMenuPerm(Map<String, Object> params);
}
