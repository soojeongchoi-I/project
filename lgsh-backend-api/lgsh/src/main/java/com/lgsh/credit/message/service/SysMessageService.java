package com.lgsh.credit.message.service;

import com.lgsh.credit.message.dto.MessageRequest;
import com.lgsh.credit.message.dto.MessageResponse;
import com.lgsh.credit.message.mapper.SysMessageMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 시스템 메시지 관리 서비스
 * SP 호출 방식
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMessageService {

    private final SysMessageMapper sysMessageMapper;

    private static final String DEFAULT_LANG_CODE = "KO";

    /**
     * 메시지 목록 조회
     * @param langCode 언어 코드 (필수)
     * @param msgType 메시지 유형 (ERROR/SUCCESS/WARNING/INFO)
     * @param searchKeyword 검색어 (코드, 메시지 내용)
     * @param useYn 사용여부
     * @param page 페이지 번호 (0부터)
     * @param size 페이지 크기
     * @return 메시지 목록 및 총 개수
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMessageList(String langCode, String msgType, String searchKeyword, String useYn, int page, int size) {
        log.info("[Message] 목록 조회 - langCode: {}, msgType: {}, searchKeyword: {}, useYn: {}, page: {}, size: {}",
                langCode, msgType, searchKeyword, useYn, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("langCode", langCode != null ? langCode : DEFAULT_LANG_CODE);
        params.put("msgType", msgType);
        params.put("searchKeyword", searchKeyword);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        sysMessageMapper.callGetMessageList(params);

        // 결과 추출
        List<MessageResponse> content = (List<MessageResponse>) params.get("result");
        Number totalCount = (Number) params.get("totalCount");

        Map<String, Object> result = new HashMap<>();
        result.put("content", content != null ? content : List.of());
        result.put("totalCount", totalCount != null ? totalCount.intValue() : 0);

        log.info("[Message] 목록 조회 완료 - 조회건수: {}, 총건수: {}",
                content != null ? content.size() : 0, totalCount);
        return result;
    }

    /**
     * 메시지 단건 조회
     * @param msgCode 메시지 코드
     * @param langCode 언어 코드
     * @return 메시지 정보
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public MessageResponse getMessage(String msgCode, String langCode) {
        log.info("[Message] 단건 조회 - msgCode: {}, langCode: {}", msgCode, langCode);

        Map<String, Object> params = new HashMap<>();
        params.put("msgCode", msgCode);
        params.put("langCode", langCode != null ? langCode : DEFAULT_LANG_CODE);

        // SP 호출
        sysMessageMapper.callGetMessageDetail(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Message] 메시지 코드 없음 - msgCode: {}, langCode: {}", msgCode, langCode);
            throw new BusinessException(ErrorCode.MESSAGE_NOT_FOUND);
        }

        List<MessageResponse> resultList = (List<MessageResponse>) params.get("result");
        if (resultList == null || resultList.isEmpty()) {
            log.error("[Message] 메시지 조회 결과 없음 - msgCode: {}, langCode: {}", msgCode, langCode);
            throw new BusinessException(ErrorCode.MESSAGE_NOT_FOUND);
        }

        return resultList.get(0);
    }

    /**
     * 메시지 등록
     * @param request 등록 요청
     * @param regUserId 등록자 ID
     */
    @Transactional
    public void createMessage(MessageRequest request, String regUserId) {
        log.info("[Message] 등록 - msgCode: {}, langCode: {}, regUserId: {}",
                request.getMsgCode(), request.getLangCode(), regUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("msgCode", request.getMsgCode());
        params.put("langCode", request.getLangCode() != null ? request.getLangCode() : DEFAULT_LANG_CODE);
        params.put("msgType", request.getMsgType());
        params.put("msgCategory", request.getMsgCategory());
        params.put("msgTitle", request.getMsgTitle());
        params.put("msgDesc", request.getMsgDesc());
        params.put("msgParams", request.getMsgParams());
        params.put("displayLocation", request.getDisplayLocation());
        params.put("relatedUrl", request.getRelatedUrl());
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("regUserId", regUserId);

        // SP 호출
        sysMessageMapper.callInsertMessage(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Message] 등록 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode.intValue() == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_MESSAGE);
            }
            throw new BusinessException(ErrorCode.MESSAGE_CREATE_FAILED);
        }

        log.info("[Message] 등록 완료 - msgCode: {}, langCode: {}", request.getMsgCode(), request.getLangCode());
    }

    /**
     * 메시지 수정
     * @param msgCode 메시지 코드
     * @param langCode 언어 코드
     * @param request 수정 요청
     * @param updUserId 수정자 ID
     */
    @Transactional
    public void updateMessage(String msgCode, String langCode, MessageRequest request, String updUserId) {
        log.info("[Message] 수정 - msgCode: {}, langCode: {}, updUserId: {}", msgCode, langCode, updUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("msgCode", msgCode);
        params.put("langCode", langCode != null ? langCode : DEFAULT_LANG_CODE);
        params.put("msgType", request.getMsgType());
        params.put("msgCategory", request.getMsgCategory());
        params.put("msgTitle", request.getMsgTitle());
        params.put("msgDesc", request.getMsgDesc());
        params.put("msgParams", request.getMsgParams());
        params.put("displayLocation", request.getDisplayLocation());
        params.put("relatedUrl", request.getRelatedUrl());
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("updUserId", updUserId);

        // SP 호출
        sysMessageMapper.callUpdateMessage(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Message] 수정 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode.intValue() == -2) {
                throw new BusinessException(ErrorCode.MESSAGE_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.MESSAGE_UPDATE_FAILED);
        }

        log.info("[Message] 수정 완료 - msgCode: {}, langCode: {}", msgCode, langCode);
    }

    /**
     * 메시지 삭제
     * @param msgCode 메시지 코드
     * @param langCode 언어 코드
     * @param delUserId 삭제자 ID
     */
    @Transactional
    public void deleteMessage(String msgCode, String langCode, String delUserId) {
        log.info("[Message] 삭제 - msgCode: {}, langCode: {}, delUserId: {}", msgCode, langCode, delUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("msgCode", msgCode);
        params.put("langCode", langCode != null ? langCode : DEFAULT_LANG_CODE);
        params.put("delUserId", delUserId);

        // SP 호출
        sysMessageMapper.callDeleteMessage(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Message] 삭제 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode.intValue() == -2) {
                throw new BusinessException(ErrorCode.MESSAGE_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.MESSAGE_DELETE_FAILED);
        }

        log.info("[Message] 삭제 완료 - msgCode: {}, langCode: {}", msgCode, langCode);
    }
}
