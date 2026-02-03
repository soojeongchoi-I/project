package com.lgsh.global.security.log.mapper;

import com.lgsh.global.security.log.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 보안 로그 Mapper
 * - TB_SYS_ACCESS_LOG (접속 로그)
 * - TB_AUTH_TOKEN (인증 토큰)
 * - TB_DATA_AUDIT_LOG (데이터 감사 로그)
 * - TB_USER_PWD_HIST (비밀번호 변경 이력)
 * - TB_USER_RECENT_VIEW (최근 조회 이력)
 * - TB_USER_LOGIN_HIST (사용자 로그인 이력)
 */
@Mapper
public interface SecurityLogMapper {

    // ==================== TB_SYS_ACCESS_LOG ====================

    /**
     * 접속 로그 등록
     */
    int insertAccessLog(AccessLogVO vo);

    /**
     * 사용자별 접속 로그 조회
     */
    List<AccessLogVO> selectAccessLogByUserId(@Param("userId") String userId,
                                               @Param("limit") int limit);

    // ==================== TB_AUTH_TOKEN ====================

    /**
     * 인증 토큰 등록
     */
    int insertAuthToken(AuthTokenVO vo);

    /**
     * 인증 토큰 삭제 (로그아웃 시)
     */
    int deleteAuthToken(@Param("tokenId") String tokenId);

    /**
     * 사용자의 모든 토큰 삭제 (전체 로그아웃)
     */
    int deleteAuthTokenByUserId(@Param("userId") String userId);

    /**
     * 토큰 존재 여부 확인
     */
    boolean existsAuthToken(@Param("tokenId") String tokenId);

    /**
     * 만료된 토큰 삭제 (배치용)
     */
    int deleteExpiredTokens();

    // ==================== TB_DATA_AUDIT_LOG ====================

    /**
     * 데이터 감사 로그 등록
     */
    int insertAuditLog(DataAuditLogVO vo);

    /**
     * 테이블별 감사 로그 조회
     */
    List<DataAuditLogVO> selectAuditLogByTable(@Param("tableNm") String tableNm,
                                                @Param("recordId") String recordId);

    // ==================== TB_USER_PWD_HIST ====================

    /**
     * 비밀번호 변경 이력 등록
     */
    int insertPwdHist(UserPwdHistVO vo);

    /**
     * 사용자의 최근 비밀번호 이력 조회 (중복 비밀번호 검증용)
     */
    List<UserPwdHistVO> selectRecentPwdHist(@Param("userId") String userId,
                                             @Param("limit") int limit);

    // ==================== TB_USER_RECENT_VIEW ====================

    /**
     * 최근 조회 이력 등록/갱신 (MERGE)
     */
    int upsertRecentView(UserRecentViewVO vo);

    /**
     * 사용자의 최근 조회 이력 조회
     */
    List<UserRecentViewVO> selectRecentViewByUserId(@Param("userId") String userId,
                                                     @Param("viewType") String viewType,
                                                     @Param("limit") int limit);

    /**
     * 최근 조회 이력 삭제
     */
    int deleteRecentView(@Param("userId") String userId,
                         @Param("viewType") String viewType,
                         @Param("targetKey") String targetKey);

    // ==================== TB_USER_LOGIN_HIST ====================

    /**
     * 로그인 이력 등록
     */
    int insertLoginHist(UserLoginHistVO vo);

    /**
     * 사용자별 로그인 이력 조회
     */
    List<UserLoginHistVO> selectLoginHistByUserId(@Param("userId") String userId,
                                                   @Param("limit") int limit);
}
