package ru.t1.consulting.talentforce.testdata.SQL;

import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class SQLVacancies extends DatabaseConnectionManager {

    /**
     * Получить id "Шаблона этапа подбора" по id вакансии:
     */
    public String getStageTemplateIdOnVacancy(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id
                            FROM stage_templates s
                            WHERE s.id IN (SELECT sthv.stage_templates_id
                            FROM stage_templates_hrpac_vacancy sthv WHERE sthv.hrpac_vacancy_id=:vacancyId);""")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить ID Наименования вакансии:
     */
    public String getVacancyNameId(String vacancyName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_vacancy_names WHERE name = :vacancyName")
                    .addParameter("vacancyName", vacancyName)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить количество всех вакансий
     */
    public synchronized int getTotalVacancyCount() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT COUNT(*) FROM hrpac_vacancy")
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Удалить Наименование вакансии
     */
    public void deleteVacancyName(String VacancyName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update hrpac_vacancy_names set deleted=1 WHERE name =:VacancyName;")
                    .addParameter("VacancyName", VacancyName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * "Получить 'Уровень сложности вакансии' по id")
     */
    public String getDifficultyLevel(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM hrpac_vacancy_difficulty_level hvdl
                            WHERE hvdl.id IN (SELECT hv.hrpac_vacancy_difficulty_level_id
                            FROM hrpac_vacancy hv WHERE hv.id=:vacancyId);""")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Список желательных навыков", которые присутствуют на вакансии по ID: {idVacancy}
     */
    public List<String> getListDesirableSkillOnVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_skills hs LEFT JOIN hrpac_skills_hrpac_vacancy hshv
                            ON hs.id=hshv.hrpac_skills_id WHERE hshv.deleted=0 AND hshv.hrpac_vacancy_id=:idVacancy and hshv.skill_type='desirable';
                            """).addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список отсортированных вакансий
     */
    public List<String> getListVacanciesBySort(SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType) {
        try (Connection connection = open()) {
            return connection.createQuery(String.format("""
                                    SELECT * FROM hrpac_vacancy hc WHERE deleted=0
                                    AND hrpac_vacancy_statuses_id_c not in (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Отменена', 'Закрыта'))
                                    ORDER BY %s %s LIMIT 25;""",
                            sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetch(VacancyModel.class)
                    .stream()
                    .map(VacancyModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных вакансий
     */
    public List<String> getListVacanciesAttachmentBySort(SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType) {
        try (Connection connection = open()) {
            return connection.createQuery(String.format("""
                                    SELECT * FROM hrpac_vacancy hc WHERE deleted=0
                                    AND hrpac_vacancy_statuses_id_c in (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Открыта'))
                                    ORDER BY %s %s LIMIT 25;""",
                            sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetch(VacancyModel.class)
                    .stream()
                    .map(VacancyModel::getName)
                    .toList();
        }
    }

    /**
     * Настроить этап "Подготовка к выходу" по умолчанию (на этапе только одно действие "Заявка на выход: вывод формы")
     */
    public void setDefaultActionAtPrepareToExit() {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE hrpac_selection_stage SET selection_stage_actions=:action WHERE name=:name;")
                    .addParameter("action", "[{\"actions\":\"HRPAC_NEW_EPLOYEE_EXIT\",\"skip\":\"0\"}]")
                    .addParameter("name", "Подготовка к выходу")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить список этапов, на которые возможен массовый перевод
     */
    public List<String> getMassTransferFlag() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select
                            	"name"
                            from
                            	hrpac_selection_stage
                            where
                            	available_for_mass_transfer = 1
                            	and deleted = 0
                            	and activity = 1
                            order by
                            	position_sort asc;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список наименований этапов подбора основного шаблона
     */
    public List<String> getListOfStageNameOfTemplate(String nameTemplate) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT stage.name
                            FROM stage_templates_hrpac_selection_stage_1 temp
                            join hrpac_selection_stage stage on temp.hrpac_selection_stage_id = stage.id
                            WHERE stage.deleted = 0 AND
                             temp.stage_templates_id in(select id from stage_templates WHERE name=:nameTemplate)
                            and temp.deleted =0 ORDER BY sort ASC;""")
                    .addParameter("nameTemplate", nameTemplate)
                    .executeScalarList(String.class)
                    .stream()
                    .distinct()
                    .collect(Collectors.toList());
        }
    }

    /**
     * Получить "Рекрутера" на вакансии по ее ID: {idVacancy}
     */
    public UserModel getRecruiterVacancy(final String idVacancy) {
        String idUser;
        try (Connection connection = open()) {
            idUser = connection.createQuery("SELECT assigned_user_id FROM hrpac_vacancy hv WHERE id=:idVacancy and deleted=0")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(String.class);
        }
        return sql.getSQLUsers().getUserById(idUser);
    }

    /**
     * Получить количество ОТКРЫТЫХ вакансий при сортировке по фильтру Локация
     */
    public List<String> getListOpenVacanciesByLocation(String... value) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_vacancy WHERE deleted=0 AND hrpac_cities_id_c in(:cities)
                            AND hrpac_vacancy_statuses_id_c IN (SELECT id FROM hrpac_vacancy_statuses WHERE name='Открыта')
                            ORDER BY date_entered DESC LIMIT 25;""")
                    .addParameter("cities", List.of(value))
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить вакансию по ID: {idVacancy}
     */
    public VacancyModel getVacancyByID(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT * FROM hrpac_vacancy WHERE id=:idVacancy""")
                    .addParameter("idVacancy", idVacancy)
                    .executeAndFetchFirst(VacancyModel.class);
        }
    }

    /**
     * Получить случайное наименование/id поля "Наименование вакансии"
     */
    public SQL.NameId getRandomTitleVacancy() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id, name FROM hrpac_vacancy_names WHERE deleted=0
                             ORDER BY random() LIMIT 1;""")
                    .executeAndFetch(SQL.NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля "Причина открытия вакансии"
     */
    public SQL.NameId getRandomReasonForOpening() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_reason_for_opening WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(SQL.NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование поля "Направление/блок"
     */
    public String getRandomDirection() {
        String direction;
        try (Connection connection = open()) {
            direction = connection.createQuery("""
                            SELECT direction_section
                            FROM (
                                SELECT id, direction_section, COUNT(*) as cnt
                                FROM hrpac_vacancy
                                WHERE direction_section != ''
                                GROUP BY direction_section, id
                                ORDER BY direction_section, RANDOM()
                            ) AS cte
                            GROUP BY cte.direction_section;""")
                    .executeScalar(String.class);
            direction = switch (direction) {
                case "auto_testing" -> "Авто тестирование";
                case "business" -> "Бизнес Анализ";
                case "manual_testing" -> "Ручное тестирование";
                case "project_manager" -> "Руководитель проектов";
                case "management" -> "Менеджмент";
                case "front_development" -> "Front разработка";
                case "devops_development" -> "DevOps разработка";
                case "uxui_development" -> "UX/UI разработка";
                case "system_analysis" -> "Системный Анализ";
                case "back_development" -> "Back разработка";
                case "mobile_development" -> "Mobile разработка";
                case "siebel_analysis" -> "Siebel Анализ";
                case "siebel_development" -> "Siebel разработка";
                default -> null;
            };
            return direction;
        }
    }

    /**
     * Получить случайное наименование/id поля "Отдел"
     */
    public SQL.NameId getRandomDepartment() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_departments WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(SQL.NameId.class).get(0);
        }
    }

    /**
     * "Получить 'Отдел' по id")
     */
    public String getDepartment(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM hrpac_departments hd
                            WHERE hd.id IN (SELECT hv.hrpac_departments_id_c
                            FROM hrpac_vacancy hv WHERE hv.id=:vacancyId);""")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * "Получить наименование 'Отдел' по id")
     */
    public String getDepartmentById(String departmentId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM hrpac_departments hd
                            WHERE id = :departmentId;""")
                    .addParameter("departmentId", departmentId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить список не архивных вакансий, где пользователь {user} является Рекрутером или доп. рекрутером
     */
    public List<SQL.NameId> getListOfVacanciesWhereUserIsRecruiter(String idUser) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT DISTINCT ON (vac.id, vac."name") vac.id, vac."name"
                             FROM hrpac_vacancy vac LEFT JOIN user_ram usr on vac.id = usr.parent_id
                             WHERE vac.deleted = 0
                             AND vac.hrpac_vacancy_statuses_id_c IN (SELECT id FROM hrpac_vacancy_statuses WHERE name NOT IN ('Закрыта', 'Отменена'))
                             AND (vac.assigned_user_id = :idUser
                             OR (usr.parent_type = 'additional_assigned' and usr.user_id_c = :idUser))
                            ORDER BY vac.id, vac."name", vac.date_entered DESC LIMIT 25;""")
                    .addParameter("idUser", idUser)
                    .executeAndFetch(SQL.NameId.class);
        }
    }

    /**
     * Выбрать ID статуса вакансии по названию: {nameStatus}
     */
    public String getIdStatusVacancy(final String nameStatus) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_vacancy_statuses WHERE deleted = 0 and name = :nameStatus")
                    .addParameter("nameStatus", nameStatus).executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить неактивный статус вакансии
     */
    public String getInactiveStatus() {
        try (Connection connection = open()) {
            //todo убрать условия на статус "открыта", когда выполнится задача HRCRM-10027
            return connection.createQuery("SELECT name FROM hrpac_vacancy_statuses hvs WHERE enabled=0 AND name!='Открыта' ORDER BY random() LIMIT 1;")
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Наименование статуса" вакансии по ее ID: {idVacancy}
     */
    public String getNameStatusVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_vacancy_statuses hvs WHERE hvs.id IN (SELECT hv.hrpac_vacancy_statuses_id_c FROM hrpac_vacancy hv WHERE hv.id=:idVacancy)")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Бизнес Юнит" вакансии по ID: {idVacancy}
     */
    public String getBusinessUnitVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_business_units hbu WHERE hbu.id IN (SELECT hv.hrpac_business_units_id_c FROM hrpac_vacancy hv WHERE hv.id=:idVacancy)")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Бизнес Юнит"  по ID: {nameBusinessUnit}
     */
    public String getBusinessUnit(final String nameBusinessUnit) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_business_units hbu WHERE name=:nameBusinessUnit;")
                    .addParameter("nameBusinessUnit", nameBusinessUnit)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить наименование "Бизнес Юнит" по ID: {nameBusinessUnit}
     */
    public String getBusinessUnitById(final String businessUnitID) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_business_units WHERE id=:businessUnitID;")
                    .addParameter("businessUnitID", businessUnitID)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Локация" вакансии по ее ID: {idVacancy}
     */
    public String getLocationVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_cities hc WHERE hc.id IN (SELECT hv.hrpac_cities_id_c FROM hrpac_vacancy hv WHERE hv.id=:idVacancy)")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить значение поля "Проект" на вакансии: {idVacancy}
     */
    public String getVacancyProject(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM project p WHERE deleted=0 AND id IN (SELECT project_id_c FROM hrpac_vacancy hv WHERE hv.id=:idVacancy AND deleted=0)")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить значение поля "Проект" на вакансии: {idVacancy}
     */
    public SQL.NameId getRandomProject() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name  FROM project WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(SQL.NameId.class).get(0);
        }
    }

    /**
     * Получить значение поля "Проект" на вакансии: {idVacancy}
     */
    public String getProject(final String idProject) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM project p WHERE deleted=0 AND id=:idProject")
                    .addParameter("idProject", idProject)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить значение поля "Описание" для проекта на вакансии: {idVacancy}
     */
    public String getProjectDescription(final String idProject) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT description FROM project p WHERE deleted=0 AND id=:idProject")
                    .addParameter("idProject", idProject)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Добавить описание проекта
     */
    public void addProjectDescription(String idProject, String value) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE project SET description = :value WHERE  id = :idProject")
                    .addParameter("idProject", idProject)
                    .addParameter("value", value)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить дату последней записи в истории вакансии
     */
    public LocalDateTime getDateLastHistoryRecordVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return LocalDateTime.parse(connection.createQuery("SELECT date_created FROM hrpac_vacancy_audit WHERE parent_id=:idVacancy ORDER BY date_created DESC;")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(String.class), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S")).plusHours(3);
        }
    }

    /**
     * Проверка присутствия навыка на вакансии: {idVacancy}, {idSkill}
     */
    public boolean checkSkillOnVacancy(final String idVacancy, final String idSkill) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT COUNT(1) FROM hrpac_skills_hrpac_vacancy hshv WHERE deleted=0 and hrpac_skills_id=:idSkill and hrpac_vacancy_id=:idVacancy")
                    .addParameter("idSkill", idSkill)
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(Integer.class) >= 1;
        }
    }

    /**
     * Проверка присутствия пользователя в блоке Участники на вакансии
     */
    public boolean checkUserOnVacancy(final String idVacancy, final String idUSer) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(1) FROM user_ram ur WHERE parent_id=:idVacancy AND user_id_c=:idUSer")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idUSer", idUSer)
                    .executeScalar(Integer.class) >= 1;
        }
    }

    /**
     * Проверка присутствия пользователя в блоке Участники на вакансии
     */
    public boolean checkUserOnVacancyAsAddRecruiter(String idVacancy, String idUSer) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(1) FROM user_ram ur WHERE parent_id=:idVacancy AND user_id_c=:idUSer and parent_type ='additional_assigned'")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idUSer", idUSer)
                    .executeScalar(Integer.class) >= 1;
        }
    }

    /**
     * Получить "Грейд" на вакансии по ее ID: {idVacancy}
     */
    public String getGradeVacancy(final String idVacancy) {
        String grade;
        try (Connection connection = open()) {
            grade = connection.createQuery("SELECT grade FROM hrpac_vacancy WHERE id =:idVacancy;")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
        grade = switch (grade) {
            case "^grade1^" -> "Грейд 1";
            case "^grade2^" -> "Грейд 2";
            case "^grade3^" -> "Грейд 3";
            case "^grade4^" -> "Грейд 4";
            case "^grade5^" -> "Грейд 5";
            case "^grade6^" -> "Грейд 6";
            case "^intern^" -> "Стажёр";
            default -> null;
        };
        return grade;
    }

    /**
     * Получить количество открытых позиций на вакансии по ID: {idVacancy}
     */
    public int getCountOpenPositions(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT SUM(hv.amount+(SELECT COALESCE(SUM(hav.addition_amount), 0)
                            FROM hrpac_amount_vacancy hav WHERE hav.hrpac_vacancy_id_c=:idVacancy)) as sum
                            FROM hrpac_vacancy hv
                            WHERE id=:idVacancy and deleted=0;""")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(int.class);
        }
    }

    /**
     * Получить список статусов позиций на вакансии по ID вакансии {idVacancy} в порядке убывания даты создания позиции
     */
    public List<String> getVacancyPositionStatus(String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT action FROM hrpac_vacancy_positions WHERE vacancy_id =:idVacancy ORDER BY date_entered DESC;""")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить Директор проекта/Руководитель проекта на вакансии по ее ID: {idVacancy}")
     */
    public UserModel getVacancyProjectDirector(final String idVacancy) {
        try (Connection connection = open()) {
            String id = connection.createQuery("SELECT user_id_c FROM hrpac_vacancy WHERE deleted=0 and id=:idVacancy;")
                    .addParameter("idVacancy", idVacancy).
                    executeScalar(String.class);
            return connection.createQuery("SELECT * FROM users WHERE id=:id;")
                    .addParameter("id", id)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Получить Директор БЮ/Зам. директора БЮ на вакансии по ее ID: {idVacancy}")
     */
    public UserModel getVacancyBUDirector(final String idVacancy) {
        try (Connection connection = open()) {
            String id = connection.createQuery("SELECT user_id1_c FROM hrpac_vacancy WHERE deleted=0 and id=:idVacancy;")
                    .addParameter("idVacancy", idVacancy).
                    executeScalar(String.class);
            return connection.createQuery("SELECT * FROM users WHERE id=:id;")
                    .addParameter("id", id)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Получить участника на вакансии по ее ID: {idVacancy}")
     */
    public UserModel getVacancyMember(VacancyModel vacancy, Members member) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT * FROM users u WHERE id IN
                            (SELECT user_id_c FROM user_ram
                            WHERE parent_id = :idVacancy
                            and parent_type = :member);""")
                    .addParameter("idVacancy", vacancy.getId())
                    .addParameter("member", member)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Изменить pdf-шаблон у вакансии
     */
    public void editPdfTemplateOfVacancy(String templateId, String vacancyId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE  hrpac_vacancy SET template_id=:templateId WHERE id=:vacancyId;")
                    .addParameter("templateId", templateId)
                    .addParameter("vacancyId", vacancyId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить "Наименование вакансии" по ID: {vacancyId}
     */
    public String getVacancyNameById(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_vacancy WHERE id = :vacancyId")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * "Получить 'Причина открытия вакансии' по id")
     */
    public String getReasonForOpening(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM hrpac_reason_for_opening hrfo
                            WHERE hrfo.id IN (SELECT hv.reason_for_opening_id
                            FROM hrpac_vacancy hv WHERE hv.id=:vacancyId);""")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить "Список ключевых навыков", которые присутствуют на вакансии по ID: {idVacancy}
     */
    public List<String> getListKeySkillOnVacancy(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_skills hs LEFT JOIN hrpac_skills_hrpac_vacancy hshv
                            ON hs.id=hshv.hrpac_skills_id WHERE hshv.deleted=0 AND hshv.hrpac_vacancy_id=:idVacancy and hshv.skill_type='stack';
                            """).addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить количество всех не архивных вакансий
     */
    public int getCountActiveVacancy() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT count(*) FROM hrpac_vacancy hv WHERE deleted = 0
                            and hrpac_vacancy_statuses_id_c
                            not IN (SELECT id FROM hrpac_vacancy_statuses WHERE name in('Отменена', 'Закрыта'));""")
                    .executeScalar(int.class);
        }
    }

    /**
     * Получить список вакансий с вхождением подстроки в поля HRPAC_VACANCY_USER_NAME или NAME
     */
    public List<String> getListVacanciesByName(String name) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_vacancy hv WHERE deleted=0
                            AND (hrpac_vacancy_user_name LIKE :name OR name LIKE :name)
                            AND hrpac_vacancy_statuses_id_c NOT IN (SELECT id FROM hrpac_vacancy_statuses WHERE name in('Отменена', 'Закрыта'))
                            ORDER BY date_entered DESC LIMIT 25;""")
                    .addParameter("name", "%" + name + "%")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список вакансий с сортировкой по умолчанию (date_entered, desc)
     */
    public List<String> getListVacanciesDefaultSorting() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_vacancy hv WHERE deleted=0
                            AND hrpac_vacancy_statuses_id_c NOT IN (SELECT id FROM hrpac_vacancy_statuses WHERE name in('Отменена', 'Закрыта'))
                            ORDER BY date_entered DESC LIMIT 200;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список вакансий с фильтром по статусу и пользовательскому наименованию
     */
    public List<String> getListVacanciesWithStatusAndCustomName(String name, List<String> status) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_vacancy hv WHERE deleted=0
                            AND (hrpac_vacancy_user_name LIKE :name OR name LIKE :name)
                            AND hrpac_vacancy_statuses_id_c  IN (SELECT id FROM hrpac_vacancy_statuses WHERE name IN(:status))
                            ORDER BY date_entered DESC LIMIT 25;""")
                    .addParameter("name", "%" + name + "%")
                    .addParameter("status", status)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список вакансий отфильтрованных по полю
     *
     * @param field          - поле для фильтрации
     * @param value          - значение поля
     * @param myVacancy      - чек-бокс "Только мои вакансии"
     * @param archiveVacancy - чек-бокс "Архивные вакансии"
     *                       По умолчанию сортировка происходит по date_entered, desc
     */
    public List<String> getListVacanciesByFilter(FilterModalWindow.VacancyFiller field, String value, String idUser, boolean myVacancy, boolean archiveVacancy) {
        String archiveVacancySql = "AND hrpac_vacancy_statuses_id_c %s (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Отменена', 'Закрыта'))";
        String myVacancySql = myVacancy ? "AND assigned_user_id='" + idUser + "'" : "";
        String fieldValue = (field == null || value == null) ? "" : "AND " + field.getDbName() + "='" + value + "'";
        archiveVacancySql = archiveVacancy ? String.format(archiveVacancySql, "IN") : String.format(archiveVacancySql, "NOT IN");
        String query = String.format("SELECT name FROM hrpac_vacancy WHERE deleted=0 %s %s %s ORDER BY date_entered DESC LIMIT 25;",
                fieldValue, myVacancySql, archiveVacancySql);
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список вакансий по 2 фильтрам (архивные или не архивные)
     */
    public List<String> getListVacanciesByTwoFilter(FilterModalWindow.VacancyFiller field1, String value1, boolean isContains, FilterModalWindow.VacancyFiller field2, String value2, boolean isContains2, boolean archiveVacancy) {
        String archiveVacancySql = " AND hrpac_vacancy_statuses_id_c %s (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Отменена', 'Закрыта'))";
        String sqlValue1 = isContains ? "'%" + value1 + "%'" : "'" + value1 + "'";
        String sqlValue2 = isContains2 ? "'%" + value2 + "%'" : "'" + value2 + "'";
        String fieldValue1 = (field1 == null || value1 == null) ? "" : field1.getDbName() + " LIKE " + sqlValue1;
        String fieldValue2 = (field2 == null || value2 == null) ? "" : " AND " + field2.getDbName() + " LIKE " + sqlValue2;
        archiveVacancySql = archiveVacancy ? String.format(archiveVacancySql, "IN") : String.format(archiveVacancySql, "NOT IN");
        String query = String.format("SELECT * FROM hrpac_vacancy WHERE deleted=0 and %s %s %s ORDER BY date_entered DESC LIMIT 25;",
                fieldValue1, fieldValue2, archiveVacancySql);
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeAndFetch(VacancyModel.class)
                    .stream()
                    .map(VacancyModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список вакансий по 2 фильтрам (архивные или не архивные)
     */
    public List<String> getListVacanciesByTwoFilter(FilterModalWindow.VacancyFiller field1, String value1, FilterModalWindow.VacancyFiller field2, String value2, UserModel user, boolean archiveVacancy) {
        String myVacancySql = "AND assigned_user_id='" + user.getId() + "'";
        String archiveVacancySql = " AND hrpac_vacancy_statuses_id_c %s (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Отменена', 'Закрыта'))";
        String fieldValue1 = (field1 == null || value1 == null) ? "" : " AND " + field1.getDbName() + "='" + value1 + "'";
        String fieldValue2 = (field2 == null || value2 == null) ? "" : " AND " + field2.getDbName() + "='" + value2 + "'";
        archiveVacancySql = archiveVacancy ? String.format(archiveVacancySql, "IN") : String.format(archiveVacancySql, "NOT IN");
        String query = String.format("SELECT * FROM hrpac_vacancy WHERE deleted=0 %s %s %s %s ORDER BY date_entered DESC LIMIT 25;",
                fieldValue1, fieldValue2, archiveVacancySql, myVacancySql);
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeAndFetch(VacancyModel.class)
                    .stream()
                    .map(VacancyModel::getName)
                    .toList();
        }
    }

    public List<String> getListOpenVacanciesByTwoFilter(FilterModalWindow.VacancyFiller field1, String value1, FilterModalWindow.VacancyFiller field2, String value2) {
        String fieldValue1 = (field1 == null || value1 == null) ? "" : field1.getDbName() + "='" + value1 + "'";
        String fieldValue2 = (field2 == null || value2 == null) ? "" : " AND " + field2.getDbName() + "='" + value2 + "'";
        String query = String.format("""
                        SELECT name FROM hrpac_vacancy WHERE deleted=0 and %s %s
                        AND hrpac_vacancy_statuses_id_c IN (SELECT id FROM hrpac_vacancy_statuses WHERE name='Открыта')
                        ORDER BY date_entered DESC LIMIT 25;""",
                fieldValue1, fieldValue2);
        try (Connection connection = open()) {
            return connection.createQuery(query)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить количество архивных вакансий
     */
    public int getCountArchiveVacancies() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT count(*) FROM hrpac_vacancy WHERE deleted=0\s
                            AND hrpac_vacancy_statuses_id_c\s
                            IN (SELECT id FROM hrpac_vacancy_statuses WHERE name IN('Отменена', 'Закрыта'));""")
                    .executeScalar(Integer.class);
        }
    }

    public List<String> getListVacanciesByFilter(boolean myVacancies, boolean archiveVacancies) {
        return getListVacanciesByFilter(null, null, null, myVacancies, archiveVacancies);
    }

    public List<String> getListVacanciesByFilter(FilterModalWindow.VacancyFiller field, String value) {
        return getListVacanciesByFilter(field, value, "", false, false);
    }

    public List<String> getListVacanciesByFilterInOpenStatus(FilterModalWindow.VacancyFiller field, String value) {
        String statusID = sql.getSQLVacancies().getIdStatusVacancy("Открыта");
        return getListVacanciesByTwoFilter(field, value, false, FilterModalWindow.VacancyFiller.STATUS, statusID, false, false);
    }

    public List<String> getListVacanciesByFilterInOpenStatus(FilterModalWindow.VacancyFiller field, String value, boolean isContains) {
        String statusID = sql.getSQLVacancies().getIdStatusVacancy("Открыта");
        return getListVacanciesByTwoFilter(field, value, isContains, FilterModalWindow.VacancyFiller.STATUS, statusID, false, false);
    }

    public List<String> getListVacanciesByFilter(FilterModalWindow.VacancyFiller field, String value, boolean archiveVacancy) {
        return getListVacanciesByFilter(field, value, "", false, archiveVacancy);
    }

    /**
     * Получить список наименований вакансий
     */
    public List<String> getListVacancyNames() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM  hrpac_vacancy_names hvn WHERE deleted=0 ORDER by name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список статусов вакансий
     */
    public List<String> getListVacancyStatuses() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM  hrpac_vacancy_statuses hvs WHERE deleted=0 ORDER by name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список бизнес юнитов вакансий
     */
    public List<String> getListVacancyBusinessUnits() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_business_units hbu WHERE deleted=0 ORDER BY name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список отделов вакансий
     */
    public List<String> getListVacancyDepartments() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_departments hbu WHERE deleted=0 ORDER BY name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список проектов вакансий
     */
    public List<String> getListVacancyProjects() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM project hbu WHERE deleted=0 ORDER BY name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список локация вакансий
     */
    public List<String> getListVacancyLocations() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_cities hc WHERE deleted=0 ORDER BY name ASC limit 25;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список откликов вакансии
     */
    public int getListVacancyResponses(String responseStatus, String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT count(id) FROM hrpac_candidate_responds WHERE deleted=0
                            AND check_status=:responseStatus AND vacancy_id=:idVacancy;""")
                    .addParameter("responseStatus", responseStatus)
                    .addParameter("idVacancy", idVacancy)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить последнего созданного кандидата юзером с id
     */
    public VacancyModel getLastVacancy(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT *  FROM hrpac_vacancy WHERE created_by =:userId order by date_modified DESC LIMIT 1;")
                    .addParameter("userId", userId)
                    .executeAndFetchFirst(VacancyModel.class);
        }
    }

    /**
     * Обновить поле Линейный руководитель у вакансии
     */
    public void updateLineManager(String vacancyId, String userId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE  hrpac_vacancy SET line_manager_id=:lineManagerId WHERE id=:vacancyId;")
                    .addParameter("lineManagerId", userId)
                    .addParameter("vacancyId", vacancyId)
                    .executeUpdate();
            connection.commit();
        }
    }

    public enum Members {
        technical_experts,
        additional_assigned,
        spectators,
        additional_managers
    }

    @Getter
    public enum ResponseStatus {
        ADDED("added"),
        REJECTION("rejected"),
        NEW("new");

        final String value;

        ResponseStatus(String value) {
            this.value = value;
        }
    }

}
