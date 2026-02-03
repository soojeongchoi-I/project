package com.lgsh.credit.notice.controller;

import com.lgsh.credit.notice.dto.NoticeDTO;
import com.lgsh.credit.notice.service.NoticeService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/notices")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

    /**
     * Admin Notice list
     * GET /api/v1/admin/notices
     */
    @GetMapping
    public ResponseEntity<ApiResponse<com.lgsh.global.common.response.PageResponse<NoticeDTO.Response>>> getNoticeList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        com.lgsh.global.common.response.PageResponse<NoticeDTO.Response> pageResponse =
                noticeService.getNoticeList(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success("SUC_NOT_001", "Notice list fetched.", pageResponse));
    }

    /**
     * Admin Notice detail
     * GET /api/v1/admin/notices/{noticeId}
     */
    @GetMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeDTO.Response>> getNoticeDetail(
            @PathVariable("noticeId") String noticeId) {
        NoticeDTO.Response response = noticeService.getNoticeDetail(noticeId);
        return ResponseEntity.ok(ApiResponse.success("SUC_NOT_002", "Notice detail fetched.", response));
    }

    /**
     * 공지사항 등록
     */
    @PostMapping
    public ApiResponse<Void> createNotice(@RequestBody NoticeDTO.CreateRequest request) {
        // TODO: Context에서 실제 UserID 추출 필요 (현재는 Mocking 또는 DTO에 포함 가정)
        // 여기서는 DTO에 이미 regUserId가 포함되어 있다고 가정하거나,
        // 컨트롤러에서 setter로 주입해 줄 수 있음.
        if (request.getRegUserId() == null) {
            request.setRegUserId("ADMIN"); // Fallback for testing
        }

        noticeService.createNotice(request);
        return ApiResponse.success(null);
    }

    /**
     * 공지사항 수정
     */
    @PutMapping("/{noticeId}")
    public ApiResponse<Void> updateNotice(@PathVariable("noticeId") String noticeId,
            @RequestBody NoticeDTO.UpdateRequest request) {
        if (request.getUpdUserId() == null) {
            request.setUpdUserId("ADMIN");
        }
        noticeService.updateNotice(noticeId, request);
        return ApiResponse.success(null);
    }

    /**
     * 공지사항 삭제
     */
    @DeleteMapping("/{noticeId}")
    public ApiResponse<Void> deleteNotice(@PathVariable("noticeId") String noticeId) {
        noticeService.deleteNotice(noticeId);
        return ApiResponse.success(null);
    }
}
