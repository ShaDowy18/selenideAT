package ru.t1.consulting.talentforce.api.endpoint;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public abstract class Path {
//    @Getter
//    protected String endpoint = this.getClass().getAnnotation(URI.class).value();
//
//    public Path(Modules module) {
//        this.endpoint = endpoint.replaceAll("\\{moduleName\\}", module.toString());
//    }

    protected String PATH;

    public Path(String PATH) {
        this.PATH = PATH;
    }

    public enum Modules {
        HRPAC_VACANCY,
        HRPAC_CANDIDATES,
        getCandidateDuplicates,
        HRPAC_COMMENTS,
        HRPAC_VACANCY_TEMPLATE,
        Users,
        HRPAC_Reason_for_Opening,
        HRPAC_REJECTION_CATEGORIES,
        HRPAC_REJECTION_REASONS,
        HRPAC_SELECTION_STAGE,
        HRPAC_SELECTION_STAGE_CANDIDATES_1,
        addCandidateToVacancy,
        detachCandidateFromVacancy,
        possibleSelectionStage,
        HRPAC_SOURCES,
        HRPAC_VACANCY_DIFFICULTY_LEVEL,
        HRPAC_CITIES,
        HRPAC_SKILLS,
        HRPAC_DEPARTMENTS,
        HRPAC_BUSINESS_UNITS,
        HRPAC_VACANCY_STATUSES,
        HRPAC_VACANCY_NAMES,
        LKK_ANSWER_OPTIONS,
        LKK_PAGE,
        LKK_QUESTION,
        LKK_MENU_ITEM,
        LKK_QUESTION_LKK_PAGE,
        HRPAC_REASONS_SELECTS,
        IR_QUESTIONS,
        HRPAC_NEW_EPLOYEE_EXIT,
        HRPAC_COORDINATION_REQUESTS,
        HRPAC_OFFERS,
        HRPAC_CANDIDATE_RESPONDS
    }
}
