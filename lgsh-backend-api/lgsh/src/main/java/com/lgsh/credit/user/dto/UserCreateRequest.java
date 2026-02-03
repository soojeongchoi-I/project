package com.lgsh.credit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * [User DTO] 신규 사용자 등록/수정 요청 객체
 * - 프론트엔드 필드명과 일치하도록 설계
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateRequest {

    @NotBlank(message = "사용자 아이디는 필수입니다.")
    @Size(min = 4, max = 50, message = "아이디는 4~50자 사이여야 합니다.")
    private String userId;

    @NotBlank(message = "사용자 이름은 필수입니다.")
    @Size(min = 2, max = 100, message = "이름은 2~100자 사이여야 합니다.")
    private String userNm;

    // 신규 등록 시에만 필수 (수정 시에는 null 허용)
    @Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$",
        message = "비밀번호는 8~20자이며, 영문/숫자/특수문자를 각각 1개 이상 포함해야 합니다."
    )
    private String userPwd;

    @NotBlank(message = "원청사는 필수입니다.")
    private String companyId;

    @NotBlank(message = "역할은 필수입니다.")
    private String roleId;

    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    @Pattern(regexp = "^$|^\\d{2,3}-\\d{3,4}-\\d{4}$", message = "올바른 전화번호 형식이 아닙니다. (예: 010-1234-5678)")
    private String telNo;

    private String useYn;
}