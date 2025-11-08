package ru.t1.consulting.talentforce.api.service.vacancy;

import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;

import java.util.List;

import static ru.t1.consulting.talentforce.TFProject.sql;

public class VacancyRequestBuilder {

    public static VacancyAttributesReqModel createDefaultVacancyRequest(String idNameVacancy, String vacancyUserName,
                                                                        Integer amount, String reasonForOpeningId,
                                                                        String officeAddress, String bonusAmount, String demands,
                                                                        String description, String vacancyUrl) {

        return VacancyAttributesReqModel.builder()
                .hrpacVacancyNamesIdC(idNameVacancy)
                .hrpacVacancyUserName(vacancyUserName)
                .amount(String.valueOf(amount))
                .reasonForOpeningId(reasonForOpeningId)
                .directionSection("auto_testing")
                .officeJob(1)
                .officeAdress(officeAddress)
                .currencyId(-99)
                .frequency(bonusAmount)
                .demands(demands)
                .description(description)
                .vacansyUrl(vacancyUrl)
                .build();
    }

    public static VacancyAttributesReqModel createDefaultVacancyRequest(VacancyModel vacancy) {

        return VacancyAttributesReqModel.builder()
                .hrpacVacancyNamesIdC(sql.getSQLVacancies().getVacancyNameId(vacancy.getName()))
                .hrpacVacancyUserName(vacancy.getName())
                .amount(String.valueOf(vacancy.getAmount()))
                .reasonForOpeningId(vacancy.getReason_for_opening_id())
                .directionSection("auto_testing")
                .officeJob(vacancy.isOffice_job() ? 1 : 0)
                .officeAdress(vacancy.getOffice_adress())
                .hrpacCitiesIdC(vacancy.getHrpac_cities_id_c())
                .currencyId(-99)
                .frequency(vacancy.getFrequency())
                .demands(vacancy.getDemands())
                .description(vacancy.getDescription())
                .amount(String.valueOf(vacancy.getAmount()))
                .vacansyUrl(vacancy.getVacansy_url())
                .stageTemplatesId(sql.getNameIdMainTemplate().getId())
                .build();
    }

    public static VacancyAttributesReqModel createFullVacancyRequest(VacancyModel vacancy) {

        return VacancyAttributesReqModel.builder()
                .hrpacVacancyNamesIdC(sql.getSQLVacancies().getVacancyNameId(vacancy.getName()))
                .hrpacVacancyUserName(vacancy.getName())
                .description(vacancy.getDescription())
                .hrpacBusinessUnitsIdC(vacancy.getHrpac_business_units_id_c())
                .projectIdC(vacancy.getProject_id_c())
                .hrpacCitiesIdC(vacancy.getHrpac_cities_id_c())
                .userIdC(vacancy.getUser_id_c())
                .userId1C(vacancy.getUser_id1_c())
                .salaryMin(String.valueOf(vacancy.getSalary_min()))
                .salaryMax(String.valueOf(vacancy.getSalary_max()))
                .currencyId(-99)
                .stackSkillsIds(List.of(vacancy.getStack()))
                .grade(vacancy.getGrade())
                .reasonForOpeningId(vacancy.getReason_for_opening_id())
                .hrpacVacancyDifficultyLevelId(vacancy.getHrpac_vacancy_difficulty_level_id())
                .officeJob(vacancy.isOffice_job() ? 1 : 0)
                .officeAdress(vacancy.getOffice_adress())
                .remoteJob(vacancy.isRemote_job() ? 1 : 0)
                .jobExperienceFrom(vacancy.getJob_experience_from())
                .jobExperienceTo(vacancy.getJob_experience_to())
                .frequency(vacancy.getFrequency())
                .externalCustomer(vacancy.isExternal_customer() ? 1 : 0)
                .demands(vacancy.getDemands())
                .externalCustomerContact(vacancy.getExternal_customer_contact())
                .lineManagerId(vacancy.getLine_manager_id())
                .directionSection(vacancy.getDirection_section())
                .publication(vacancy.isPublication() ? 1 : 0)
                .templateId(vacancy.getTemplate_id())
                .amount(String.valueOf(vacancy.getAmount()))
                .vacansyUrl(vacancy.getVacansy_url())
                .stageTemplatesId(sql.getNameIdMainTemplate().getId())
                .build();
    }
}