package com.lgsh.credit.person.controller;

import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.lgsh.credit.person.service.PersonService;
import com.lgsh.credit.person.dto.PersonDto;
import com.lgsh.credit.person.dto.PersonDetailResponse;
import com.lgsh.credit.person.dto.ScoreHistoryResponse;
import com.lgsh.credit.person.dto.CreditEvaluationTargetResponse;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.common.response.PageResponse;
import java.util.List;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
public class PersonController {
    private final PersonService personService;

    // Î™©Î°ù Ï°∞Ìöå: GET /api/v1/persons
    @GetMapping
    public ApiResponse<List<PersonDto>> getPersonList(
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String personNm) {
        return personService.getPersonList(companyId, personNm);
    }

    // ?ÅÏÑ∏ Ï°∞Ìöå: GET /api/v1/persons/{personId}
    @GetMapping("/{personId}")
    public ApiResponse<PersonDto> getPersonDetail(@PathVariable String personId) {
        return personService.getPersonDetail(personId);
    }

    // 360 ?ÅÏÑ∏ Ï°∞Ìöå: GET /api/v1/persons/{personId}/detail
    @GetMapping("/{personId}/detail")
    public ApiResponse<PersonDetailResponse> getPersonDetail360(@PathVariable String personId) {
        return personService.getPersonDetail360(personId);
    }

    // ?êÏàò ?¥Î†•: GET /api/v1/persons/{personId}/history
    @GetMapping("/{personId}/history")
    public ApiResponse<PageResponse<ScoreHistoryResponse>> getScoreHistory(
            @PathVariable String personId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return personService.getScoreHistory(personId, page, size);
    }

    // Credit evaluation target list: GET /api/v1/persons/credit-targets
    @GetMapping("/credit-targets")
    public ApiResponse<PageResponse<CreditEvaluationTargetResponse>> getCreditEvaluationTargets(
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String personNm,
            @RequestParam(required = false) String personGrp,
            @RequestParam(required = false) String useYn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return personService.getCreditEvaluationTargets(companyId, personNm, personGrp, useYn, page, size);
    }

    // ?±Î°ù: POST /api/v1/persons
    @PostMapping
    public ApiResponse<PersonDto> registerPerson(@RequestBody PersonDto dto) {
        String userId = "SYSTEM";
        return personService.registerPerson(dto, userId);
    }

    // ?òÏ†ï: PUT /api/v1/persons/{personId}
    @PutMapping("/{personId}")
    public ApiResponse<Void> updatePerson(@PathVariable String personId, @RequestBody PersonDto dto) {
        String userId = "SYSTEM";
        return personService.updatePerson(personId, dto, userId);
    }

    // ??†ú: DELETE /api/v1/persons/{personId}
    @DeleteMapping("/{personId}")
    public ApiResponse<Void> deletePerson(@PathVariable String personId) {
        String userId = "SYSTEM";
        return personService.deletePerson(personId, userId);
    }
}
