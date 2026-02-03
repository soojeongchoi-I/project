package com.lgsh.credit.user.service;

import com.lgsh.credit.menu.service.RecentMenuService;
import com.lgsh.credit.user.dto.UserDetailResponse;
import com.lgsh.credit.user.dto.UserLoginHistResponse;
import com.lgsh.credit.user.dto.UserResponse;
import com.lgsh.credit.user.mapper.UserMapper;
import com.lgsh.credit.user.vo.UserVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 사용자 조회 전용 Service
 * SP 호출 방식으로 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserQueryService {

    private final UserMapper userMapper;
    private final RecentMenuService recentMenuService;

    /**
     * 사용자 목록 조회 (SP 호출)
     * @param userId 사용자ID (LIKE 검색)
     * @param userNm 사용자명 (LIKE 검색)
     * @param companyId 원청사ID
     * @param roleId 역할ID
     * @param useYn 사용여부
     * @param accountLockYn 계정잠금여부
     * @param page 페이지 번호
     * @param size 페이지 크기
     * @return 사용자 목록 및 전체 건수
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserList(
            String userId,
            String userNm,
            String companyId,
            String roleId,
            String useYn,
            String accountLockYn,
            int page,
            int size) {
        log.info("[User] 사용자 목록 조회 - userId: {}, userNm: {}, companyId: {}, roleId: {}, useYn: {}, accountLockYn: {}, page: {}, size: {}",
                userId, userNm, companyId, roleId, useYn, accountLockYn, page, size);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("userNm", userNm);
        params.put("companyId", companyId);
        params.put("roleId", roleId);
        params.put("useYn", useYn);
        params.put("accountLockYn", accountLockYn);
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        userMapper.selectUserList(params);

        // 결과 추출
        @SuppressWarnings("unchecked")
        List<UserVO> voList = (List<UserVO>) params.get("result");

        log.info("[User] 조회 결과 건수: {}", voList != null ? voList.size() : 0);

        // VO -> Response 변환
        List<UserResponse> list = voList != null
                ? voList.stream().map(UserResponse::from).collect(Collectors.toList())
                : new ArrayList<>();

        // totalCount는 첫 번째 row의 TOTAL_COUNT 컬럼에서 추출
        int totalCount = 0;
        if (voList != null && !voList.isEmpty() && voList.get(0).getTotalCount() != null) {
            totalCount = voList.get(0).getTotalCount();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("content", list);
        result.put("totalCount", totalCount);
        return result;
    }

    /**
     * 사용자 상세 조회 (SP 호출)
     * @param userId 사용자 ID
     * @return 사용자 정보
     */
    @Transactional(readOnly = true)
    public UserResponse getUser(String userId) {
        log.info("[User] 사용자 상세 조회 - userId: {}", userId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        // SP 호출
        userMapper.selectUserDetail(params);

        // 결과 추출
        @SuppressWarnings("unchecked")
        List<UserVO> voList = (List<UserVO>) params.get("result");

        if (voList == null || voList.isEmpty()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        return UserResponse.from(voList.get(0));
    }

    /**
     * 사용자 상세 정보 조회 - 로그인 이력 포함 (SP 호출)
     * @param userId 사용자 ID
     * @return 사용자 상세 정보 (기본정보 + 로그인이력)
     */
    @Transactional(readOnly = true)
    public UserDetailResponse getUserDetailWithHistory(String userId) {
        log.info("[User] 사용자 상세 + 로그인이력 조회 - userId: {}", userId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        // SP 호출
        userMapper.selectUserDetailWithHistory(params);

        // 결과 코드 확인
        String resultCode = (String) params.get("resultCode");
        if (!"SUCCESS".equals(resultCode)) {
            log.warn("[User] 사용자 상세 조회 실패: resultCode={}", resultCode);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 사용자 정보 추출
        @SuppressWarnings("unchecked")
        List<UserVO> userInfoList = (List<UserVO>) params.get("userInfo");
        if (userInfoList == null || userInfoList.isEmpty()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        UserVO userVO = userInfoList.get(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 로그인 이력 추출
        @SuppressWarnings("unchecked")
        List<UserLoginHistResponse> activityLog = (List<UserLoginHistResponse>) params.get("activityLog");

        // Response 생성
        return UserDetailResponse.builder()
                .userId(userVO.getUserId())
                .userNm(userVO.getUserNm())
                .email(userVO.getEmail())
                .telNo(userVO.getTelNo())
                .companyId(userVO.getCompanyId())
                .companyNm(userVO.getCompanyNm())
                .roleId(userVO.getRoleId())
                .roleNm(userVO.getRoleNm())
                .useYn(userVO.getUseYn())
                .accountLockYn(userVO.getAccountLockYn())
                .failLoginCnt(userVO.getFailLoginCnt())
                .lastLoginDt(userVO.getLastLoginDt() != null ? userVO.getLastLoginDt().format(formatter) : null)
                .pwdChangeDt(userVO.getPwdChangeDt() != null ? userVO.getPwdChangeDt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null)
                .pwdExpireDt(userVO.getPwdExpireDt() != null ? userVO.getPwdExpireDt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null)
                .regUserId(userVO.getRegUserId())
                .regDt(userVO.getRegDt() != null ? userVO.getRegDt().format(formatter) : null)
                .updUserId(userVO.getUpdUserId())
                .updDt(userVO.getUpdDt() != null ? userVO.getUpdDt().format(formatter) : null)
                .loginHistory(activityLog != null ? activityLog : new ArrayList<>())
                .recentMenus(recentMenuService.getRecentMenus(userId))
                .build();
    }
}
