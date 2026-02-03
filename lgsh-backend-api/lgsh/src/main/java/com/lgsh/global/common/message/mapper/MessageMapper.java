package com.lgsh.global.common.message.mapper;

import com.lgsh.global.common.message.vo.MessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

/**
 * [Message Mapper] TB_SYS_MESSAGE 테이블 접근 인터페이스
 */
@Mapper
public interface MessageMapper {

    /**
     * 메시지 코드로 메시지 조회
     * @param msgCode 메시지 코드
     * @param langCode 언어 코드 (기본값: KO)
     * @return 메시지 정보
     */
    Optional<MessageVO> findByMsgCode(@Param("msgCode") String msgCode,
                                       @Param("langCode") String langCode);
}
