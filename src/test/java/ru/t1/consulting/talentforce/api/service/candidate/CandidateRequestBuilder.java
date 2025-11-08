package ru.t1.consulting.talentforce.api.service.candidate;

import ru.t1.consulting.talentforce.api.schema.candidate.CandidateAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.response.Communication;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQLCandidates;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

public class CandidateRequestBuilder {

    public static CandidateAttributesReqModel createDefaultCandidateRequest(CandidateModel candidate) {

        return CandidateAttributesReqModel.builder()
                .lastName(candidate.getLast_name())
                .firstName(candidate.getFirst_name())
                .middleName(candidate.getMiddle_name())
                .birthDate(candidate.getBirth_date().toInstant().atOffset(ZoneOffset.UTC))
                .gender(candidate.getGender())
                .hrpacCitiesIdC(candidate.getHrpac_cities_id_c())
                .selfResponse(String.valueOf(mapBooleanToSmallint(candidate.getSelf_response())))
                .nationality(candidate.getNationality())
                .build();
    }

    public static CandidateAttributesReqModel createFullCandidateRequest(CandidateModel candidate) {
        return CandidateAttributesReqModel.builder()
                .lastName(candidate.getLast_name())
                .firstName(candidate.getFirst_name())
                .middleName(candidate.getMiddle_name())
                .birthDate(candidate.getBirth_date() == null ? null : OffsetDateTime.of(candidate.getBirth_date().toLocalDate(), LocalTime.NOON, ZoneOffset.UTC))
                .gender(candidate.getGender())
                .hrpacCitiesIdC(candidate.getHrpac_cities_id_c())
                .salary(candidate.getSalary() != null ? candidate.getSalary().toString() : null)
                .currencyId(candidate.getCurrency_id())
                .incomeType(candidate.getIncome_type())
                .experience(candidate.getExperience())
                .hrpacSourcesIdC(candidate.getHrpac_sources_id_c())
                .resumeUrl(candidate.getResume_url())
                .selfResponse(String.valueOf(mapBooleanToSmallint(candidate.getSelf_response())))
                .specialty(candidate.getSpecialty())
                .recognitionResumeId(candidate.getRecognition_resume_id())
                .nationality(candidate.getNationality())
                .aboutOneself(candidate.getAbout_oneself())
                .resumeDateUpd(candidate.getResume_date_upd() != null ?
                        candidate.getResume_date_upd().toInstant().atOffset(ZoneOffset.UTC) : null)
                .communications(createCommunicationsList(candidate.getId()))
                .build();
    }

    private static List<Communication> createCommunicationsList(String candidateId) {
        SQLCandidates sqlCandidates = new SQLCandidates();

        return sqlCandidates.getValueTypeCommunication(candidateId).stream()
                .flatMap(valueType -> sqlCandidates.getValuesCommunication(candidateId,
                                getMeansOfCommunicationByDbValue(valueType))
                        .stream()
                        .map(value -> Communication.builder()
                                .valueType(valueType)
                                .value(value)
                                .build()))
                .collect(Collectors.toList());
    }

    private static CandidateManager.MeansOfCommunication getMeansOfCommunicationByDbValue(String dbValue) {
        return Arrays.stream(CandidateManager.MeansOfCommunication.values())
                .filter(type -> type.getDbValue().equals(dbValue))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown communication type: " + dbValue));
    }
}