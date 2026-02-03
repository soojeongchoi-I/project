package com.lgsh.credit.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 로그인 시 받을 데이터(ID, PW)와 로그인 성공 시 돌려줄 데이터(Token)의 규격을 정의합니다.
 * [Auth DTO] 로그인 요청 객체 (Class Ver.)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "아이디를 입력해주세요.")
    private String userId;

    @NotBlank(message = "비밀번호를 입력해주세요.")
    private String password;
}