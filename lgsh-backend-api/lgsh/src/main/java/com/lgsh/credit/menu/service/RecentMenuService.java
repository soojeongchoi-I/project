package com.lgsh.credit.menu.service;

import com.lgsh.credit.menu.dto.MenuDTO;
import com.lgsh.credit.menu.mapper.MenuMapper;
import com.lgsh.credit.user.dto.UserDetailResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 최근 사용 메뉴 서비스
 * Redis Sorted Set을 사용하여 사용자별 최근 메뉴 저장/조회
 * Key: "RECENT_MENU:{userId}"
 * Score: timestamp (마지막 접근 시간)
 * Value: menuId
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecentMenuService {

    private final RedisTemplate<String, String> redisTemplate;
    private final MenuMapper menuMapper;

    private static final String RECENT_MENU_KEY_PREFIX = "RECENT_MENU:";
    private static final int MAX_RECENT_MENUS = 5;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 메뉴 접근 기록
     * @param userId 사용자 ID
     * @param menuId 메뉴 ID
     */
    public void recordMenuAccess(String userId, String menuId) {
        String key = RECENT_MENU_KEY_PREFIX + userId;
        double score = System.currentTimeMillis();

        try {
            // Sorted Set에 추가 (동일 menuId가 있으면 score만 업데이트)
            redisTemplate.opsForZSet().add(key, menuId, score);

            // 최대 5개만 유지 (오래된 것 삭제)
            Long size = redisTemplate.opsForZSet().size(key);
            if (size != null && size > MAX_RECENT_MENUS) {
                // score가 낮은(오래된) 항목 삭제
                redisTemplate.opsForZSet().removeRange(key, 0, size - MAX_RECENT_MENUS - 1);
            }

            log.debug("[RecentMenu] 메뉴 접근 기록 - userId: {}, menuId: {}", userId, menuId);
        } catch (Exception e) {
            log.error("[RecentMenu] Redis 저장 실패 - userId: {}, menuId: {}", userId, menuId, e);
        }
    }

    /**
     * 최근 사용 메뉴 조회 (최대 5개)
     * @param userId 사용자 ID
     * @return 최근 사용 메뉴 목록
     */
    public List<UserDetailResponse.RecentMenuResponse> getRecentMenus(String userId) {
        String key = RECENT_MENU_KEY_PREFIX + userId;
        List<UserDetailResponse.RecentMenuResponse> result = new ArrayList<>();

        try {
            // score 내림차순으로 조회 (최근 접근 순)
            Set<ZSetOperations.TypedTuple<String>> menuSet =
                    redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, MAX_RECENT_MENUS - 1);

            if (menuSet == null || menuSet.isEmpty()) {
                log.debug("[RecentMenu] 최근 메뉴 없음 - userId: {}", userId);
                return result;
            }

            for (ZSetOperations.TypedTuple<String> tuple : menuSet) {
                String menuId = tuple.getValue();
                Double score = tuple.getScore();

                if (menuId == null) continue;

                // DB에서 메뉴 정보 조회
                MenuDTO.MenuItem menuItem = menuMapper.selectMenuById(menuId);
                if (menuItem == null) continue;

                // timestamp를 날짜 문자열로 변환
                String lastAccessDt = "";
                if (score != null) {
                    LocalDateTime dt = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(score.longValue()),
                            ZoneId.systemDefault()
                    );
                    lastAccessDt = dt.format(FORMATTER);
                }

                result.add(UserDetailResponse.RecentMenuResponse.builder()
                        .menuId(menuId)
                        .menuNm(menuItem.getMenuNm())
                        .menuPath(menuItem.getMenuUrl())
                        .menuIcon(menuItem.getMenuIcon())
                        .lastAccessDt(lastAccessDt)
                        .accessCount(null) // accessCount는 별도 관리 필요 시 구현
                        .build());
            }

            log.debug("[RecentMenu] 최근 메뉴 조회 - userId: {}, count: {}", userId, result.size());
        } catch (Exception e) {
            log.error("[RecentMenu] Redis 조회 실패 - userId: {}", userId, e);
        }

        return result;
    }

    /**
     * 사용자의 최근 메뉴 기록 삭제
     * @param userId 사용자 ID
     */
    public void clearRecentMenus(String userId) {
        String key = RECENT_MENU_KEY_PREFIX + userId;
        try {
            redisTemplate.delete(key);
            log.debug("[RecentMenu] 최근 메뉴 삭제 - userId: {}", userId);
        } catch (Exception e) {
            log.error("[RecentMenu] Redis 삭제 실패 - userId: {}", userId, e);
        }
    }
}
