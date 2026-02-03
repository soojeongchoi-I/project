package com.lgsh.credit.user.controller;

import com.lgsh.credit.user.dto.UserDetailResponse;
import com.lgsh.credit.user.dto.UserResponse;
import com.lgsh.credit.user.service.UserQueryService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 사용자 조회 API Controller
 * SP 호출 방식으로 구현
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserQueryController {

    private final UserQueryService userQueryService;

    /**
     * 사용자 목록 조회 (SP 호출)
     * GET /api/v1/users?userId={}&userNm={}&companyId={}&roleId={}&useYn={}&accountLockYn={}&page={}&size={}
     *
     * @param userId 사용자ID (LIKE 검색)
     * @param userNm 사용자명 (LIKE 검색)
     * @param companyId 원청사ID
     * @param roleId 역할ID
     * @param useYn 사용여부
     * @param accountLockYn 계정잠금여부
     * @param page 페이지 번호 (0-based)
     * @param size 페이지 크기
     * @return 사용자 목록 및 전체 건수
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserList(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userNm,
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String roleId,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false) String accountLockYn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("[API] GET /api/v1/users - userId: {}, userNm: {}, companyId: {}, roleId: {}, useYn: {}, accountLockYn: {}, page: {}, size: {}",
                userId, userNm, companyId, roleId, useYn, accountLockYn, page, size);

        Map<String, Object> result = userQueryService.getUserList(
                userId, userNm, companyId, roleId, useYn, accountLockYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_001", "사용자 목록 조회 성공", result)
        );
    }

    /**
     * 사용자 상세 조회 (SP 호출)
     * GET /api/v1/users/{userId}
     *
     * @param userId 사용자 ID
     * @return 사용자 정보
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(
            @PathVariable String userId
    ) {
        log.info("[API] GET /api/v1/users/{}", userId);

        UserResponse user = userQueryService.getUser(userId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_002", "사용자 조회 성공", user)
        );
    }

    /**
     * 사용자 상세 정보 조회 - 로그인 이력 포함 (SP 호출)
     * GET /api/v1/users/{userId}/detail
     *
     * @param userId 사용자 ID
     * @return 사용자 상세 정보 (기본정보 + 로그인이력 + 최근메뉴)
     */
    @GetMapping("/{userId}/detail")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserDetail(
            @PathVariable String userId
    ) {
        log.info("[API] GET /api/v1/users/{}/detail", userId);

        UserDetailResponse userDetail = userQueryService.getUserDetailWithHistory(userId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_003", "사용자 상세 조회 성공", userDetail)
        );
    }
}
