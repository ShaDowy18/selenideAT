package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

@BackPage
@Title(name = "Каталоги")
@Page(url = "/index.php?module=Home&action=instruments&page=catalogs")
public class CatalogsPage extends PanelAdministrationPage {
}
