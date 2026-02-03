package com.lgsh.credit.notice.controller;

import com.lgsh.credit.notice.dto.NoticeDTO;

import com.lgsh.credit.notice.service.NoticeService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * [API-NOTICE-LIST] 공지사항 목록 조회
     * GET /api/v1/notices
     */
    @GetMapping
    public ResponseEntity<ApiResponse<com.lgsh.global.common.response.PageResponse<NoticeDTO.Response>>> getNoticeList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

        log.info("[API] 공지사항 목록 조회 요청 - keyword: {}, page: {}, size: {}", keyword, page, size);

        com.lgsh.global.common.response.PageResponse<NoticeDTO.Response> pageResponse = noticeService
                .getNoticeList(keyword, page, size);

        return ResponseEntity.ok(ApiResponse.success("SUC_NOT_001", "공지사항 목록이 조회되었습니다.", pageResponse));
    }

    /**
     * [API-NOTICE-DETAIL] 공지사항 상세 조회
     * GET /api/v1/notices/{noticeId}
     */
    @GetMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeDTO.Response>> getNoticeDetail(@PathVariable("noticeId") String noticeId) {
        log.info("[API] 공지사항 상세 조회 요청: {}", noticeId);

        NoticeDTO.Response response = noticeService.getNoticeDetail(noticeId);
        return ResponseEntity.ok(ApiResponse.success("SUC_NOT_002", "공지사항 상세 정보가 조회되었습니다.", response));
    }
}
