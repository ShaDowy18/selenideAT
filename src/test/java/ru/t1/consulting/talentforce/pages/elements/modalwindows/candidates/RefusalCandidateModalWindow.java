package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

/**
 * Класс для работы с модальным окном "Причина отказа кандидата"
 */
public class RefusalCandidateModalWindow extends ModalWindow {

    public RefusalCandidateModalWindow() {
        super("Перевод на этап отказ");
    }

    public RefusalCandidateModalWindow fillingFailureReason(String failureCategory, String failureReason) {
        new DropDownListField(getSelf(), "Категория отказа").select(failureCategory);
        new DropDownListField(getSelf(), "Причина отказа").select(failureReason);
        return this;
    }

}
