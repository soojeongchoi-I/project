package com.lgsh.credit.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 메시지 등록/수정 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {

    /**
     * 메시지 코드 (등록 시 필수)
     */
    @NotBlank(message = "메시지 코드는 필수입니다.")
    @Size(max = 20, message = "메시지 코드는 20자 이내로 입력해주세요.")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "메시지 코드는 영문 대문자, 숫자, 언더스코어만 사용 가능합니다.")
    private String msgCode;

    /**
     * 언어 코드 (KO, EN 등)
     */
    @NotBlank(message = "언어 코드는 필수입니다.")
    @Size(max = 4, message = "언어 코드는 4자 이내로 입력해주세요.")
    private String langCode;

    /**
     * 메시지 유형 (ERROR/SUCCESS/WARNING/INFO)
     */
    @NotBlank(message = "메시지 유형은 필수입니다.")
    @Pattern(regexp = "^(ERROR|SUCCESS|WARNING|INFO)$", message = "메시지 유형은 ERROR, SUCCESS, WARNING, INFO 중 하나여야 합니다.")
    private String msgType;

    /**
     * 메시지 내용
     */
    @NotBlank(message = "메시지 내용은 필수입니다.")
    @Size(max = 2000, message = "메시지 내용은 2000자 이내로 입력해주세요.")
    private String msgDesc;

    /**
     * 메시지 카테고리
     */
    @Size(max = 50, message = "카테고리는 50자 이내로 입력해주세요.")
    private String msgCategory;

    /**
     * 메시지 제목
     */
    @Size(max = 200, message = "메시지 제목은 200자 이내로 입력해주세요.")
    private String msgTitle;

    /**
     * 파라미터 목록 (설명용)
     */
    @Size(max = 500, message = "파라미터 목록은 500자 이내로 입력해주세요.")
    private String msgParams;

    /**
     * 표시 위치
     */
    @Size(max = 50, message = "표시 위치는 50자 이내로 입력해주세요.")
    private String displayLocation;

    /**
     * 관련 URL
     */
    @Size(max = 200, message = "관련 URL은 200자 이내로 입력해주세요.")
    private String relatedUrl;

    /**
     * 사용여부
     */
    @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N이어야 합니다.")
    private String useYn;
}
