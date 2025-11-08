
chrome.runtime.onMessage.addListener(function(message, sender, sendResponse) {
    let scriptOptions = message.scriptOptions;
    if(scriptOptions.getProfileSelection){
        /**
         * sendResponse выступает в роли return.
         * отправляет в код, вызывающий его файл
         *
         * в данном случае, возвращает массив из
         * ссылок на разделы профиля
         */
        sendResponse(getRedirectUrls(scriptOptions.getProfileSelection));
    } else if (scriptOptions.profileInfo){
        /** в данном случае, возращается блок элементов
         * в виде строки
        */
        sendResponse(getProfile(scriptOptions.profileInfo));
    }else if (scriptOptions.profileSelector){
        /**
         * метод добавляет элементы на страницу
         */
        executeData(scriptOptions.profileSelector)
    }
});

/**
 * метод возвращает редирект url(ссылки на разделы)
 * взяттые на странице в разделе информация
 * @param getProfileSelection string
 * @returns {*[]} массив ссылок на разделы
 */
function getRedirectUrls(getProfileSelection){
    let razdel = document.getElementsByClassName(getProfileSelection);
    let hrefsArray = [];
    chetch = 0
    razdel = razdel[0].children;
    Object.keys(razdel).forEach(function (key) {
        if(razdel[key].children[0].href === undefined) {
            return;
        }
        hrefsArray[chetch] = razdel[key].children[0].href;
        chetch++
    });
    delete chetch;
    return hrefsArray;
}

/**
 * возвращает содержимое раздела
 * @param profileInfo селектор раздела
 * @returns {string} блок элементов
 */
function getProfile(profileInfo){
    // найти элемент в котором перечислена информация
    let content = document.getElementsByClassName(profileInfo)[0]
    // сохранить в локалсторидж
    return content.innerHTML;
}

/**
 * Метод вставляет информацию из разделов  и аватарку
 * профиля
 * @param profileSelector массив
 * первый элемент это селектор, куда будет вставляться информация
 * второй элемент это массив элементов из дрругих разделов
 */

function executeData(profileSelector){
    let cont = document.getElementsByClassName(profileSelector[0])[0]

    // берем аватарку
    // забираем ссылку
    let avaUrl = document.querySelectorAll(profileSelector[2]);
    if(typeof avaUrl[0] !== 'undefined'){
        avaUrl = avaUrl[0].href.baseVal;

        // добавляем ее в тот же селектор, куда остальную информацию профиля
        let ava = document.createElement('img');
        // меняя класс здесь, не забудь его поменять в конфиге
        ava.className = "avatarka";
        ava.src = avaUrl;
        cont.append(ava);
    }

    // добавляем ее в тот же селектор, куда остальную информацию профиля
    profileSelector[1].forEach((element) => {
        cont.insertAdjacentHTML('beforeend', element);
    })
}