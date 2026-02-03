package com.lgsh.credit.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.lgsh.credit.user.vo.UserVO;

import java.util.Map;
import java.util.Optional;

/**
 * [User Mapper] TB_USER 테이블 접근 인터페이스
 * MyBatis가 이 인터페이스의 구현체를 자동으로 생성하여 주입합니다.
 */
@Mapper
public interface UserMapper {

    // ==================== SP 호출 (CRUD) ====================

    /**
     * [목록 조회] 사용자 목록 조회 (SP 호출)
     * @param params userId, userNm, companyId, roleId, useYn, accountLockYn, page, size
     *               OUT: result (커서)
     */
    void selectUserList(Map<String, Object> params);

    /**
     * [상세 조회] 사용자 상세 조회 (SP 호출)
     * @param params userId
     *               OUT: result (커서)
     */
    void selectUserDetail(Map<String, Object> params);

    /**
     * [등록] 사용자 등록 (SP 호출)
     * @param params userId, userNm, userPwd, companyId, roleId, email, telNo, useYn, regUserId
     *               OUT: resultCode, resultMsg
     */
    void insertUser(Map<String, Object> params);

    /**
     * [수정] 사용자 수정 (SP 호출)
     * @param params userId, userNm, companyId, roleId, email, telNo, useYn, updUserId
     *               OUT: resultCode, resultMsg
     */
    void updateUser(Map<String, Object> params);

    /**
     * [삭제] 사용자 삭제 (SP 호출)
     * @param params userId, delUserId
     *               OUT: resultCode, resultMsg
     */
    void deleteUser(Map<String, Object> params);

    /**
     * [비밀번호 초기화] 비밀번호 초기화 (SP 호출)
     * @param params userId, newPwd, updUserId
     *               OUT: resultCode, resultMsg
     */
    void resetPassword(Map<String, Object> params);

    /**
     * [계정 잠금 해제] 계정 잠금 해제 (SP 호출)
     * @param params userId, updUserId
     *               OUT: resultCode, resultMsg
     */
    void unlockAccount(Map<String, Object> params);

    /**
     * [사용자 상세 + 로그인이력] 사용자 상세 정보 조회 (SP 호출)
     * @param params userId
     *               OUT: userInfo (사용자 정보 커서), activityLog (로그인 이력 커서), resultCode
     */
    void selectUserDetailWithHistory(Map<String, Object> params);

    // ==================== 로그인/인증용 (직접 SQL - 성능) ====================

    /**
     * [인증] 사용자 ID로 정보 상세 조회
     */
    Optional<UserVO> findByUserId(String userId);

    /**
     * [로그인] 사용자 ID로 정보 조회 (회사명, 권한명 JOIN 포함)
     */
    Optional<UserVO> findByUserIdWithDetail(String userId);

    /**
     * [로그인 실패] 실패 횟수 증가
     * @param userId 사용자 ID
     * @return 영향받은 행 수
     */
    int incrementFailLoginCnt(String userId);

    /**
     * [로그인 성공] 실패 횟수 초기화 및 마지막 로그인 일시 갱신
     * @param userId 사용자 ID
     * @return 영향받은 행 수
     */
    int resetFailLoginCnt(String userId);

    /**
     * [계정 잠금] 계정 잠금 처리
     * @param userId 사용자 ID
     * @return 영향받은 행 수
     */
    int lockAccount(String userId);

    // ==================== 중복 체크 (직접 SQL) ====================

    /**
     * [중복체크] 아이디 존재 여부 확인
     * @param userId 확인할 사용자 ID
     * @return 존재하면 true, 없으면 false
     */
    boolean existsByUserId(String userId);

    /**
     * [중복체크] 이메일 존재 여부 확인
     * @param email 확인할 이메일
     * @return 존재하면 true, 없으면 false
     */
    boolean existsByEmail(String email);

    /**
     * [이메일 중복체크] 다른 사용자가 이메일을 사용중인지 확인
     * @param email 이메일
     * @param excludeUserId 제외할 사용자 ID
     * @return 존재하면 true
     */
    boolean existsByEmailExcludeUser(@Param("email") String email, @Param("excludeUserId") String excludeUserId);

}
