package ru.t1.consulting.talentforce.testdata.SQL;

import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.CandidateResumeModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.util.Arrays;
import java.util.List;

import static java.lang.String.format;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;

public class SQLCandidates extends DatabaseConnectionManager {


    /**
     * Получить количество отфильтрованных кандидатов по навыкам и дефолтной сортировке (date_entered,desc)
     */
    public List<String> getCandidatesWithSkills(List<String> skills) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select t.name from
                            (
                                select distinct on (can.name) *
                            	from hrpac_candidates can
                            	right join hrpac_skills_hrpac_candidates hshc on can.id = hshc.candidat_id
                            	where
                            		hshc.deleted = 0
                            		and hshc.skill_id in (
                            		    select id
                            		    from hrpac_skills hs
                            		    where name in(:skills))
                            		        and can.deleted = 0
                            	order by
                            		can.name,
                            		can.date_entered desc
                            	limit 25
                            ) t
                            order by
                            	t.date_entered desc;""")
                    .addParameter("skills", skills)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить количество отфильтрованных кандидатов по тегам и дефолтной сортировке (date_entered,desc)
     */
    public List<String> getCandidatesWithTags(List<String> tags) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select t.name from
                            (
                                select distinct on (can.name) *
                            	from hrpac_candidates can
                            	right join hrpac_candidates_hrpack_tags ct on
                            		can.id = ct.candidate_id
                            	where
                            		ct.deleted = 0
                            		and ct.tag_id in (
                            		    select id
                            		    from hrpac_tags
                            		    where name in(:tags))
                            		        and can.deleted = 0
                            	order by
                            		can.name,
                            		can.date_entered desc
                            	limit 25
                            ) t
                            order by
                            	t.date_entered desc;""")
                    .addParameter("tags", tags)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список навыков кандидата
     */
    public List<String> getCandidateSkills(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name, date_entered FROM hrpac_skills hs LEFT JOIN hrpac_skills_hrpac_candidates_resume sr
                            ON hs.id=sr.skill_id
                            WHERE sr.candidates_resume_id
                            IN (SELECT hrpac_candidates_resume_id  FROM hrpac_candidates hc WHERE id=:idCandidate);""")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить национальность кандидата
     */
    public String getCandidateNationality(final String idCandidate, boolean translate) {
        String nationality;
        try (Connection connection = open()) {
            nationality = connection.createQuery("""
                            SELECT nationality FROM hrpac_candidates WHERE id=:idCandidate""")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalar(String.class);
        }
        return switch (nationality) {
            case "RUSSIA" -> translate ? "РОССИЯ" : "RUSSIA";
            case "AFGHANISTAN" -> translate ? "АФГАНИСТАН" : "AFGHANISTAN";
            default -> nationality;
        };
    }

    /**
     * Получить список тегов кандидата
     */
    public List<String> getCandidateTags(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT ht.name FROM hrpac_candidates_hrpack_tags hcht
                            join hrpac_tags ht on hcht.tag_id = ht.id
                            WHERE hcht.candidate_id =:idCandidate;""")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список отсортированных ФИО кандидатов
     */
    public List<String> getListCandidateBySorting(SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType) {
        String sqlReq = """
                SELECT * FROM hrpac_candidates hc
                LEFT JOIN  users u ON hc.created_by=u.id AND u.deleted=0 LEFT JOIN  users u1 ON hc.assigned_user_id=u1.id AND u1.deleted=0
                WHERE  hc.deleted=0 ORDER BY hc.%s %s LIMIT 25;""";
        try (Connection connection = open()) {
            return connection.createQuery(format(sqlReq,
                            sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetchTable()
                    .rows()
                    .stream()
                    .map(row -> row.getObject("name"))
                    .map(name -> name == null || name.toString().isEmpty() ? "Нет данных" : name)
                    .map(Object::toString)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных ФИО кандидатов на вакансии
     */
    public List<String> getListCandidateBySortingOnVacancy(SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType, VacancyModel vacancy) {
        try (Connection connection = open()) {
            return connection.createQuery(format("SELECT * FROM " +
                                    "hrpac_candidates hc WHERE deleted=0 " +
                                    "AND id IN (SELECT hvhc.hrpac_candidates_id FROM hrpac_vacancy_hrpac_candidates_1 hvhc WHERE hvhc.hrpac_vacancy_id='%s') " +
                                    "ORDER BY %s %s LIMIT 25;",
                            vacancy.getId(), sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetch(CandidateModel.class)
                    .stream()
                    .map(CandidateModel::getName)
                    .map(name -> name == null || name.isEmpty() ? "Нет данных" : name)
                    .toList();
        }
    }

    /**
     * Получить список кандидатов по номеру телефона
     */
    public List<String> getListCandidateByFilterCommunication(MeansOfCommunication type, String value) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_candidates hs WHERE hs.deleted=0 and hs.id IN (SELECT moc.parent_id
                            FROM means_of_communication moc WHERE moc.value_type=:type AND moc.value=:value)
                            ORDER BY date_entered DESC LIMIT 25;""")
                    .addParameter("value", value)
                    .addParameter("type", type.getDbValue())
                    .executeScalarList(String.class);
        }
    }


    /**
     * Получить список кандидатов отфильтрованных по возрасту и полу
     */
    public List<String> getListCandidatesByAgeAndGender(long ageFrom, long ageTo, String gender) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM hrpac_candidates
                            WHERE birth_date IS NOT NULL
                              AND EXTRACT(YEAR FROM AGE(birth_date)) BETWEEN :ageFrom AND :ageTo
                              AND gender = :gender
                              AND deleted = 0
                            ORDER BY date_entered DESC
                            LIMIT 25;
                            """)
                    .addParameter("ageFrom", ageFrom)
                    .addParameter("ageTo", ageTo)
                    .addParameter("gender", gender)
                    .executeScalarList(String.class);
        }
    }


    /**
     * Получить список кандидатов, которые прикреплены к вакансиям, созданным пользователем с {userId}
     */
    public List<String> getListOfCandidatesAttachedToCreatedVacancy(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select hc.name from hrpac_vacancy_hrpac_candidates_1 hvhc
                            left join hrpac_vacancy v
                            on hvhc.hrpac_vacancy_id = v.id
                            left join hrpac_candidates hc
                            on hvhc.hrpac_candidates_id = hc.id
                            where v.deleted = '0'
                            and hvhc.deleted = '0'
                            and v.created_by = :userId
                            and hc.deleted = '0' ORDER BY hc.date_entered DESC LIMIT 25;""")
                    .addParameter("userId", userId)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список кандидатов, которые прикреплены к вакансиям и, в которых пользователь указан как рекрутер или дополнительный рекрутер с {userId}
     */
    public List<String> getListOfCandidatesAttachedToVacancyWhereUserIsRecruiter(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select DISTINCT ON (hc.name) hc.name
                             FROM hrpac_vacancy_hrpac_candidates_1 hvhc
                             left join hrpac_vacancy v
                             on hvhc.hrpac_vacancy_id = v.id
                             left join user_ram r
                             on v.id = r.parent_id
                             left join hrpac_candidates hc
                             on hvhc.hrpac_candidates_id = hc.id
                             where v.deleted = '0'
                             and hvhc.deleted = '0'
                             and (v.assigned_user_id = :userId
                             or (r.parent_type = 'additional_assigned' and r.user_id_c = :userId))
                             and hc.deleted = '0'
                             ORDER BY hc.name, hc.date_entered DESC LIMIT 25;""")
                    .addParameter("userId", userId)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список кандидатов с тегом {tag}
     */
    public List<String> getListOfCandidatesWithTag(String tag) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT DISTINCT ON (hc.name) hc.name
                             FROM hrpac_candidates_hrpack_tags AS t
                             JOIN hrpac_candidates AS hc on t.candidate_id = hc.id
                             JOIN hrpac_tags AS ht on ht.id =t.tag_id
                             WHERE  ht.name =:tag
                             and hc.deleted =0
                             order by hc.name, hc.date_entered DESC LIMIT 25;""")
                    .addParameter("tag", tag)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список кандидатов с вхождением фразы в тексте резюме
     */
    public List<String> getListCandidatesResumeByPhrase(String value) {
        String query = format("select * from hrpac_candidates_resume_text hcrt where hcrt.candidate_resume_text like %s;",
                "'%" + value + "%'");
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalarList(String.class);
        }
    }


    /**
     * Получить список кандидатов отфильтрованных по полю
     *
     * @param field - поле для фильтрации
     *              По умолчанию сортировка происходит по date_entered, desc
     */
    public List<String> getListCandidatesByFilter(FilterModalWindow.CandidateFiller field, String value, boolean containsValue) {
        String query = format("SELECT name FROM hrpac_candidates hc WHERE deleted=0 AND %s ILIKE %s ORDER BY date_entered DESC LIMIT 25;",
                field.getDbName(), containsValue ? "'%" + value + "%'" : "'" + value + "'");
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalarList(String.class);
        }
    }


    /**
     * Получить количество кандидатов отфильтрованных по полю
     *
     * @param field - поле для фильтрации
     *              По умолчанию сортировка происходит по date_entered, desc
     */
    public synchronized int getCountCandidatesByFilter(FilterModalWindow.CandidateFiller field, String value, boolean containsValue) {
        String query = String.format("SELECT COUNT(*) FROM hrpac_candidates hc WHERE deleted=0 AND %s LIKE '%s';",
                field.getDbName(), containsValue ? "%" + value + "%" : value);
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить количество кандидатов отфильтрованных по полю
     *
     * @param field - поле для фильтрации
     *              По умолчанию сортировка происходит по date_entered, desc
     */
    public synchronized int getCountCandidatesAllWords(FilterModalWindow.CandidateFiller field, String value) {
        String[] values = value.split(" ");
        StringBuilder queryBuilder = new StringBuilder();
        Arrays.stream(values).iterator()
                .forEachRemaining(str -> {
                            queryBuilder.append(format("SELECT * FROM hrpac_candidates hc WHERE deleted=0 AND %s similar to %s ",
                                    field.getDbName(), "'%" + str + "%'"));
                            queryBuilder.append("intersect ");
                        }
                );
        queryBuilder.delete(queryBuilder.length() - 11, queryBuilder.length());
        String query = queryBuilder.append(";").toString();
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalarList(String.class).size();
        }
    }

    /**
     * Получить список кандидатов отфильтрованных по двум полям
     *
     * @param field1 - 1ое поле для фильтрации
     * @param field2 - 2ое поле для фильтрации
     *               По умолчанию сортировка происходит по date_entered, desc
     */
    public List<String> getListCandidatesByTwoFilter(FilterModalWindow.CandidateFiller field1, String value1, FilterModalWindow.CandidateFiller field2, String value2) {
        String filter1 = field1.getDbName() + "='" + value1 + "'";
        String filter2 = field2.getDbName() + "='" + value2 + "'";
        try (Connection connection = open()) {
            return connection.createQuery(format(
                            "SELECT * FROM hrpac_candidates hc WHERE deleted=0 and %s AND %s ORDER BY date_entered DESC LIMIT 25;",
                            filter1, filter2))
                    .executeAndFetch(CandidateModel.class)
                    .stream()
                    .map(CandidateModel::getName)
                    .map(name -> name == null || name.isEmpty() ? "Нет данных" : name)
                    .toList();
        }
    }

    /**
     * Получить общее количество кандидатов отфильтрованных по каждому из двух полей
     *
     * @param field1 - 1ое поле для фильтрации
     * @param field2 - 2ое поле для фильтрации
     *               По умолчанию сортировка происходит по date_entered, desc
     */
    public synchronized int getCountCandidatesByTwoFilter(FilterModalWindow.CandidateFiller field1, String value1, FilterModalWindow.CandidateFiller field2, String value2) {
        String filter1 = field1.getDbName() + " LIKE '%" + value1 + "%'";
        String filter2 = field2.getDbName() + " LIKE '%" + value2 + "%'";
        try (Connection connection = open()) {
            return connection.createQuery(format(
                            "SELECT COUNT(*) FROM hrpac_candidates WHERE deleted=0 and (%s OR %s);",
                            filter1, filter2))
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить список кандидатов отфильтрованных по двум полям на вакансии
     *
     * @param field1  - 1ое поле для фильтрации
     * @param field2  - 2ое поле для фильтрации
     * @param vacancy - вакансия
     *                По умолчанию сортировка происходит по date_entered, desc
     */
    public List<String> getListCandidatesByTwoFilterOnVacancy(FilterModalWindow.CandidateFiller field1, String value1, FilterModalWindow.CandidateFiller field2, String value2, VacancyModel vacancy) {
        String filter1 = field1.getDbName() + "='" + value1 + "'";
        String filter2 = field2.getDbName() + "='" + value2 + "'";
        String filter3 = "id IN (SELECT hvhc.hrpac_candidates_id FROM hrpac_vacancy_hrpac_candidates_1 hvhc WHERE hvhc.hrpac_vacancy_id='" + vacancy.getId() + "')";
        try (Connection connection = open()) {
            return connection.createQuery(format(
                            "SELECT * FROM hrpac_candidates hc WHERE deleted=0 AND %s AND %s AND %s ORDER BY date_entered DESC LIMIT 25;",
                            filter1, filter2, filter3))
                    .executeAndFetch(CandidateModel.class)
                    .stream()
                    .map(CandidateModel::getName)
                    .map(name -> name == null || name.isEmpty() ? "Нет данных" : name)
                    .toList();
        }
    }

    /**
     * Получить список отфильтрованных и отсортированных кандидатов на вакансии
     *
     * @param field     - поле для фильтрации
     * @param value     - значение для фильтрации
     * @param sortField - поле для сортировки
     * @param sortType  - тип сортировки
     * @param vacancy   - вакансия
     *                  По умолчанию сортировка происходит по date_entered, desc
     */
    public List<String> getListCandidatesByFilterAndSortOnVacancy(FilterModalWindow.CandidateFiller field, String value, SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType, VacancyModel vacancy) {
        String filter1 = field.getDbName() + " LIKE '%" + value + "%'";
        String filter2 = "id IN (SELECT hvhc.hrpac_candidates_id FROM hrpac_vacancy_hrpac_candidates_1 hvhc WHERE hvhc.hrpac_vacancy_id='" + vacancy.getId() + "')";
        try (Connection connection = open()) {
            return connection.createQuery(format(
                            "SELECT * FROM hrpac_candidates hc WHERE deleted=0 AND %s AND %s ORDER BY %s %s LIMIT 25;",
                            filter1, filter2, sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetch(CandidateModel.class)
                    .stream()
                    .map(CandidateModel::getName)
                    .map(name -> name == null || name.isEmpty() ? "Нет данных" : name)
                    .toList();
        }
    }


    /**
     * Получить средство связи кандидата (по ID)
     */
    public String getValueCommunication(String idCandidate, MeansOfCommunication communication) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT value FROM means_of_communication WHERE parent_id=:idCandidate and value_type=:type and deleted=0;""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("type", communication.getDbValue())
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить средства связи кандидата (по ID)
     */
    public List<String> getValuesCommunication(String idCandidate, MeansOfCommunication communication) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT value FROM means_of_communication WHERE parent_id=:idCandidate and value_type=:type and deleted=0;""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("type", communication.getDbValue())
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить средства связи кандидата (по ID)
     */
    public List<String> getCommunications(CandidateModel candidate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT value FROM means_of_communication WHERE parent_id=:idCandidate and deleted=0;""")
                    .addParameter("idCandidate", candidate.getId())
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить наименование активного этапа подбора кандидата на вакансии
     */
    public String getCurrentStageOfCandidateOnVacancy(CandidateModel candidate, VacancyModel vacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT hss.name  FROM hrpac_selection_stage_candidates_1 hssc join hrpac_selection_stage hss\s
                            on hssc.hrpac_selection_stage_id = hss.id\s
                            WHERE hssc.hrpac_candidates_id =:candidateId
                            and hssc.hrpac_vacancy_id =:vacancyId and hssc.this_stage =1;""")
                    .addParameter("candidateId", candidate.getId())
                    .addParameter("vacancyId", vacancy.getId())
                    .executeScalar(String.class);

        }
    }

    /**
     * Получить список кандидатов привязанных к вакансии на этапе, и отсортированных по дате изменения на этой вакансии
     */
    public List<String> getListCandidatesOnVacancyAtStage(final String idVacancy, final String nameStage) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT hc.name FROM hrpac_candidates hc RIGHT JOIN hrpac_selection_stage_candidates_1 hssc
                            ON hc.id=hssc.hrpac_candidates_id
                            WHERE hssc.hrpac_vacancy_id=:idVacancy
                            and hssc.deleted=0
                            and hssc.hrpac_selection_stage_id IN (SELECT id FROM hrpac_selection_stage hss WHERE name=:nameStage) and hssc.this_stage=1
                            ORDER BY hssc.date_modified DESC;""")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("nameStage", nameStage)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить общее количество неудаленных кандидатов
     */
    public int getCountCandidates() {
        try (Connection connection = open()) {
            return connection.createQuery("select count(*) FROM hrpac_candidates WHERE deleted = 0;")
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить кандидата по ID: {idCandidate}
     */
    public CandidateModel getCandidateByID(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT * FROM hrpac_candidates WHERE id=:idCandidate""")
                    .addParameter("idCandidate", idCandidate)
                    .executeAndFetchFirst(CandidateModel.class);
        }
    }

    /**
     * Получить "Резюме, Источник" по ID источника: {idCandidate}
     */
    public String getResumeSourceById(String idSource) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_sources  WHERE id =:idSource")
                    .addParameter("idSource", idSource)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить дату последней записи в истории кандидата
     */
    public String getDateLastHistoryRecordCandidate(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT date_created FROM hrpac_candidates_audit hca WHERE parent_id=:idCandidate ORDER BY date_created DESC;").addParameter("idCandidate", idCandidate).executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить список типов средств связи кандидата
     */
    public List<String> getValueTypeCommunication(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT value_type FROM means_of_communication moc WHERE parent_id=:idCandidate;").addParameter("idCandidate", idCandidate).executeScalarList(String.class);
        }
    }

    /**
     * Получить количество кандидатов привязанных к вакансии по ID: {idVacancy}
     */
    public int getNumberOfCandidatesOnVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(*) FROM hrpac_vacancy_hrpac_candidates_1 WHERE hrpac_vacancy_id=:idVacancy and deleted=0;")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить количество средств связи кандидата
     */
    public int getCountCommunicationCandidate(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(*) FROM means_of_communication WHERE parent_id=:idCandidate and deleted=0;")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить номер последнего созданного кандидата
     */
    public synchronized int getTotalCandidatesCount() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT COUNT(*) FROM hrpac_candidates;")
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить ID всех кандидатов c номером
     */
    public List<String> getListCandidatesIdWithNumber(int number) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_candidates hc WHERE candidates_number=:number ORDER BY date_entered ASC")
                    .addParameter("number", number)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Установить номер кандидату по ID
     */
    public void setNumber(int number, String id) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidates SET salary=:number,candidates_number=:number WHERE id=:id;")
                    .addParameter("number", number)
                    .addParameter("id", id)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить последнего созданного кандидата юзером с id
     */
    public CandidateModel getLastCandidate(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT *  FROM hrpac_candidates hc WHERE created_by =:userId order by date_modified DESC LIMIT 1;")
                    .addParameter("userId", userId)
                    .executeAndFetchFirst(CandidateModel.class);
        }
    }

    /**
     * Получить последних созданных кандидатов при импорте из таблицы
     */
    public List<CandidateModel> getLastCandidates(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT *  FROM hrpac_candidates hc WHERE created_by =:userId order by date_modified DESC;")
                    .addParameter("userId", userId)
                    .executeAndFetch(CandidateModel.class);
        }
    }

    /**
     * Получить последнего добавленного кандидата
     */
    public CandidateModel getLastCandidate() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT *  FROM hrpac_candidates hc order by date_modified DESC;")
                    .executeAndFetchFirst(CandidateModel.class);
        }
    }

    /**
     * Получить резюме кандидата
     */
    public CandidateResumeModel getCandidateResume(String candidateId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT *  FROM hrpac_candidates_resume WHERE candidate_id = :candidateId;")
                    .addParameter("candidateId", candidateId)
                    .executeAndFetchFirst(CandidateResumeModel.class);
        }
    }


    /**
     * Удаление записи средства связи по значению value в таблице means_of_communication.
     *
     * @param valueCommunication - значение средства связи для удаления.
     * @param idCandidate        - id Кандидата у которого нужно удалить средство связи.
     */
    public void deleteMeansOfCommunication(final String valueCommunication, final String idCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update means_of_communication set deleted=1 WHERE parent_id = :idCandidate and value = :valueCommunication and deleted=0")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("valueCommunication", valueCommunication)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить основной (с наименьшим sort) Email кандидата
     */
    public String getCandidateMainEmail(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT value FROM means_of_communication WHERE parent_id=:idCandidate and value_type='email' ORDER BY sort ASC LIMIT 1;")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalarList(String.class)
                    .get(0);
        }
    }

    /**
     * Получить список id-кандидатов закрывших позиции на вакансии по ID вакансии {idVacancy} в порядке убывания даты создания позиции
     */
    public List<String> getVacancyPositionCandidateId(String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT candidate_id FROM hrpac_vacancy_positions " +
                            "WHERE vacancy_id =:idVacancy and action ='closed' order by date_entered DESC;")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить форму оформления кандидата
     */
    public String getLayoutForm(String idCandidate, String idVacancy, boolean inRussian) {
        String result;
        try (Connection connection = open()) {
            result = connection.createQuery("""
                            SELECT layout_form FROM hrpac_offers WHERE candidate_id=:idCandidate AND vacancy_id=:idVacancy;""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(String.class);
        }
        if (inRussian) {
            result = switch (result) {
                case "contract_gpx" -> "Договор ГПХ";
                case "main_job" -> "Штат (Основное место работы)";
                case "term_contract" -> "Срочный договор";
                default -> result;
            };
        }
        return result;
    }

    /**
     * Установить ФИО кандидата
     */
    public void setCandidateFIO(CandidateModel candidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidates SET first_name='FirstName', middle_name='MiddleName',last_name='LastName',name='LastName FirstName MiddleName' WHERE id=:idCandidate;")
                    .addParameter("idCandidate", candidate.getId())
                    .executeUpdate();
            connection.commit();
            candidate.setFirst_name("FirstName");
            candidate.setLast_name("LastName");
            candidate.setMiddle_name("MiddleName");
            candidate.setName("LastName FirstName MiddleName");
        }
    }

    /**
     * Установить ФИО кандидата
     */
    public void setCandidateFIO(CandidateModel originalCandidate, CandidateModel targetCandidate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_candidates SET
                            first_name=:firstName,
                            middle_name=:middleName,
                            last_name=:lastName,
                            name=:name
                            WHERE id=:idCandidate;
                            """)
                    .addParameter("firstName", originalCandidate.getFirst_name())
                    .addParameter("middleName", originalCandidate.getMiddle_name())
                    .addParameter("lastName", originalCandidate.getLast_name())
                    .addParameter("name", originalCandidate.getName())
                    .addParameter("idCandidate", targetCandidate.getId())
                    .executeUpdate();
            connection.commit();
            targetCandidate.setFirst_name(originalCandidate.getFirst_name());
            targetCandidate.setLast_name(originalCandidate.getMiddle_name());
            targetCandidate.setMiddle_name(originalCandidate.getLast_name());
            targetCandidate.setName(originalCandidate.getName());
        }
    }

    /**
     * Получить значение "Delete" записи кандидата по ID кандидата
     */
    public Boolean getDeleteFieldCandidate(String idCandidate) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT deleted  FROM hrpac_candidates hc WHERE id =:idCandidate;")
                        .addParameter("idCandidate", idCandidate)
                        .executeScalar(boolean.class);
            }
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Получить значение "Delete" записи документов кандидата по ID кандидата
     */
    public Boolean getDeleteFieldCandidateDocuments(String idCandidate) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT deleted FROM hrpac_candidates_documents_1 WHERE candidates_id =:idCandidate;")
                        .addParameter("idCandidate", idCandidate)
                        .executeScalar(Boolean.class);
            }
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Получить значение "Delete" записи средств коммуникации кандидата по ID кандидата
     */
    public Boolean getDeleteFieldMeansOfCommunication(String idCandidate, String valueType) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT deleted FROM means_of_communication moc WHERE parent_id=:idCandidate and value_type=:valueType;")
                        .addParameter("idCandidate", idCandidate).addParameter("valueType", valueType)
                        .executeScalar(boolean.class);
            }
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Получить значение "Delete" записи средств коммуникации кандидата по ID кандидата
     */
    public List<Boolean> getDeleteFieldMeansOfCommunication(String idCandidate) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT deleted FROM means_of_communication moc WHERE parent_id=:idCandidate;")
                        .addParameter("idCandidate", idCandidate)
                        .executeScalarList(Boolean.class);
            }
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Получить значение "Delete" записи Резюме по ID кандидата
     */
    public List<Boolean> getDeleteCandidateResume(String idCandidate) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT deleted FROM hrpac_candidates_resume WHERE candidate_id=:idCandidate;")
                        .addParameter("idCandidate", idCandidate)
                        .executeScalarList(Boolean.class);
            }
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Получить дату встречи у кандидата по наименованию события
     */
    public String getEventTimeByCandidateAndEventName(String nameEvent, CandidateModel candidate) {
        String date;
        try (Connection connection = open()) {
            date = connection.createQuery("""
                            SELECT date_start FROM hrpac_event WHERE name =:nameEvent and hrpac_candidate_id =:candidate_id;""")
                    .addParameter("nameEvent", nameEvent)
                    .addParameter("candidate_id", candidate.getId())
                    .executeScalar(String.class);
        }
        return convertStringToLocalDateTime(date, "yyyy-MM-dd HH:mm:ss.SSSSSS", "HH:mm", 3);
    }

    /**
     * Получить ID резюме по ID кандидата
     */
    public String getResumeId(String candidateId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id FROM hrpac_candidates_resume WHERE candidate_id =:candidateId;""")
                    .addParameter("candidateId", candidateId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить значение not_duplicate у двух кандидатов по id
     */
    public Boolean getNotDuplicateFlag(String parentCandidateId, String duplicateCandidateId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT not_duplicate FROM hrpac_candidates_duplicates WHERE
                            parent_candidate_id =:parentCandidateId AND
                            duplicate_candidate_id =:duplicateCandidateId
                            ;""")
                    .addParameter("parentCandidateId", parentCandidateId)
                    .addParameter("duplicateCandidateId", duplicateCandidateId)
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Получить значение not_duplicate у двух кандидатов
     */
    public Boolean getDuplicateDeleteFlag(CandidateModel parentCandidate, CandidateModel duplicateCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT deleted FROM hrpac_candidates_duplicates WHERE
                            parent_candidate_id =:parentCandidateId AND
                            duplicate_candidate_id =:duplicateCandidateId
                            ;""")
                    .addParameter("parentCandidateId", parentCandidate.getId())
                    .addParameter("duplicateCandidateId", duplicateCandidate.getId())
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Получить значение not_duplicate у последнего дубля
     */
    public Boolean getLastDuplicateDeleteFlag() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT deleted FROM hrpac_candidates_duplicates ORDER BY date_entered DESC;
                            """)
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Получить id оффера для кандидата
     */
    public String getOfferId(String candidateId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select
                            	id
                            from
                            	hrpac_offers
                            where
                            	candidate_id = :candidateId;
                            """)
                    .addParameter("candidateId", candidateId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить случайного кандидата с непустым phone
     */
    public CandidateModel getRandomCandidateWithPhone() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select
                            	hc.*
                            from
                            	hrpac_candidates hc
                            left join means_of_communication moc on
                            	moc.parent_id = hc.id
                            where
                            	hc.deleted = 0
                            	and (moc.value_type = 'phone'
                            		and moc.value is not null)
                            order by
                            	date_entered desc
                            limit 1;
                            """)
                    .executeAndFetchFirst(CandidateModel.class);
        }
    }
}
