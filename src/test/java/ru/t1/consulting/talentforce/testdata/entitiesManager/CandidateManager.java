package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.*;
import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

/**
 * Класс для создания и управления кандидатом
 */
public class CandidateManager extends DatabaseConnectionManager {

    private final LocalDate currentDate = LocalDate.now();


    /**
     * Создание кандидата с пользователем "Рекрутер"
     */
    public CandidateModel createCandidate() {
        return createCandidate("1");
    }

    /**
     * Создание кандидата по userModel
     */
    public CandidateModel createCandidate(UserModel user) {
        return createCandidate(user.getId());
    }

    /**
     * Функция создания кандидата с полностью заполненными полями
     *
     * @return idCandidate - сгенерированный ID кандидата
     */
    public CandidateModel createCandidateModel() {
        int number = sql.getSQLCandidates().getTotalCandidatesCount() + 1;
        Fio fio = gtd.getFullNameAutotest();
        SQL.NameId city = sql.getRandomCities();
        return CandidateModel.builder()
                .name(fio.getFullName())
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .last_name(fio.lastName())
                .first_name(fio.firstName())
                .middle_name(fio.middleName())
                .deleted(false)
                .birth_date(Date.valueOf(LocalDate.now().minusYears(gtd.getRandomAge())))
                .gender(gtd.getGender(fio.middleName(), false))
                .hrpac_cities_id_c(city.getId())
                .photo("MichaelScott.png")
                .salary(BigDecimal.valueOf(gtd.getSalary()))
                .currency_id("-99")
                .last_work("Т1 Консалтинг")
                .last_post("Специалист по автотестированию")
                .experience("2")
                .resume_date_upd(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .resume_text("Автотестовый кандидат")
                .hrpac_sources_id_c("4ed45937-d44a-2f32-ba72-5da47798645a")
                .resume_url("https://globalcareer.ru/")
                .self_response(false)
                .specialty("Стажёр-разработчик")
                .candidates_number(number)
                .telegram_checked(false)
//                .pd_status("not_sent")
                .first_letter_of_ln(String.valueOf(fio.firstName().charAt(0)))
                .about_oneself("Если драка неизбежна, бить надо первым")
                .nationality("RUSSIA")
                .city(city.getName())
                .build();
    }

    /**
     * Создание кандидата с обязательными полями
     */
    public CandidateModel createCandidateWithRequiredFields(UserModel user) {
        String userId = user.getId();
        String idCandidate = gtd.generateRowId();
        String candidateName = gtd.getRandomFirstName();
        int number = sql.getSQLCandidates().getTotalCandidatesCount() + 1;
        CandidateModel candidateModel = CandidateModel.builder()
                .id(idCandidate)
                .name(candidateName)
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .modified_user_id(userId)
                .created_by(userId)
                .first_name(candidateName)
                .deleted(false)
                .gender(null)
                .self_response(false)
                .candidates_number(number)
                .telegram_checked(false)
                .build();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates (id,name,date_entered,date_modified,modified_user_id,created_by,
                            deleted,first_name,gender,self_response,candidates_number,telegram_checked)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,
                            :deleted,:first_name,:gender,:self_response,:candidates_number,:telegram_checked)""")
                    .bind(candidateModel)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированного кандидата: " + idCandidate);
        return sql.getSQLCandidates().getCandidateByID(idCandidate);
    }

    @Step("Создание кандидата")
    public CandidateModel createCandidateWithoutResume(String candidateAuthorId) {
        String idCandidate = gtd.generateRowId();
        CandidateModel candidateModel = createCandidateModel();
        candidateModel.setId(idCandidate);
        candidateModel.setModified_user_id(candidateAuthorId);
        candidateModel.setCreated_by(candidateAuthorId);
        int number = candidateModel.getCandidates_number();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates (id,name,date_entered,date_modified,modified_user_id,created_by,
                            deleted,last_name,first_name,middle_name,birth_date,gender,photo,self_response,
                            candidates_number,telegram_checked,first_letter_of_ln,nationality, city)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,
                            :last_name,:first_name,:middle_name,:birth_date,:gender,:photo,:self_response,
                            :candidates_number,:telegram_checked,:first_letter_of_ln,:nationality,:city)""")
                    .bind(candidateModel)
                    .executeUpdate();
            connection.commit();
        }
        //эта хрень, чтобы не создавались кандидаты с одинаковыми номерами
        List<String> candidates = sql.getSQLCandidates().getListCandidatesIdWithNumber(number);
        List<Integer> numbers = new ArrayList<>(candidates.size());
        for (int i = 0; i < candidates.size(); i++) {
            numbers.add(i, number + i);
            sql.getSQLCandidates().setNumber((numbers.get(i)), candidates.get(i));
        }
        number = sql.getSQLCandidates().getCandidateByID(idCandidate).getCandidates_number();
        String email = gtd.generateRealEmail(String.valueOf(number));
        addMeanOfCommunication(candidateModel, PHONE_NUMBER);
        addMeanOfCommunication(candidateModel, EMAIL, email);
        addMeanOfCommunication(candidateModel, TELEGRAM);
        addMeanOfCommunication(candidateModel, SKYPE);
        addMeanOfCommunication(candidateModel, SITE);
        addMeanOfCommunication(candidateModel, LINKED_IN);
        addMeanOfCommunication(candidateModel, FACEBOOK);
        addMeanOfCommunication(candidateModel, HABR);
        return sql.getSQLCandidates().getCandidateByID(idCandidate);
    }

    public CandidateModel createCandidate(final String idUser) {
        CandidateModel candidate = createCandidateWithoutResume(idUser);
        addResume(candidate.getId(), idUser);
        addSkill(candidate.getId());
        addSkill(candidate.getId());
        addRandomTag(candidate.getId());
        addRandomTag(candidate.getId());
//        addDocument(idCandidate); //todo костыль для редизайна
//        addComment(idCandidate,false);
//        addComment(idCandidate,true); //todo добавлять коммент через API
        addBotMessage(candidate.getId(), "Тестовое сообщение!", 0);
        addDetailExperience(candidate.getId());
        testMessageForHistory(candidate.getId(), idUser);
        sql.setLoginLKK(candidate);
        sql.setPasswordLKK(candidate.getId(), "1");
        addEducation(candidate.getId());
        addLanguageProficiency(candidate.getId());
        addSkillTraining(candidate.getId());
        System.out.println("ID сгенерированного кандидата: " + candidate.getId());
        return sql.getSQLCandidates().getCandidateByID(candidate.getId());
    }


    /**
     * Создание кандидата с обязательными полями
     */
    public CandidateModel createCandidateForDeduplication(UserModel user) {
        String idCandidate = gtd.generateRowId();
        String userId = user.getId();
        CandidateModel candidateModel = createCandidateModel();
        candidateModel.setId(idCandidate);
        candidateModel.setModified_user_id(userId);
        candidateModel.setCreated_by(userId);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates (id,name,date_entered,date_modified,modified_user_id,created_by,
                            deleted,last_name,first_name,middle_name,birth_date,gender,photo,self_response,
                            candidates_number,telegram_checked,first_letter_of_ln,nationality, city)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,
                            :last_name,:first_name,:middle_name,:birth_date,:gender,:photo,:self_response,
                            :candidates_number,:telegram_checked,:first_letter_of_ln,:nationality,:city)""")
                    .bind(candidateModel)
                    .executeUpdate();
            connection.commit();
        }
        addMeanOfCommunication(candidateModel, PHONE_NUMBER);
        addMeanOfCommunication(candidateModel, TELEGRAM);
        System.out.println("ID сгенерированного кандидата: " + idCandidate);
        return sql.getSQLCandidates().getCandidateByID(idCandidate);
    }

    @Step("Создание дубля для кандидата по \"Фамилия + Имя + Телефон\"")
    public CandidateModel createDuplicateForCandidate(UserModel user, CandidateModel candidate) {
        CandidateModel duplicate = createCandidateWithRequiredFields(user);
        sql.getSQLCandidates().setCandidateFIO(candidate, duplicate);
        addMeanOfCommunication(duplicate, PHONE_NUMBER, sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER));
        System.out.println("ID сгенерированного кандидата для дедубликации: " + duplicate.getId());
        return sql.getSQLCandidates().getCandidateByID(duplicate.getId());
    }

    @Step("Прикрепление кандидата к вакансии")
    public SelectionStage addCandidateToVacancy(final String idCandidate, final String idVacancy, final String userID) {
        List<String> listStages = sql.getSQLSelectionStage().getListSelectionStages(idVacancy).stream().map(SQL.NameId::getId).toList();
        boolean thisStage = true;
        Timestamp dateStage = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_vacancy_hrpac_candidates_1 (id,date_modified,deleted,hrpac_vacancy_id,hrpac_candidates_id)
                            values (gen_random_uuid(),CURRENT_TIMESTAMP,0,:idVacancy,:idCandidate)""")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idCandidate", idCandidate)
                    .executeUpdate();
            for (int i = 1; i < listStages.size() + 1; i++) {
                if (i > 1) {
                    thisStage = false;
                    dateStage = null;
                }
                connection.createQuery("""
                                INSERT INTO hrpac_selection_stage_candidates_1 (id,date_modified,deleted,
                                hrpac_selection_stage_id,hrpac_candidates_id,hrpac_vacancy_id,sort,done,this_stage,
                                date_start_stage, date_entered, modified_user_id, created_by, may_be_attached, user_transferred_id)
                                values (:id,:date_modified,:deleted,:hrpac_selection_stage_id,:idCandidate,:idVacancy,
                                :sort,:done,:thisStage,:dateStage,:dateStage,:userID,:userID,1,:userID)""")
                        .addParameter("id", UUID.randomUUID().toString())
                        .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                        .addParameter("deleted", mapBooleanToSmallint(false))
                        .addParameter("hrpac_selection_stage_id", listStages.get(i - 1))
                        .addParameter("idCandidate", idCandidate)
                        .addParameter("idVacancy", idVacancy)
                        .addParameter("sort", i)
                        .addParameter("done", mapBooleanToSmallint(false))
                        .addParameter("thisStage", mapBooleanToSmallint(thisStage))
                        .addParameter("dateStage", dateStage)
                        .addParameter("userID", userID)
                        .executeUpdate();
            }
            connection.commit();
        }
        recordAddingOnVacancy(idCandidate, idVacancy, userID);
        vacancyManager.recordAddingOnVacancy(idCandidate, idVacancy, userID);
        return SelectionStage.ADDED;
    }

    /**
     * use {@link ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi#addCandidateToVacancy(String, String)}
     */
    @Deprecated
    public SelectionStage addCandidateToVacancy(String idCandidate, String idVacancy) {
        return addCandidateToVacancy(idCandidate, idVacancy, "1");
    }

    public SelectionStage addCandidateToVacancy(CandidateModel candidate, VacancyModel vacancy) {
        return addCandidateToVacancy(candidate.getId(), vacancy.getId(), "1");
    }

    public SelectionStage addCandidateToVacancy(CandidateModel candidate, VacancyModel vacancy, UserModel user) {
        return addCandidateToVacancy(candidate.getId(), vacancy.getId(), user.getId());
    }

    public SelectionStage addCandidateToVacancyOnStage(String idCandidate, String idVacancy, SelectionStage stage) {
        addCandidateToVacancyOnStage(idCandidate, idVacancy, stage.getName(), "1");
        return stage;
    }

    public SelectionStage addCandidateToVacancyOnStage(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage) {
        addCandidateToVacancyOnStage(candidate.getId(), vacancy.getId(), stage.getName(), "1");
        return stage;
    }

    public SelectionStage addCandidateToVacancyOnStage(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage, UserModel user) {
        addCandidateToVacancyOnStage(candidate.getId(), vacancy.getId(), stage.getName(), user.getId());
        return stage;
    }

    public SelectionStage addCandidateToVacancyOnStage(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage, String userID) {
        addCandidateToVacancyOnStage(candidate.getId(), vacancy.getId(), stage.getName(), userID);
        return stage;
    }

    public void addCandidateToVacancyOnStage(CandidateModel candidate, VacancyModel vacancy, String nameStage) {
        addCandidateToVacancyOnStage(candidate.getId(), vacancy.getId(), nameStage, "1");
    }

    public void addCandidateToVacancyOnStage(final String idCandidate, final String idVacancy, String nameStage, String userID) {
        addCandidateToVacancy(idCandidate, idVacancy, userID);
        setStage(idCandidate, idVacancy, nameStage, userID);
    }

    /**
     * Установить необходимый этап у кандидата на вакансии
     *
     * @param idCandidate - ID кандидата у которого менять этап
     * @param idVacancy   - ID вакансии по которой менять этап
     * @param nameStage   - название этапа
     */
    @Step("Перевод кандидата на этап \"{nameStage}\"")
    private void setStage(final String idCandidate, final String idVacancy, final String nameStage, String userID) {
        String nameVacancy = sql.getSQLVacancies().getVacancyNameById(idVacancy);
        String idStage = sql.getSQLSelectionStage().getStageIdByName(nameStage);
        int sortNumber = sql.getSQLSelectionStage().getSortStageNumber(idCandidate, idVacancy, idStage);
        int currentSortNumber = Integer.parseInt(sql.getCurrentSortStageNumber(idCandidate, idVacancy));
        int countStageVacancy = sql.getSQLSelectionStage().getListSelectionStages(idVacancy).size();
//        if (TestConfig.config.key().equals("psql")) {
//            setVacancyProgressForCandidate(idCandidate, idVacancy, sortNumber, countStageVacancy);
//        }
        if (sortNumber > currentSortNumber) {
            sql.setPassedStagesBefore(idCandidate, idVacancy, idStage);
            sql.getSQLSelectionStage().setActiveStage(idCandidate, idVacancy, idStage);
        } else if (sortNumber == currentSortNumber) {
            System.out.println("Этап " + nameStage + " уже выбран как активный для вакансии: " + nameVacancy);
        } else {
            sql.getSQLSelectionStage().setActiveStage(idCandidate, idVacancy, idStage);
            sql.setUnPassedStagesAfter(idCandidate, idVacancy, idStage);
        }
        if (nameStage.equals("Оффер") || nameStage.equals("Служба безопасности") || nameStage.equals("Подготовка к выходу") || nameStage.equals("Принят"))
            createOffer(idCandidate, idVacancy, userID);
        if ((nameStage.equals("Служба безопасности") || nameStage.equals("Подготовка к выходу") || nameStage.equals("Принят") || nameStage.contains("Сбор документов"))
                && sql.getIdCandidateQuestionnaire(idCandidate, SECURITY) == null) {
            createSecurityServiceQuestionnaire(idCandidate, idVacancy, VerificationStage.FILLING_IN, userID);
        }
        if (nameStage.contains("Сбор документов") && sql.getIdCandidateQuestionnaire(idCandidate, HR) == null) {
            createHRQuestionnaire(idCandidate, idVacancy, VerificationStage.FILLING_IN, userID);
        }
        if (nameStage.equals("Подготовка к выходу") || nameStage.equals("Принят"))
            createNewEmployeeExit(idCandidate, idVacancy, userID);
        if (nameStage.equals("Принят"))
            changePositionStatusWhenClosePosition(idVacancy, idCandidate);
        recordStageChange(idCandidate, idVacancy, userID, nameStage);
    }

    public void setStage(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage) {
        setStage(candidate.getId(), vacancy.getId(), stage.getName(), "1");
    }

    public void addMeanOfCommunication(CandidateModel candidate, MeansOfCommunication meansOfCommunication, String valueCommunication) {
        int count = sql.getSQLCandidates().getCountCommunicationCandidate(candidate.getId());
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO means_of_communication (id,date_entered,date_modified,deleted,parent_type,parent_id,sort,value,value_type)
                            values (:id,:date_entered,:date_modified,:deleted,:parent_type,:parent_id,:sort,:value,:value_type)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("parent_type", "HRPAC_CANDIDATES")
                    .addParameter("parent_id", candidate.getId())
                    .addParameter("sort", count)
                    .addParameter("value", valueCommunication)
                    .addParameter("value_type", meansOfCommunication.getDbValue())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление средства связи с типом
     *
     * @param meansOfCommunication: при выборе типа средства связи, устаналивается занчение по умолчанию
     */
    public void addMeanOfCommunication(CandidateModel candidate, MeansOfCommunication meansOfCommunication) {
        String valueCommunication = switch (meansOfCommunication) {
            case LINKED_IN -> "https://linkedin.com/" + candidate.getCandidates_number();
            case SKYPE -> "testSkype" + candidate.getCandidates_number();
            case PHONE_NUMBER -> gtd.getFullPhoneNumber();
            case EMAIL -> "testEmail@nota.tech";
            case SITE -> "https://www.website.com/" + candidate.getCandidates_number();
            case HABR, MY_CIRCLE -> "https://career.habr.com/" + candidate.getCandidates_number();
            case TELEGRAM -> "testTelegram" + candidate.getCandidates_number();
            case FACEBOOK -> "https://www.facebook.com/" + candidate.getCandidates_number();
            case VK -> "https://www.vk.com/" + candidate.getCandidates_number();
            case INSTAGRAM -> "https://www.instagram.com/" + candidate.getCandidates_number();
            case FREELANCE -> "https://www.freelance.ru/" + candidate.getCandidates_number();
            case ICQ -> "https://www.icq.com/" + candidate.getCandidates_number();
            case LIVE_JOURNAL -> "https://www.livejournal.com/" + candidate.getCandidates_number();
        };
        addMeanOfCommunication(candidate, meansOfCommunication, valueCommunication);
    }

    /**
     * Добавление навыка
     */
    public void addSkill(String idCandidate) {
        String resumeId = sql.getSQLCandidates().getResumeId(idCandidate);
        String idSkill = sql.getRandomSkill().getId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_skills_hrpac_candidates_resume (id,date_modified,deleted,skill_id,candidates_resume_id)
                            values (:id,:date_modified,:deleted,:skill_id,:candidates_resume_id)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("skill_id", idSkill)
                    .addParameter("candidates_resume_id", resumeId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление события вне вакансии
     */
    public void addEvent(CandidateModel candidate, UserModel user, String eventName, Timestamp timeFrom, Timestamp timeTo) {
        String idEvent = UUID.randomUUID().toString();
        Timestamp date = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_event (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, date_event, date_start, date_end, hrpac_candidate_id, external_event_id, external_users_data,
                            calendar_type, switcher_files)
                            values (:id, :name, :date, :date, :user_id, :user_id, 0, :date_event, :date_start, :date_end,
                            :hrpac_candidate_id, :id, '[]', 'talentforce', 0)""")
                    .addParameter("id", idEvent)
                    .addParameter("name", eventName)
                    .addParameter("date", date)
                    .addParameter("user_id", user.getId())
                    .addParameter("date_event", timeFrom)
                    .addParameter("date_start", timeFrom)
                    .addParameter("date_end", timeTo)
                    .addParameter("hrpac_candidate_id", candidate.getId())
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO hrpac_event_users (id, date_modified, deleted, hrpac_event_id, users_id, decision)
                            values (:id, :date, 0, :idEvent, :user_id, 'accept')""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date", date)
                    .addParameter("user_id", user.getId())
                    .addParameter("idEvent", idEvent)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void addEvent(CandidateModel candidate, UserModel user, String eventName, int timeOffsetInMinutes) {
        LocalDateTime time = LocalDateTime.now().plusMinutes(timeOffsetInMinutes);
        Timestamp timeTo = Timestamp.valueOf(time.plusMinutes(30));
        addEvent(candidate, user, eventName, Timestamp.valueOf(time), timeTo);
    }

    public void addEvent(CandidateModel candidate, UserModel user, String eventName) {
        addEvent(candidate, user, eventName, 0);
    }

    /**
     * Добавить встречу в рамках вакансии
     */
    public void addEvent(CandidateModel candidate, VacancyModel vacancy, UserModel user) {
        String name = "Автотестовая встреча";
        String id = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_event (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description, deleted, assigned_user_id, place_event, date_event, date_start, date_end,
                            hrpac_vacancy_id, hrpac_candidate_id, external_event_id, external_users_data,
                            calendar_type, switcher_files)
                            VALUES (:id, :name, :date, :date, :user, :user, :description, 0, :user, :place_event,
                            :date_event, :date_start, :date_end, :hrpac_vacancy_id, :hrpac_candidate_id, :id,
                            '[]', 'talentforce', 0);""")
                    .addParameter("id", id)
                    .addParameter("name", name)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("user", user.getId())
                    .addParameter("description", "АТ встречи")
                    .addParameter("place_event", "zoom")
                    .addParameter("date_event", LocalDate.now())
                    .addParameter("date_start", Timestamp.valueOf(LocalDateTime.now()))
                    .addParameter("date_end", Timestamp.valueOf(LocalDateTime.now().plusHours(1)))
                    .addParameter("hrpac_vacancy_id", vacancy.getId())
                    .addParameter("hrpac_candidate_id", candidate.getId())
                    .executeUpdate();
            connection.commit();
        }
    }


    /**
     * Добавление комментария с типом
     *
     * @param toRecruiter: true - Виден только рекрутерам, false - Видем всем
     * @deprecated (комментарии выделены в отдельный микросервис)
     */
    @Deprecated
    public void addComment(final String idCandidate, boolean toRecruiter) {
        int type = toRecruiter ? 1 : 0;
        String textComment = toRecruiter ? "Тестовый комментарий (Виден только рекрутерам)" : "Тестовый комментарий";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_comments (id,date_entered,date_modified,modified_user_id,created_by,deleted,assigned_user_id,text,to_recruits,parent_type,parent_id,to_security_service)
                            values (:id,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,:assigned_user_id,:text,:to_recruits,:parent_type,:parent_id,:to_security_service)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("modified_user_id", 1)
                    .addParameter("created_by", 1)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("assigned_user_id", 1)
                    .addParameter("text", "<p>" + textComment + "</p>")
                    .addParameter("to_recruits", type)
                    .addParameter("parent_type", "HRPAC_CANDIDATES")
                    .addParameter("parent_id", idCandidate)
                    .addParameter("to_security_service", 0)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление сообщения от Telegram
     */
    public void addTelegramMessage(final String idCandidate, String description, int is_out, String IdUser, int timeOffset) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_telegram_messages (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,assigned_user_id,user_peer,parent_id,parent_peer,is_out,date_time,message_id,message_status,message_type,media)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:description,:deleted,:assigned_user_id,:user_peer,:parent_id,:parent_peer,:is_out,:date_time,:message_id,:message_status,:message_type,:media)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("name", "")
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("modified_user_id", IdUser)
                    .addParameter("created_by", IdUser)
                    .addParameter("description", description)
                    .addParameter("deleted", 0)
                    .addParameter("assigned_user_id", IdUser)
                    .addParameter("user_peer", "undefined_1661772828112")
                    .addParameter("parent_id", idCandidate)
                    .addParameter("parent_peer", "testTelegram")
                    .addParameter("is_out", is_out)
                    .addParameter("date_time", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("message_id", "1")
                    .addParameter("message_status", "sent")
                    .addParameter("message_type", "message")
                    .addParameter("media", "''")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление сообщения от чат-бота
     */
    public void addBotMessage(final String idCandidate, String description, int timeOffset) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO bot_communication (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,type_messages,date_send,hrpac_candidates_id_c)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:description,:deleted,:type_messages,:date_send,:hrpac_candidates_id_c)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("modified_user_id", 1)
                    .addParameter("created_by", 1)
                    .addParameter("name", "default")
                    .addParameter("description", description)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("type_messages", "out")
                    .addParameter("date_send", Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusSeconds(timeOffset)))
                    .addParameter("hrpac_candidates_id_c", idCandidate)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить сообщения от чат-бота
     */
    public void deleteBotMessage(final String idCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update bot_communication set deleted=1 where hrpac_candidates_id_c  =:hrpac_candidates_id_c;")
                    .addParameter("hrpac_candidates_id_c", idCandidate)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Запись в "Историю" на странице кандидата о добавлении кандидата к вакансии
     */
    public void recordAddingOnVacancy(final String idCandidate, final String idVacancy, final String idUSer) {
        String nameVacancy = sql.getSQLVacancies().getVacancyNameById(idVacancy);
        String nameProject = sql.getSQLVacancies().getVacancyProject(idVacancy);
        String description = "Кандидат был прикреплен к вакансии '<b>" + nameVacancy + "</b>', <b>" + nameProject + "</b>";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_audit (id,parent_id,date_created,created_by,field_name,after_value_string,after_value_text,deleted)
                            values (:id,:parent_id,:date_created,:created_by,:field_name,:after_value_string,:after_value_text,:deleted)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("parent_id", idCandidate)
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUSer)
                    .addParameter("field_name", "custom_string")
                    .addParameter("after_value_string", description)
                    .addParameter("after_value_text", description)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Запись в "Историю" на странице кандидата о добавлении кандидата к вакансии
     */
    public void recordStageChange(final String idCandidate, final String idVacancy, final String idUSer, String nameStage) {
        String nameVacancy = sql.getSQLVacancies().getVacancyNameById(idVacancy);
        String nameProject = sql.getSQLVacancies().getVacancyProject(idVacancy);
        String description = "Кандидат был переведен на этап '<b>" + nameStage + "</b>' Вакансия: <b>" + nameVacancy + "</b>,<b>" + nameProject + "</b>";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_audit (id,parent_id,date_created,created_by,field_name,after_value_string,after_value_text,deleted)
                            values (:id,:parent_id,:date_created,:created_by,:field_name,:after_value_string,:after_value_text,:deleted)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("parent_id", idCandidate)
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUSer)
                    .addParameter("field_name", "custom_string")
                    .addParameter("after_value_string", description)
                    .addParameter("after_value_text", description)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Тестовое сообщение для вкладки "История"
     */
    public void testMessageForHistory(final String idCandidate, String idUser) {
        String description = "Тестовое сообщение. Кандидат был сгенерирован из случайных значений Базы данных.";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_audit (id,parent_id,date_created,created_by,field_name,after_value_string,after_value_text,deleted)
                            values (:id,:parent_id,:date_created,:created_by,:field_name,:after_value_string,:after_value_text,:deleted)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("parent_id", idCandidate)
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUser)
                    .addParameter("field_name", "custom_string")
                    .addParameter("after_value_string", description)
                    .addParameter("after_value_text", description)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление случайного тэга
     */
    public void addRandomTag(final String idCandidate) {
        String idTag = sql.getRandomTag().getId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_hrpack_tags (id,date_modified,deleted,tag_id,candidate_id)
                            values (:id,:date_modified,:deleted,:tag_id,:candidate_id)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("tag_id", idTag)
                    .addParameter("candidate_id", idCandidate)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление тэга по наименованию (или id)
     */
    public void addTag(final String idCandidate, String idTag) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_hrpack_tags (id,date_modified,deleted,tag_id,candidate_id)
                            values (:id,:date_modified,:deleted,:tag_id,:candidate_id)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("tag_id", idTag)
                    .addParameter("candidate_id", idCandidate)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удаление "Ссылка на источник вакансии"
     */
    public void deleteResumeUrl(final String idCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_candidates SET resume_url=NULL WHERE id=:idCandidate""")
                    .addParameter("idCandidate", idCandidate)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить дату перехода на этап {stage}
     */
    public LocalDateTime getDateTransitionOnStage(final String idCandidate, final String idVacancy, SelectionStage stage) {
        String idStage = sql.getSQLSelectionStage().getStageIdByName(stage.getName());
        try (Connection connection = open()) {
            return LocalDateTime.parse(connection.createQuery("""
                            SELECT date_start_stage FROM hrpac_selection_stage_candidates_1 hssc
                            WHERE hrpac_candidates_id=:idCandidate and hrpac_vacancy_id=:idVacancy
                            and hrpac_selection_stage_id=:idStage and deleted=0 and this_stage=1""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idStage", idStage)
                    .executeScalarList(String.class).get(0), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        }
    }

    /**
     * Создание анкеты Службы безопасности
     */
    public void createSecurityServiceQuestionnaire(final String idCandidate, final String idVacancy, VerificationStage nameStage, String userID) {
        String id = gtd.generateRowId();
        String layoutForm = sql.getSQLCandidates().getLayoutForm(idCandidate, idVacancy, false);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO lkk_candidate_questionnaire (id,date_entered,date_modified,modified_user_id,created_by,deleted,candidate_id,
                            verification_stage,responsible_hr_id,vacancy_id,layout_form,ticket_type,date_modified_status,type_items,is_complete) VALUES
                            (:id,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:idUser,0,:idCandidate,
                            :nameStage,:idUser,:idVacancy,:layoutForm,'type_1',CURRENT_TIMESTAMP,'lkk_candidate_questionnaire',0);""")
                    .addParameter("id", id)
                    .addParameter("nameStage", nameStage.getValue())
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idUser", userID)
                    .addParameter("layoutForm", layoutForm)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированной анкеты СБ: " + id);
    }

    /**
     * Создание анкеты кадров
     */
    public String createHRQuestionnaire(final String idCandidate, final String idVacancy, VerificationStage stage, String idUser) {
        String id = gtd.generateRowId();
        String layoutForm = sql.getSQLCandidates().getLayoutForm(idCandidate, idVacancy, false);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO lkk_candidate_questionnaire (id,date_entered,date_modified,modified_user_id,created_by,deleted,candidate_id,
                            status_hr,responsible_hr_id,vacancy_id,layout_form,ticket_type,date_modified_status,type_items, is_complete, timestamp_modified_status) VALUES
                            (:id,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:idUser,0,:idCandidate,
                            :nameStage,:idUser,:idVacancy,:layoutForm,'type_1',CURRENT_TIMESTAMP,'lkk_candidate_questionnaire_hr',1,'0');""")
                    .addParameter("id", id)
                    .addParameter("nameStage", stage.getValue())
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idUser", idUser)
                    .addParameter("layoutForm", layoutForm)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированной анкеты кадров: " + id);
        return id;
    }

    /**
     * Добавить резюме
     */
    public void addResume(String candidateId, String idUser) {
        addResume(candidateId, idUser, "4ed45937-d44a-2f32-ba72-5da47798645a", 0);
    }

    public void addResume(String candidateId, String idUser, String sourceId, int timeOffset) {
        String id = gtd.generateRowId();
        String sourceName = sql.getSQLCandidates().getResumeSourceById(sourceId);
        String resumeUrl = "https://" + sourceName + ".ru/";
        String specialty = "Специалист по автотестированию";
        String aboutOneself = "Если драка неизбежна, бить надо первым";
        String resumeText = "Автотестовое резюме (было загружено)";
        BigDecimal salary = BigDecimal.valueOf(gtd.getSalary());
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_resume (id, name, date_entered, date_modified, modified_user_id,
                            created_by,description,deleted,candidate_id,salary,experience,currency_id,resume_date_upd,
                            resume_text,hrpac_sources_id, resume_url, specialty, about_oneself, income_type)
                            VALUES (:id,:sourceName,:date,:date,:idUser,:idUser,'Автотест',0,
                            :idCandidate,:salary,'2 года','-99',CURRENT_TIMESTAMP,:resumeText,:sourceId,:resumeUrl,:specialty,
                            :aboutOneself,'net');""")
                    .addParameter("id", id)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().plusSeconds(timeOffset)))
                    .addParameter("sourceName", sourceName)
                    .addParameter("idUser", idUser)
                    .addParameter("idCandidate", candidateId)
                    .addParameter("salary", salary)
                    .addParameter("sourceId", sourceId)
                    .addParameter("resumeUrl", resumeUrl)
                    .addParameter("specialty", specialty)
                    .addParameter("aboutOneself", aboutOneself)
                    .addParameter("resumeText", resumeText)
                    .executeUpdate();
            connection.createQuery("""
                            UPDATE  hrpac_candidates
                            SET salary =:salary,
                                currency_id = '-99',
                                experience = '2 года',
                                resume_date_upd = CURRENT_TIMESTAMP,
                                hrpac_sources_id_c = :sourceId,
                                resume_url = :resumeUrl,
                                specialty =:specialty,
                                about_oneself = :aboutOneself,
                                hrpac_candidates_resume_id = :resumeId,
                                resume_text = :resumeText
                            WHERE id=:idCandidate;""")
                    .addParameter("salary", salary)
                    .addParameter("sourceId", sourceId)
                    .addParameter("resumeUrl", resumeUrl)
                    .addParameter("specialty", specialty)
                    .addParameter("aboutOneself", aboutOneself)
                    .addParameter("resumeId", id)
                    .addParameter("idCandidate", candidateId)
                    .addParameter("resumeText", resumeText)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить детальный опыт работы
     */
    public void addDetailExperience(String candidateId) {
        String resumeId = sql.getSQLCandidates().getResumeId(candidateId);
        String companyName = "TalentForce";
        String post = "Специалист по автотестированию";
        String id = gtd.generateRowId();
        String idUser = "1";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidates_jobs (id,name,date_entered,date_modified,modified_user_id,
                            created_by,deleted,company_name,post,post_desc,candidat_id,sort,period_begin,period_end,
                            period_length,checkbox_job_now,candidates_resume_id)
                            VALUES (:id, :name, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, :idUser, :idUser, 0, :companyName, :post,
                            'Автотестил как мог', :candidateId, 0, CURRENT_DATE - INTERVAL '1000 DAY', CURRENT_DATE - INTERVAL '500 DAY',
                            '1 год', 0, :resumeId);""")
                    .addParameter("id", id)
                    .addParameter("id", id)
                    .addParameter("idUser", idUser)
                    .addParameter("candidateId", candidateId)
                    .addParameter("name", "HRPAC_CANDIDATES" + candidateId)
                    .addParameter("companyName", companyName)
                    .addParameter("post", post)
                    .addParameter("resumeId", resumeId)
                    .executeUpdate();
            connection.createQuery("""
                            UPDATE hrpac_candidates
                            SET last_work =:companyName,
                                last_post=:post
                            WHERE id=:candidateId;""")
                    .addParameter("candidateId", candidateId)
                    .addParameter("companyName", companyName)
                    .addParameter("post", post)
                    .executeUpdate();
            connection.createQuery("""
                            UPDATE hrpac_candidates_resume
                            SET last_work =:companyName,
                                last_post=:post
                            WHERE candidate_id=:candidateId;""")
                    .addParameter("candidateId", candidateId)
                    .addParameter("companyName", companyName)
                    .addParameter("post", post)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить знание языка
     */
    public void addLanguageProficiency(String candidateId) {
        String resumeId = sql.getSQLCandidates().getResumeId(candidateId);
        String id = gtd.generateRowId();
        String idUser = sql.getSQLUsers().getAdmin().getId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_lanquage_proficiency (id,name,date_entered,date_modified,modified_user_id,
                            created_by,deleted,candidate_id,language_proficiency,language_proficiency_lvl,candidates_resume_id)
                            VALUES (:id,:name,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,
                            :idUser,0, :candidateId,'yo','b2',:resumeId);""")
                    .addParameter("id", id)
                    .addParameter("idUser", idUser)
                    .addParameter("candidateId", candidateId)
                    .addParameter("name", "HRPAC_CANDIDATES" + candidateId)
                    .addParameter("resumeId", resumeId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить повышение квалификации
     */
    public void addSkillTraining(String candidateId) {
        String resumeId = sql.getSQLCandidates().getResumeId(candidateId);
        String id = gtd.generateRowId();
        String idUSer = "1";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_skills_training (id,name,date_entered,date_modified,modified_user_id,
                            created_by,deleted,candidate_id,organization,course_name,year_of_graduation,candidates_resume_id)
                            VALUES (:id,:name,CURRENT_TIMESTAMP,
                            CURRENT_TIMESTAMP,:idUser,:idUser,0,:candidateId,'GeekBrains','QA Automation',2020,:resumeId);""")
                    .addParameter("id", id)
                    .addParameter("idUser", idUSer)
                    .addParameter("candidateId", candidateId)
                    .addParameter("name", "HRPAC_CANDIDATES" + candidateId)
                    .addParameter("resumeId", resumeId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить образование
     */
    public void addEducation(String candidateId) {
        String resumeId = sql.getSQLCandidates().getResumeId(candidateId);
        String id = gtd.generateRowId();
        String idUser = "1";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_education (id,name,date_entered,date_modified,modified_user_id,created_by,
                            deleted,candidate_id,university,specialization,year_of_graduation,education_lvl,candidates_resume_id)
                            VALUES (:id,:name,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:idUser,0,
                            :candidateId,'НИУ МЭИ','Тестировщик от 0 до PRO',2018,'doctor_of_sciences',:resumeId);""")
                    .addParameter("id", id)
                    .addParameter("idUser", idUser)
                    .addParameter("candidateId", candidateId)
                    .addParameter("name", "HRPAC_CANDIDATES " + candidateId)
                    .addParameter("resumeId", resumeId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание заявки на выход нового сотрудника
     */
    public void createNewEmployeeExit(String idCandidate, String idVacancy, String userID) {
        CandidateModel candidate = sql.getSQLCandidates().getCandidateByID(idCandidate);
        VacancyModel vacancy = sql.getSQLVacancies().getVacancyByID(idVacancy);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_new_eployee_exit (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,date_exit,
                            layout_form,date_end_contract,grade,place_number,candidate_id,vacancy_id,group_of_projects,selection_stage_id,user_id_c,vacancy_names_id,
                            last_name,first_name,middle_name,birth_date,phone_number,hrpac_business_units_id_c,department_id,hrpac_cities_id)
                            VALUES (:id,:name, CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:idUser,'Заявка создана автоматически',0,CURRENT_DATE,
                            'main_job',CURRENT_DATE + INTERVAL '300 DAY',:grade,'1',:idCandidate,:idVacancy,'internal_project','d9d3cffc-8ec0-9ba4-74a9-5dca56460314',
                            '1',:vacancyName,:lastName,:firstName,:middleName,:birthDate,:phone,:businessUnit,:department,:location);""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("name", currentDate + " Автотестовая заявка")
                    .addParameter("idUser", userID)
                    .addParameter("grade", vacancy.getGrade())
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("firstName", candidate.getFirst_name())
                    .addParameter("lastName", candidate.getLast_name())
                    .addParameter("middleName", candidate.getMiddle_name())
                    .addParameter("birthDate", candidate.getBirth_date())
                    .addParameter("location", vacancy.getHrpac_cities_id_c())
                    .addParameter("department", vacancy.getHrpac_departments_id_c())
                    .addParameter("vacancyName", vacancy.getHrpac_vacancy_names_id_c())
                    .addParameter("businessUnit", vacancy.getHrpac_business_units_id_c())
                    .addParameter("phone", sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить id заявки на выход
     */
    public String getEmployeeExitId(final String idCandidate, final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id FROM hrpac_new_eployee_exit
                            WHERE candidate_id=:idCandidate and vacancy_id=:idVacancy
                            and deleted=0""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(String.class);
        }
    }

    /**
     * Создание оффера
     */
    public void createOffer(String idCandidate, String idVacancy, String userID) {
        CandidateModel candidate = sql.getSQLCandidates().getCandidateByID(idCandidate);
        VacancyModel vacancy = sql.getSQLVacancies().getVacancyByID(idVacancy);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_offers (id,date_entered,date_modified,modified_user_id,created_by,description,deleted,offer_date,candidate_id,
                            vacancy_id,vacancy_names_id,line_manager_id,project_id,salary,salary_during_probation,probation,main_tasks,layout_form,
                            job_mode,duration,business_trip,bonuses,candidate_last_name,candidate_first_name,candidate_middle_name)
                            VALUES (:id,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:idUser,'Оффер сгеренирован автотестом',0,CURRENT_DATE,:idCandidate,
                            :idVacancy,:vacancyName,:lineManager,:project,:salary,'88005553535','5 лет','работать как боженька','main_job',
                            'flexible_40','5 лет','business_trip_foreseen','Чем чаще, тем лучше',:lastName,:firstName,:middleName);""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("vacancyName", vacancy.getHrpac_vacancy_names_id_c())
                    .addParameter("idUser", userID)
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("salary", candidate.getSalary())
                    .addParameter("project", vacancy.getProject_id_c())
                    .addParameter("lineManager", vacancy.getLine_manager_id())
                    .addParameter("firstName", candidate.getFirst_name())
                    .addParameter("lastName", candidate.getLast_name())
                    .addParameter("middleName", candidate.getMiddle_name())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить прогресс кандидата на вакансии
     */
    public void setVacancyProgressForCandidate(String idCandidate, String idVacancy, double stageNumber, double countStages) {
        String number = String.format("%.2f", (stageNumber * 100) / (countStages - 1));
        number = number.replaceAll(",", ".");
        try (Connection connection = beginTransaction()) {
            connection.createQuery(String.format("""
                            UPDATE hrpac_candidates SET vacancy_progress='{"%s":"%s"}' WHERE id='%s';""", idVacancy, number, idCandidate))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Изменение статуса позиции при закрытии позиции кандидатом
     */
    public void changePositionStatusWhenClosePosition(String idVacancy, String idCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_vacancy_positions
                            SET action = 'closed',
                                candidate_id =:idCandidate
                            WHERE vacancy_id =:idVacancy
                              AND action NOT IN ('closed', 'cancelled');
                            """)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idCandidate", idCandidate)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Изменить этапа анкеты кандидата
     */
    public void setStageCandidateQuestionnaire(String idQuestionnaire, VerificationStage nameStage) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE lkk_candidate_questionnaire SET verification_stage=:nameStage WHERE id=:idQuestionnaire;""")
                    .addParameter("idQuestionnaire", idQuestionnaire)
                    .addParameter("nameStage", nameStage.getValue())
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteCandidate(CandidateModel candidate) {
        deleteCandidate(candidate.getId());
    }

    @Step("Удаление кандидата")
    public void deleteCandidate(String idCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidates SET deleted=1 WHERE id=:idCandidate;")
                    .addParameter("idCandidate", idCandidate)
                    .executeUpdate();
            step("Удаление анкет кандидата (СБ и HR)", () ->
                    connection.createQuery("update lkk_candidate_questionnaire set deleted=1 WHERE candidate_id=:idCandidate;")
                            .addParameter("idCandidate", idCandidate)
                            .executeUpdate()
            );
            step("Удаление всех резюме кандидата", () ->
                    connection.createQuery("update hrpac_candidates_resume SET deleted=1 WHERE candidate_id=:idCandidate;")
                            .addParameter("idCandidate", idCandidate)
                            .executeUpdate()
            );
            connection.commit();
        }
    }

    @Step("Удаление кандидатов пользователя")
    public void deleteAllCandidatesOfUser(UserModel user) {
        try (Connection connection = beginTransaction()) {
            //удаление кандидата
            connection.createQuery("update hrpac_candidates set deleted=1 WHERE created_by=:idUser;")
                    .addParameter("idUser", user.getId())
                    .executeUpdate();
            //удаление анкет(СБ и HR, если они есть)
            connection.createQuery("update lkk_candidate_questionnaire set deleted=1 WHERE created_by=:idUser;")
                    .addParameter("idUser", user.getId())
                    .executeUpdate();
            connection.createQuery("update hrpac_candidates_resume set deleted=1 WHERE created_by=:idUser;")
                    .addParameter("idUser", user.getId())
                    .executeUpdate();
            connection.commit();
        }
    }


    /**
     * Установить время на прохождения этапа для кандидата на вакансии
     *
     * @param candidate   - модель кандидата
     * @param vacancy     - модель вакансии
     * @param stage       - этап
     * @param timeOnStage - время, установленное на этапе (в секундах)
     * @param timeSpent   - время, которое кандидат провел на этапе (в секундах)
     * @param delay       - задержка времени, чтобы selenide успел открыть этап перед тем, как он перейдет в следующий SLA статус (в секундах)
     * @return - возвращает ID записи hrpac_selection_stage_candidates_1 (связь этапа и кандидата)
     */
    @Step("Установить текущее время прохождения кандидата для этапа")
    public String setSLATime(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage, int timeOnStage, int timeSpent, int delay) {
        LocalDateTime dateEnd = LocalDateTime.now().plusSeconds(timeOnStage - timeSpent)
                .plusSeconds(delay); //нужно для того, чтобы selenide успел открыть этап (т.к при наступлении этого времени этап перейдет на следующий статус)
        LocalDate today = LocalDate.now();
        long days = ChronoUnit.DAYS.between(today, dateEnd.toLocalDate());
        long weekendCount =Stream.iterate(today, date -> date.plusDays(1))
                .limit(days)
                .filter(date -> date.getDayOfWeek().getValue() >= 6)
                .count();
        dateEnd = dateEnd.plusDays(weekendCount);

        if (dateEnd.getDayOfWeek().equals(DayOfWeek.SATURDAY)) {
            dateEnd = dateEnd.plusDays(2);
        } else if (dateEnd.getDayOfWeek().equals(DayOfWeek.SUNDAY)) {
            dateEnd = dateEnd.plusDays(1);
        }
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_selection_stage_candidates_1 hssc
                            SET sla_time=:timeOnStage, sla_time_left=:timeLeft, sla_time_spent=:timeSpent, sla_expired=:expired, sla_date_end=:dateEnd
                            WHERE hrpac_candidates_id=:candidateId
                            AND hrpac_selection_stage_id=:stageId
                            AND hrpac_vacancy_id=:vacancyId;""")
                    .addParameter("candidateId", candidate.getId())
                    .addParameter("stageId", sql.getSQLSelectionStage().getStageIdByName(stage.getName()))
                    .addParameter("vacancyId", vacancy.getId())
                    .addParameter("timeSpent", timeSpent)
                    .addParameter("dateEnd", Timestamp.valueOf(dateEnd))
                    .addParameter("timeOnStage", timeOnStage)
                    .addParameter("timeLeft", timeOnStage - timeSpent)
                    .addParameter("expired", mapBooleanToSmallint(timeSpent >= timeOnStage))
                    .executeUpdate();
            connection.commit();
            return connection.createQuery("""
                            SELECT id FROM hrpac_selection_stage_candidates_1 WHERE deleted=0
                            AND hrpac_candidates_id=:candidateId
                            AND hrpac_selection_stage_id=:stageId
                            AND hrpac_vacancy_id=:vacancyId;""")
                    .addParameter("candidateId", candidate.getId())
                    .addParameter("stageId", sql.getSQLSelectionStage().getStageIdByName(stage.getName()))
                    .addParameter("vacancyId", vacancy.getId())
                    .executeScalar(String.class);
        }
    }

    public void addSlaResponsible(UserModel responsibleUser, String selectionStageCandidatesId, String slaResponsibleEmailTemplateId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO sla_responsible_for_candidate
                            (id, name, date_entered, date_modified, modified_user_id, created_by, deleted, sla_responsible_user_id,
                            email_template_id, selection_stage_candidates_id, sla_responsible_email_template_id)
                            VALUES (gen_random_uuid(), '', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '1', '1', 0,
                            :sla_responsible_user_id, :email_template_id, :selection_stage_candidates_id,
                            :sla_responsible_email_template_id);""")
                    .addParameter("sla_responsible_user_id", responsibleUser.getId())
                    .addParameter("email_template_id", "52d6bc33-95b3-98a9-e228-6334649e4a33")
                    .addParameter("selection_stage_candidates_id", selectionStageCandidatesId)
                    .addParameter("sla_responsible_email_template_id", slaResponsibleEmailTemplateId)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Удаление встречи")
    public void deleteEvent(String eventName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update hrpac_event set deleted=1 WHERE name=:eventName;")
                    .addParameter("eventName", eventName)
                    .executeUpdate();
            connection.createQuery("update hrpac_event_users set deleted=1 WHERE hrpac_event_id in (select id FROM hrpac_event WHERE name=:eventName);")
                    .addParameter("eventName", eventName)
                    .executeUpdate();
            connection.commit();

        }
    }

    @Getter
    public enum MeansOfCommunication {
        LINKED_IN("LinkedIn", "linkedin", "url", 0),
        SKYPE("Skype", "skype", "text", 6),
        PHONE_NUMBER("Телефон", "phone", "tel", 14),
        EMAIL("Почта", "email", "email", 7),
        SITE("Сайт", "site", "url", 0),
        HABR("Хабр.Карьера", "habr", "url", 0),
        TELEGRAM("Telegram", "telegram", "text", 13),
        FACEBOOK("Facebook", "facebook", "url", 0),
        VK("Вконтакте", "vkontakte", "url", 0),
        INSTAGRAM("Instagram", "instagram", "url", 0),
        FREELANCE("Freelance", "freelance", "url", 0),
        ICQ("ICQ", "facebook", "icq", 0),
        LIVE_JOURNAL("LiveJournal", "livejournal", "url", 0),
        MY_CIRCLE("Мой Круг", "moi_krug", "url", 0);

        private final String dbValue;
        private final String value;
        private final String type;
        private final int beginIndex;

        MeansOfCommunication(String value, String dbValue, String type, int beginIndex) {
            this.value = value;
            this.dbValue = dbValue;
            this.type = type;
            this.beginIndex = beginIndex;
        }
    }

    //Список этапов для кандидата отобранного на вакансию
    //todo подумать о том, чтобы тянуть этапы из БД
    @Getter
    public enum SelectionStage {
        ADDED("Добавлен", "Перевод на этап"),
        PHONE_INTERVIEW("Телефонное интервью", "Перевод на этап"),
        SCHEDULED_INTERVIEW_RECRUITER("Назначено интервью с рекрутером", "Перевод на этап"),
        FIRST_INTERVIEW_RECRUITER("Назначено интервью с рекрутером", "Перевод на этап"),
        CUSTOMER_RESUME("Резюме у Заказчика", "Перевод на этап"),
        TEST_TASK("Тестовое задание", "Перевод на этап"),
        INTERVIEW_INTERNAL_CUSTOMER("Интервью с внут. зак.", "Перевод на этап"),
        EXTERNAL_CUSTOMER_RESUME("Резюме у внешнего Заказчика", "Перевод на этап"),
        INTERVIEW_EXTERNAL_CUSTOMER("Интервью с внеш. зак.", "Перевод на этап"),
        OFFER("Оффер", "Перевод на этап оффер"),
        SECURITY_SERVICE("Служба безопасности", "Перевод на этап служба безопасности"),
        DOCUMENTS_COLLECTION("Сбор документов (анкета)", "Перевод на этап"),
        EXIT_PREPARATION("Подготовка к выходу", "Перевод на этап подготовка к выходу"),
        APPROVED("Принят", "Перевод на этап"),
        REJECTION("Отказ", "Перевод на этап отказ");

        public final String name;
        private final String modalWindow;

        SelectionStage(String name, String modalWindow) {
            this.name = name;
            this.modalWindow = modalWindow;
        }
    }

    @Getter
    public enum VerificationStage {
        PENDING_VERIFICATION("pending_verification", "Ожидает проверки"),
        FILLING_IN("filling_in", "Ожидаем заполнения анкеты"),
        ON_CLARIFYING("on_clarifying", "На уточнении"),
        AGREED("agreed", "Согласовано"),
        PRE_APPROVED("pre_approved", "Предварительно согласован"),
        FINAL_INSPECTION("final_inspection", "На финальной проверке"),
        ON_VERIFYING("on_verifying", "На проверке"),
        CANCELLED("cancelled", "Отменено"),
        POLYGRAPH("polygraph", "Полиграф"),
        REJECTION("rejection", "Отказ"),
        FILLING_OUT("filling_out", "Анкета отправлена"),
        QUESTIONNAIRE_VERIFIED("checket_out", "Анкета проверена");

        final String value;
        final String name;

        VerificationStage(String value, String name) {
            this.value = value;
            this.name = name;
        }
    }
}
