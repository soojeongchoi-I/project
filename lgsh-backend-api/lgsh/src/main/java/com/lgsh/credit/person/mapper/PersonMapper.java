package com.lgsh.credit.person.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.lgsh.credit.person.vo.PersonVo;
import java.util.List;
import java.util.Map;

@Mapper
public interface PersonMapper {
    void registerPerson(PersonVo vo);

    void updatePerson(PersonVo vo);

    void deletePerson(PersonVo vo); // using VO to pass ID and UserID

    void selectPersonList(Map<String, Object> params); // OUT cursor mapping

    // PERSON-003: 360 View Detail
    void getPersonDetail(Map<String, Object> params);

    // PERSON-003: Score History
    void getScoreHistory(Map<String, Object> params);

    // Credit evaluation target list
    void selectCreditEvaluationTargetList(Map<String, Object> params);
}
