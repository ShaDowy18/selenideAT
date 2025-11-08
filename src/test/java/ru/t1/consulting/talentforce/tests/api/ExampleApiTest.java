package ru.t1.consulting.talentforce.tests.api;

import ru.t1.consulting.talentforce.api.schema.comments.CommentAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesRespModel;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.comments.CommentsApiManager;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyApiManager;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_VACANCY;


@Api
public class ExampleApiTest {

    VacancyApiManager vacancyApiManager = new VacancyApiManager();
    CommentsApiManager commentsApi = new CommentsApiManager();
    String ourString = "~!@#$%^&(){}|:”>?<Ё!”№;%:?()/Ъ,/.,;’[]|'«»-";
    String ourUrl = "https://" + ourString + ".ru";


    void roleTest() {

        String roleName = "autotest";

//        String roleId = new Role().saveRole(roleName); new Role().commonRole(roleId);

        String roleId = new SQL().getIDUserRole("Рекрутер");
        new Recovery(userManager.createAdmin()).clearRedisCache();

        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                //эти поля обязательно заполнять (NonNull) ID роли
                .record(roleId)
                .returnRecord(roleId)
                //и указываем какие именно хотим поля изменить
                //допустим, хотим роль не могла удалять кандидатов
                .hrpacCandidatesDelete(CommonRolePermission.NOT.getValue())
                .hrpacCandidatesEdit(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                //но могла делать импорт
                .hrpacCandidatesImportCandidates(CommonRolePermission.INSTALL.getValue())
                //здесь мы заменяем "основное" полномочие на "дополнительное"
                .hrpacVacancyCancelPositions(ParticipantVacancyPermission.MANAGER_ID.getValue())
                //править и создавать вакансии
                .hrpacCandidatesCreate(CommonRolePermission.NOT_INSTALLED.getValue())
                .hrpacVacancyEdit(CommonRolePermission.NOT.getValue())
                .build();
        new Role(userManager.createAdmin()).editRole(roleId, recruiter);
        // если нам надо выбрать несколько параметров для одного пункта роли
//        new Role().editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][cancel_positions][]", ParticipantVacancyPermission.CREATED_BY_NAME.getValue());

//        new Role().deleteRole(roleId);
    }

    void vacancyTest() {
        UserModel user = sql.getSQLUsers().getAdmin();
        String idNameVacancy = sql.getSQLVacancies().getRandomTitleVacancy().getId();
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(
                idNameVacancy, ourString, 1, ourString, ourString, ourString, ourString, ourString, ourUrl);
        DataItem<VacancyAttributesRespModel> vacancy = vacancyApiManager.createVacancy(user, vacancyRequest);

        String id = vacancy.getId();
        VacancyAttributesRespModel model = vacancy.getAttributes();


        assertThat(model.getSalaryMax()).isEqualTo(10000);
        assertThat(model.getSalaryMin()).isEqualTo(1000);
        assertThat(model.getDemands()).isEqualTo("gnd.fjkvnsdkjfbns;bnsdf");

        System.out.println(id);
        DataItem<VacancyAttributesRespModel> getData = vacancyApiManager.getVacancy(user, id);

        vacancyApiManager.deleteVacancy(user, id);
    }

    void candidateTest() {

        Fio fio = gtd.getFullNameAutotest();
        String city = "ce01c067-3134-6471-7128-5e0a0d9bdb53";
        String sourceId = "1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22";
//        String resumeUrl = "https://Linkedin.com";
//        DataItem<CandidateAttributesRespModel> candidate = candidateApiManager.createCandidate(user, fio.lastName(), fio.firstName(), fio.middleName(),
//                LocalDate.parse("1986-03-15"), "MALE", city, "100000", "-99",
//                "net", "2", sourceId, resumeUrl, "Ведущий разработчик", "Russia");
//        System.out.println(candidate.getId());
//        candidateApiManager.deleteCandidate(user, candidate.getId());
    }


    void commentsTest() {
        UserModel user = sql.getSQLUsers().getAdmin();

        Fio fio = gtd.getFullNameAutotest();
        String city = "ce01c067-3134-6471-7128-5e0a0d9bdb53";
        String sourceId = "1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22";
        String resumeUrl = "https://Linkedin.com";
//        DataItem<CandidateAttributesRespModel> candidate = candidateApiManager.createCandidate(user, fio.lastName(), fio.firstName(), fio.middleName(),
//                LocalDate.parse("1986-03-15"), "MALE", city, "100000", "-99",
//                "net", "2", sourceId, resumeUrl, "Ведущий разработчик", "Russia");
        String idNameVacancy = sql.getSQLVacancies().getRandomTitleVacancy().getId();
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(
                idNameVacancy, ourString, 1, ourString, ourString, ourString, ourString, ourString, ourUrl);
        DataItem<VacancyAttributesRespModel> vacancy = vacancyApiManager.createVacancy(user, vacancyRequest);
//        DataItem<CommentAttributesRespModel> commentCandidate = commentsApi.createComment(user, "autotest", HRPAC_CANDIDATES, candidate.getId());
        DataItem<CommentAttributesRespModel> commentVacancy = commentsApi.createComment(user, "autotest", HRPAC_VACANCY, vacancy.getId());

    }

}
