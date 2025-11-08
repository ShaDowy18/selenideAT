package ru.t1.consulting.talentforce.testdata.SQL;

import io.qameta.allure.Step;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.utils.CommentDatabaseConnectionManager;
import java.util.List;

public class SQLComments extends CommentDatabaseConnectionManager {

    /**
     * Проверка наличия комментария во вкладке у кандидата {idCandidate}
     */
    public boolean checkCommentFromCandidate(final String idCandidate,final String idAuthor, final String nameMentioned, final String idMentioned, final String textComment) {
        try (Connection connection = open()) {
            String expectedContent = "<p><span class=\"mention\" data-mention=\"@" + nameMentioned +
                    "\" data-user-id=\"" + idMentioned + "\">@" + nameMentioned +
                    "</span>" + textComment + "</p>";
            String result = connection.createQuery("select id from comment where is_deleted = false " +
                            "AND author_id=:idAuthor " +
                            "AND content = :content " +
                            "AND object_id=:idCandidate")
                    .addParameter("idAuthor", idAuthor)
                    .addParameter("content", expectedContent)
                    .addParameter("idCandidate", idCandidate)
                    .executeScalar(String.class);
            return result != null;
        }
    }

    /**
     * Удалить комментарии по object_id (родительский модуль)
     */
    @Step("Удаление комментария")
    public void deleteComment(String entityId) {
        try (Connection connection = open()) {
            connection.createQuery("update comment set is_deleted=true where object_id=:entityId;")
                    .addParameter("entityId", entityId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить список комментариев, отсортированных по дате создания (desc)
     */
    public List<String> getListOfComment(String entityId) {
        try (Connection connection = open()) {
            return connection.createQuery("Select id from comment where object_id=:entityId ORDER BY created_date desc;")
                    .addParameter("entityId", entityId)
                    .executeScalarList(String.class);
        }
    }
}