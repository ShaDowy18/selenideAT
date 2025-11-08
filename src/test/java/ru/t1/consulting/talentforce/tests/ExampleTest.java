package ru.t1.consulting.talentforce.tests;


import ru.t1.consulting.talentforce.db.model.UserModel;

public class ExampleTest extends BaseTest {

    public void test() {
        UserModel admin = userManager.createAdmin();
    }
}
