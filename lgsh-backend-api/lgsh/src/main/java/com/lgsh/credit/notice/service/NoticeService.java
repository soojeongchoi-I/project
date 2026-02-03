package com.lgsh.credit.notice.service;

import com.lgsh.credit.notice.dto.NoticeDTO;
import com.lgsh.credit.notice.mapper.NoticeMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoticeService {

    private final NoticeMapper noticeMapper;

    /**
     * 공지사항 목록 조회 (SP_NOTICE_GET_LIST)
     */
    @Transactional(readOnly = true)
    public com.lgsh.global.common.response.PageResponse<NoticeDTO.Response> getNoticeList(String keyword, int page,
            int size) {
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", keyword);
        params.put("lvl", null); // 필요시 파라미터로 받을 수 있음
        params.put("page", page);
        params.put("size", size);
        params.put("size", size);

        log.info("Fetching notice list with params: {}", params);

        // SP 호출
        try {
            noticeMapper.selectNoticeList(params);
        } catch (Exception e) {
            log.error("Error calling SP_NOTICE_GET_LIST", e);
            throw e;
        }

        // SP 결과 추출
        @SuppressWarnings("unchecked")
        List<NoticeDTO.Response> content = (List<NoticeDTO.Response>) params.get("oCursor");

        Object totalCountObj = params.get("oTotalCount");
        Integer totalCount = 0;

        if (totalCountObj instanceof Number) {
            totalCount = ((Number) totalCountObj).intValue();
        } else if (totalCountObj != null) {
            try {
                totalCount = Integer.parseInt(totalCountObj.toString());
            } catch (NumberFormatException e) {
                totalCount = 0;
            }
        }

        if (content == null) {
            content = List.of();
        }
        log.info("Notice List Result - Size: {}, TotalCount: {}", content.size(), totalCount);

        return com.lgsh.global.common.response.PageResponse.of(content, totalCount, page, size);
    }

    /**
     * 공지사항 상세 조회 (조회수 증가 포함)
     */
    @Transactional
    public NoticeDTO.Response getNoticeDetail(String noticeId) {
        // 0. ID 공백 제거 및 로깅
        String trimmedId = (noticeId != null) ? noticeId.trim() : "";
        log.info("Fetching detail for noticeId: '{}' (Original: '{}')", trimmedId, noticeId);

        Long parsedId;
        try {
            parsedId = Long.parseLong(trimmedId);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE);
        }

        // 1. 조회수 증가
        noticeMapper.incrementViewCount(parsedId);

        // 2. 상세 조회
        Map<String, Object> params = new HashMap<>();
        params.put("noticeId", parsedId);

        noticeMapper.selectNoticeDetail(params);

        @SuppressWarnings("unchecked")
        List<NoticeDTO.Response> result = (List<NoticeDTO.Response>) params.get("oCursor");

        log.info("Detail result size: {}", (result != null ? result.size() : "null"));

        return (result != null && !result.isEmpty()) ? result.get(0) : null;
    }

    /**
     * 공지사항 등록 (Admin)
     */
    @Transactional
    public void createNotice(NoticeDTO.CreateRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("title", request.getTitle());
        params.put("content", request.getContent());
        params.put("lvl", request.getLvl());
        params.put("pinYn", request.getPinYn());
        params.put("useYn", request.getUseYn());
        params.put("startDt", request.getStartDt() != null ? request.getStartDt().replace("-", "") : null);
        params.put("endDt", request.getEndDt() != null ? request.getEndDt().replace("-", "") : null);
        params.put("regUserId", request.getRegUserId());

        noticeMapper.insertNotice(params);

        // 결과 확인 (필요시)
        String resultCode = (String) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (!"SUCCESS".equals(resultCode)) {
            log.error("Notice creation failed: {}", resultMsg);
            throw new BusinessException(ErrorCode.NOTICE_CREATE_FAILED);
        }
    }

    /**
     * 공지사항 수정 (Admin)
     */
    @Transactional
    public void updateNotice(String noticeId, NoticeDTO.UpdateRequest request) {
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("noticeId", Long.parseLong(noticeId));
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE);
        }
        params.put("title", request.getTitle());
        params.put("content", request.getContent());
        params.put("lvl", request.getLvl());
        params.put("pinYn", request.getPinYn());
        params.put("useYn", request.getUseYn());
        params.put("startDt", request.getStartDt() != null ? request.getStartDt().replace("-", "") : null);
        params.put("endDt", request.getEndDt() != null ? request.getEndDt().replace("-", "") : null);
        params.put("updUserId", request.getUpdUserId());

        noticeMapper.updateNoticeWithId(params);

        // 결과 확인 (필요시)
        String resultCode = (String) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (!"SUCCESS".equals(resultCode)) {
            log.error("Notice update failed: {}", resultMsg);
            throw new BusinessException(ErrorCode.NOTICE_UPDATE_FAILED);
        }
    }

    /**
     * 공지사항 삭제 (Admin - 논리 삭제)
     */
    @Transactional
    public void deleteNotice(String noticeId) {
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("noticeId", Long.parseLong(noticeId));
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE);
        }

        noticeMapper.deleteNotice(params);

        // 결과 확인
        String resultCode = (String) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (!"SUCCESS".equals(resultCode)) {
            log.error("Notice deletion failed: {}", resultMsg);
            throw new BusinessException(ErrorCode.NOTICE_DELETE_FAILED);
        }
    }
}
