package com.lgsh.global.common.message.service;

import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.common.message.mapper.MessageMapper;
import com.lgsh.global.common.message.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Optional;

/**
 * [Message Service] 메시지 코드 조회 서비스
 * - DB에서 메시지 조회, 없으면 ErrorCode의 기본값 사용
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;

    private static final String DEFAULT_LANG_CODE = "KO";

    /**
     * 메시지 코드로 메시지 조회 (DB 우선, 없으면 fallback)
     * @param msgCode 메시지 코드
     * @param fallbackMessage ErrorCode의 기본 메시지
     * @return 메시지 내용
     */
    public String getMessage(String msgCode, String fallbackMessage) {
        return getMessage(msgCode, fallbackMessage, DEFAULT_LANG_CODE);
    }

    /**
     * 메시지 코드로 메시지 조회 (언어 지정)
     * @param msgCode 메시지 코드
     * @param fallbackMessage ErrorCode의 기본 메시지
     * @param langCode 언어 코드
     * @return 메시지 내용
     */
    public String getMessage(String msgCode, String fallbackMessage, String langCode) {
        try {
            Optional<MessageVO> messageVO = messageMapper.findByMsgCode(msgCode, langCode);

            if (messageVO.isPresent()) {
                log.debug("[Message] DB 메시지 사용 - code: {}, msg: {}", msgCode, messageVO.get().getMsgDesc());
                return messageVO.get().getMsgDesc();
            }

            log.debug("[Message] DB 메시지 없음, fallback 사용 - code: {}, msg: {}", msgCode, fallbackMessage);
            return fallbackMessage;

        } catch (Exception e) {
            // DB 조회 실패 시 fallback 메시지 사용
            log.warn("[Message] DB 조회 실패, fallback 사용 - code: {}, error: {}", msgCode, e.getMessage());
            return fallbackMessage;
        }
    }

    /**
     * 메시지 코드로 메시지 조회 (파라미터 치환)
     * @param msgCode 메시지 코드
     * @param fallbackMessage ErrorCode의 기본 메시지
     * @param params 파라미터 (메시지 내 {0}, {1} 등 치환)
     * @return 메시지 내용
     */
    public String getMessage(String msgCode, String fallbackMessage, Object... params) {
        String message = getMessage(msgCode, fallbackMessage, DEFAULT_LANG_CODE);

        if (params != null && params.length > 0) {
            try {
                return MessageFormat.format(message, params);
            } catch (Exception e) {
                log.warn("[Message] 파라미터 치환 실패 - msg: {}, error: {}", message, e.getMessage());
                return message;
            }
        }
        return message;
    }

    /**
     * ErrorCode로 메시지 조회 (간편 메서드)
     * @param errorCode ErrorCode enum
     * @return 메시지 내용
     */
    public String getMessage(ErrorCode errorCode) {
        return getMessage(errorCode.getCode(), errorCode.getMessage());
    }

    /**
     * ErrorCode로 메시지 조회 (파라미터 치환)
     * @param errorCode ErrorCode enum
     * @param params 파라미터
     * @return 메시지 내용
     */
    public String getMessage(ErrorCode errorCode, Object... params) {
        return getMessage(errorCode.getCode(), errorCode.getMessage(), params);
    }
}
