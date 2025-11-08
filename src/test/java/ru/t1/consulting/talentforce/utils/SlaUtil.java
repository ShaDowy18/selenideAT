package ru.t1.consulting.talentforce.utils;

import lombok.Getter;

@Getter
public class SlaUtil {

    private String text;
    private String colorName;
    private String colorRgb;

    /**
     * Расчет отображаемоемого статуса времени на этапев в зависимости от установленного времени и времени, проведенного кандидатом на этапе
     *
     * @param timeStage - установленное время на этапе (в секнудах)
     * @param timeSpent - время, которое кандидат провел на этапе (в секундах)
     * @return возвращает объект SlaUtil, в котором хранятся значения текста статуса и его цвета
     */
    public static SlaUtil calculateTimeNew(int timeStage, int timeSpent) {
        int daysStage = timeStage / 60 / 60 / 24 + 1;
        int timeLeft = timeStage - timeSpent;
        SlaUtil slaUtil = new SlaUtil();
        int daysSpent = (int) Math.floor((double) timeSpent / 60 / 60 / 24);
        if (timeSpent < timeStage && timeLeft > 86400) {
            int daysLeft = daysStage - daysSpent;
            slaUtil.text = "Осталось " + daysLeft + "дн";
            slaUtil.colorName = "grey";
            slaUtil.colorRgb = "rgba(218, 223, 228, 1)";
        }
        if (timeLeft >= 1 && timeLeft <= 86400) {
            slaUtil.text = "Последний день";
            slaUtil.colorName = "yellow";
            slaUtil.colorRgb = "rgba(255, 211, 56, 1)";
        }
        if (timeSpent >= timeStage) {
            daysSpent++;
            slaUtil.text = "Просрочен (" + daysSpent + "/" + daysStage + ")";
            slaUtil.colorName = "red";
            slaUtil.colorRgb = "rgba(252, 49, 30, 1)";
        }
        return slaUtil;
    }

}
