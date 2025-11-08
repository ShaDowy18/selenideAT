package ru.t1.consulting.talentforce.testdata.SQL;

import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.RequestModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Date;
import java.util.List;

public class SQLCoordination extends DatabaseConnectionManager {

    private final StringBuilder sb = new StringBuilder();

    public SQLCoordination() {
    }

    private void getTable(CoordinationType type) {
        sb.append(" ");
        switch (type) {
            case COORDINATION -> sb.append(CoordinationType.COORDINATION.getDbName());
            case REQUEST -> sb.append(CoordinationType.REQUEST.getDbName());
            case RESUME -> sb.append(CoordinationType.RESUME.getDbName());
            case OFFER -> sb.append(CoordinationType.OFFER.getDbName());
        }
        sb.append(" ");
    }
//--------------------ALL coordinations---------------------------


    /**
     * Получить случайную заявку
     *
     * @param type - таблица-тип заявок (общий, заявки на вакансию и т.д.)
     */
    public CoordinationModel getRandomCoordination(CoordinationType type) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("status!='not_confirmed' AND deleted=0 ORDER BY RAND() LIMIT 1;");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .executeAndFetchFirst(CoordinationModel.class);
        }
    }

    /**
     * Получить число согласований
     *
     * @param type           - тип согласования (общий, заявки на вакансию и т.д.)
     * @param isNotConfirmed - флаг not_confirmed.
     * @param userID         - ID пользователя, кем было создано согласование
     */
    public int getCountCoordination(CoordinationType type, Boolean isNotConfirmed, String userID) {
        sb.append("SELECT count(*) FROM");
        getTable(type);
        String flagEQ = isNotConfirmed ? "" : "!";
        sb.append("WHERE status").append(flagEQ).append("='not_confirmed' AND created_by=:userID;");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .addParameter("userID", userID)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить число согласований
     *
     * @param type           - тип согласования (общий, заявки на вакансию и т.д.)
     * @param isNotConfirmed - флаг not_confirmed.
     */
    public int getCountCoordination(CoordinationType type, Boolean isNotConfirmed) {
        sb.append("SELECT count(*) FROM");
        getTable(type);
        String flagEQ = isNotConfirmed ? "" : "!";
        sb.append("WHERE status").append(flagEQ).append("='not_confirmed';");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Обновить дату окончания согласования
     *
     * @param type             - тип согласования (общий, заявки на вакансию и т.д.)
     * @param coordinationTerm - необходимая дата создания заявки
     * @param id               - ID заявки
     */
    public void updateCoordinationTerm(CoordinationType type, Date coordinationTerm, String id) {
        sb.append("update");
        getTable(CoordinationType.COORDINATION);
        try (Connection connection = open()) {
            connection.createQuery(sb + "SET coordination_term=DATE(:coordinationTerm) WHERE id=:id and entity_type = :entityType;")
                    .addParameter("coordinationTerm", coordinationTerm)
                    .addParameter("entityType", type.dbName.toUpperCase())
                    .addParameter("id", id)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить список заявок по уменьшению финальной даты согласования
     */
    public List<String> getCoordinationNameList(CoordinationType type) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION))
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        sb.append("status!='not_confirmed' AND deleted=0 ORDER BY coordination_term DESC LIMIT 25");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .executeAndFetch(CoordinationModel.class)
                    .stream()
                    .map(CoordinationModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отфильтрованных по статусу заявок на вакансии
     */
    public List<String> getStatusFilterList(CoordinationType type, String status) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("status=:status AND deleted=0 ORDER BY coordination_term DESC LIMIT 25;");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .addParameter("status", status)
                    .executeAndFetch(CoordinationModel.class)
                    .stream()
                    .map(CoordinationModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных заявок на вакансии
     */
    public List<String> getListBySorting(CoordinationType type, SortingModalWindow.SortField sortField,
                                         SortingModalWindow.SortType sortType, Integer limitNum) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("status!='not_confirmed' AND deleted=0 ORDER BY %s %s LIMIT ").append(limitNum);
        try (Connection connection = open()) {
            return connection.createQuery(String.format(sb.toString(), sortField.getDbName(), sortType.getDbValue()))
                    .executeAndFetch(CoordinationModel.class)
                    .stream()
                    .map(CoordinationModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных заявок на вакансии
     */
    public List<String> getListBySorting(CoordinationType type, UserModel author, String name, Date finalDate) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("""
                status!='not_confirmed'
                 AND deleted=0
                 AND created_by=:author
                 AND name=:name
                 AND coordination_term=:finalDate
                 ORDER BY coordination_term DESC LIMIT 25;""");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .addParameter("author", author.getId())
                    .addParameter("name", name)
                    .addParameter("finalDate", finalDate)
                    .executeAndFetch(CoordinationModel.class)
                    .stream()
                    .map(CoordinationModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных заявок на вакансии
     */
    public List<String> getListBySorting(CoordinationType type, UserModel author, String name, Date finalDate, Integer number) {
        sb.append("SELECT * FROM hrpac_coordination WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("""
                status!='not_confirmed'
                 AND deleted=0
                 AND created_by=:author
                 AND name=:name
                 AND coordination_term=:finalDate
                 AND coordination_requests_number=:number
                 ORDER BY coordination_term DESC LIMIT 25;""");
        try (Connection connection = open()) {
            return connection.createQuery(sb.toString())
                    .addParameter("author", author.getId())
                    .addParameter("name", name)
                    .addParameter("finalDate", finalDate)
                    .addParameter("number", number)
                    .executeAndFetch(CoordinationModel.class)
                    .stream()
                    .map(CoordinationModel::getName)
                    .toList();
        }
    }

    /**
     * Получить список отсортированных заявок на вакансии
     */
    public List<String> getAuthorSortingList(CoordinationType type, SortingModalWindow.SortType sortType, Integer limitNum) {
        sb.append("SELECT u.id FROM users u RIGHT JOIN hrpac_coordination hc ON u.id =hc.created_by WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("hc.status!='not_confirmed' AND hc.deleted=0 ORDER BY u.last_name %s LIMIT %s;");
        try (Connection connection = open()) {
            return connection.createQuery(String.format(String.valueOf(sb), sortType.getDbValue(), limitNum.toString()))
                    .executeScalarList(String.class)
                    .stream()
                    .map(id -> {
                        UserModel user = sql.getSQLUsers().getUserById(id);
                        return user.getLast_name() + " " + user.getFirst_name();
                    })
                    .toList();
        }
    }

    /**
     * Получить список отсортированных и отфильтрованных по статусу заявок на вакансии
     */
    public List<String> getAuthorFilterSortingList(CoordinationType type, SortingModalWindow.SortType sortType, Integer limitNum) {
        sb.append("SELECT u.id FROM users u RIGHT JOIN hrpac_coordination hc ON u.id =hc.created_by WHERE ");
        if (!type.equals(CoordinationType.COORDINATION)) {
            sb.append("entity_type='").append(type.getDbName()).append("' AND ");
        }
        sb.append("hc.status!='not_confirmed' AND hc.status = 'on_approval' AND hc.deleted=0 ORDER BY u.last_name %s LIMIT %s;");
        try (Connection connection = open()) {
            return connection.createQuery(String.format(String.valueOf(sb), sortType.getDbValue(), limitNum.toString()))
                    .executeScalarList(String.class)
                    .stream()
                    .map(id -> {
                        UserModel user = sql.getSQLUsers().getUserById(id);
                        return user.getLast_name() + " " + user.getFirst_name();
                    })
                    .toList();
        }
    }

//--------------------hrpac_coordination_plans---------------------------

    /**
     * Получить наличие записи плана в БД по id согласования
     */
    public Boolean isCoordinationPLanExist(String coordinationId) {
        try (Connection connection = open()) {
            return !connection.createQuery("""
                            select
                            	id
                            from
                            	hrpac_coordination_plans
                            where
                            	hrpac_coordination_id = :coordinationId;""")
                    .addParameter("coordinationId", coordinationId)
                    .executeScalar(String.class)
                    .isEmpty();
        }
    }


//--------------------hrpac_coordination---------------------------

    /**
     * Получить заявку по id
     */
    public CoordinationModel getCoordination(String idRequest) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_coordination where id=:idRequest;")
                    .addParameter("idRequest", idRequest)
                    .executeAndFetchFirst(CoordinationModel.class);
        }
    }

    /**
     * Получить заявку по name
     */
    public CoordinationModel getCoordinationByEntityId(String entityId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select
                            	id,
                            	status,
                            	entity_type,
                            	entity_id
                            from
                            	hrpac_coordination
                            where
                                entity_id=:entityId;""")
                    .addParameter("entityId", entityId)
                    .executeAndFetchFirst(CoordinationModel.class);
        }
    }

    /**
     * Получить число согласований
     */
    public int getCountCoordination() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(*) FROM hrpac_coordination WHERE status !='not_confirmed' AND deleted=0" +
                            " and (hrpac_coordination_scenarios_id is not null and hrpac_coordination_scenarios_id != '');")
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить статус согласования по ID заявки
     */
    public String getStatusCoordination(String requestId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT status FROM hrpac_coordination WHERE entity_id=:requestId;")
                    .addParameter("requestId", requestId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить номер согласования по ID заявки
     */
    public Integer getNumberCoordination(String requestId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT coordination_requests_number FROM hrpac_coordination WHERE entity_id=:requestId;")
                    .addParameter("requestId", requestId)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить ID последней созданной заявки
     */
    public String getLastCoordinationIDByUser(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_coordination WHERE created_by =:userId order by date_entered desc;")
                    .addParameter("userId", userId)
                    .executeScalar(String.class);
        }
    }

//--------------------hrpac_coordination_requests---------------------------

    /**
     * Получить ID последней созданной заявки
     */
    public String getLastRequestByUser(String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_coordination_requests hcr WHERE created_by =:userId order by date_entered desc;")
                    .addParameter("userId", userId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить наименование заявки по ID
     */
    public String getRequestNameById(String requestId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_coordination_requests hcr WHERE id =:requestId;")
                    .addParameter("requestId", requestId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить статус заявки по ID
     */
    public String getStatusRequest(String requestId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT status FROM hrpac_coordination_requests WHERE id =:requestId;")
                    .addParameter("requestId", requestId)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить номер заявки по ID
     */
    public Integer getNumberRequest(String requestId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT coordination_requests_number FROM hrpac_coordination_requests WHERE id =:requestId;")
                    .addParameter("requestId", requestId)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить заявку на вакансию по id
     */
    public RequestModel getCoordinationRequest(String idRequest) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_coordination_requests where id=:idRequest;")
                    .addParameter("idRequest", idRequest)
                    .executeAndFetchFirst(RequestModel.class);
        }
    }

    /**
     * Получить последнюю созданную заявку на вакансию
     */
    public RequestModel getLastCoordinationRequest() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_coordination_requests order by date_entered DESC;")
                    .executeAndFetchFirst(RequestModel.class);
        }
    }

    /**
     * Удалить неподтвержденные заявки на вакансию
     */
    public void deleteNotConfirmedRequest() {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE hrpac_coordination_requests SET deleted=1 WHERE status ='not_confirmed';")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить заявку
     */
    public void deleteRequest(String requestId) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE hrpac_coordination_requests SET deleted=1 WHERE id =:requestId;")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить статус активности этапа согласования
     */
    public boolean getStatusOfActiveOfStage(String requestID, int stageNumber) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT is_active FROM hrpac_coordination_stages hcs " +
                            "WHERE hrpac_coordination_request_id =:requestID and execution_order =:stageNumber;")
                    .addParameter("requestID", requestID)
                    .addParameter("stageNumber", stageNumber - 1)
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Получить статус согласующего на этапе с наименованием {stage}
     */
    public List<String> getStatusOfActiveOfStage(String requestID, String stageName) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT status from hrpac_coordination_stage_results
                            WHERE hrpac_coordination_request_id =:requestID
                            and hrpac_coordination_stage_id in (SELECT id from hrpac_coordination_stages
                            WHERE name =:stageName and hrpac_coordination_request_id =:requestID);""")
                    .addParameter("requestID", requestID)
                    .addParameter("stageName", stageName)
                    .executeScalarList(String.class);
        }
    }

    @Getter
    public enum CoordinationType {
        COORDINATION("Согласование", "hrpac_coordination"),
        REQUEST("Вакансия", "HRPAC_COORDINATION_REQUESTS"),
        RESUME("Резюме", "HRPAC_CANDIDATES_RESUME"),
        OFFER("Оффер", "HRPAC_OFFERS");

        private final String name;
        private final String dbName;

        CoordinationType(String name, String dbName) {
            this.name = name;
            this.dbName = dbName;
        }
    }

    @Getter
    public enum CoordinationStatus {
        COORDINATION("Согласование", "hrpac_coordination"),
        REQUEST("Вакансия", "hrpac_coordination_requests"),
        RESUME("Резюме", "hrpac_candidates_resume"),
        OFFER("Оффер", "hrpac_offers");

        private final String name;
        private final String dbName;

        CoordinationStatus(String name, String dbName) {
            this.name = name;
            this.dbName = dbName;
        }
    }
}
