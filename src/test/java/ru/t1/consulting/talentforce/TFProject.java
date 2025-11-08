package ru.t1.consulting.talentforce;

import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.entitiesManager.*;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;

public interface TFProject {

    String autoRec = "?autoReconnect=true&useSSL=false&connectTimeout=6000";
    boolean isRemote = System.getenv().containsKey("JENKINS_HOME");

    SQL sql = new SQL();
    VacancyManager vacancyManager = new VacancyManager();
    CandidateManager candidateManager = new CandidateManager();
    UserManager userManager = new UserManager();
    CoordinationScenarioManager scenarioManager = CoordinationScenarioManager.getInstance();
    CoordinationRequestManager vacancyRequestManager = new CoordinationRequestManager();
    WorkflowManager workflowManager = new WorkflowManager();
    RuleManager ruleManager = new RuleManager();
    GeneratorTestData gtd = new GeneratorTestData();
    ResponseManager responseManager = new ResponseManager();
    QuestionnaireManager questionnaireManager = new QuestionnaireManager();
}
