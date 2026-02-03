package com.lgsh.credit.message.controller;

import com.lgsh.credit.message.dto.MessageRequest;
import com.lgsh.credit.message.dto.MessageResponse;
import com.lgsh.credit.message.service.SysMessageService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 시스템 메시지 관리 Controller
 * REST API 엔드포인트: /api/v1/admin/messages
 * 다국어 지원 (LANG_CODE)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/messages")
@RequiredArgsConstructor
public class SysMessageController {

    private final SysMessageService sysMessageService;

    /**
     * 메시지 목록 조회
     * GET /api/v1/admin/messages?langCode={langCode}&msgType={msgType}&searchKeyword={searchKeyword}&useYn={useYn}&page={page}&size={size}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMessageList(
            @RequestParam(required = false, defaultValue = "KO") String langCode,
            @RequestParam(required = false) String msgType,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/admin/messages - langCode: {}, msgType: {}, searchKeyword: {}, useYn: {}, page: {}, size: {}",
                langCode, msgType, searchKeyword, useYn, page, size);

        Map<String, Object> result = sysMessageService.getMessageList(langCode, msgType, searchKeyword, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_MSG_001", "메시지 목록 조회 성공", result)
        );
    }

    /**
     * 메시지 단건 조회
     * GET /api/v1/admin/messages/{msgCode}?langCode={langCode}
     */
    @GetMapping("/{msgCode}")
    public ResponseEntity<ApiResponse<MessageResponse>> getMessage(
            @PathVariable String msgCode,
            @RequestParam(required = false, defaultValue = "KO") String langCode
    ) {
        log.info("[API] GET /api/v1/admin/messages/{} - langCode: {}", msgCode, langCode);

        MessageResponse response = sysMessageService.getMessage(msgCode, langCode);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_MSG_002", "메시지 조회 성공", response)
        );
    }

    /**
     * 메시지 등록
     * POST /api/v1/admin/messages
     * Request Body에 langCode 포함
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createMessage(
            @Valid @RequestBody MessageRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/admin/messages - msgCode: {}, langCode: {}",
                request.getMsgCode(), request.getLangCode());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysMessageService.createMessage(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_MSG_003", "메시지 등록 성공"));
    }

    /**
     * 메시지 수정
     * PUT /api/v1/admin/messages/{msgCode}?langCode={langCode}
     */
    @PutMapping("/{msgCode}")
    public ResponseEntity<ApiResponse<Void>> updateMessage(
            @PathVariable String msgCode,
            @RequestParam(required = false, defaultValue = "KO") String langCode,
            @Valid @RequestBody MessageRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/admin/messages/{} - langCode: {}", msgCode, langCode);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysMessageService.updateMessage(msgCode, langCode, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_MSG_004", "메시지 수정 성공")
        );
    }

    /**
     * 메시지 삭제
     * DELETE /api/v1/admin/messages/{msgCode}?langCode={langCode}
     */
    @DeleteMapping("/{msgCode}")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @PathVariable String msgCode,
            @RequestParam(required = false, defaultValue = "KO") String langCode,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/admin/messages/{} - langCode: {}", msgCode, langCode);

        String delUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysMessageService.deleteMessage(msgCode, langCode, delUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_MSG_005", "메시지 삭제 성공")
        );
    }
}
