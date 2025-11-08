//
//  background.js
//  фоновый скрипт
//  2021.01.18.00075
//  2020.08.10.00065    --  start a 3 version
//  2020.07.15.00064    --  defect HRCRM-854 is solved

console.log('background.js');

chrome  = chrome || false;

var bg  = {

    menuItems:[
        {
            id: 'hrcrm.plugin.Send2Server',
//          title: chrome.i18n.getMessage('menuSend2CRM'),
            title: chrome.runtime.getManifest().browser_action.default_title + '. \nГорячие клавиши: ' + chrome.runtime.getManifest().commands._execute_browser_action.suggested_key.default,
            contexts: ['page', 'frame', 'selection', 'link', 'editable', 'image', 'video', 'audio' /*, "all", 'launcher', "browser_action", "page_action" */  ],
        }
    ]

//, production: 'https://hr.tsconsulting.com/'
  , server: ''
  , form: null
  , tab: null       //  вкладка в браузере
  , url: ''         //  URL вкладки


  , init: function(){
        //  инициализация
        if (!chrome)
            return;

        //  чтение настроек настройки
        bg.settings_read();

        //  создание элементов контекстного меню
        chrome.contextMenus.removeAll();
        chrome.contextMenus.create(bg.menuItems[0]);

        //  назначение обработчиков событий
        chrome.browserAction.onClicked.addListener(bg.onBrowserAction); //  обработка нажатия на кнопку в панели инструментов
        chrome.contextMenus.onClicked.addListener(bg.onContextMenus);   //  обработка нажатия на кнопку в контекстном меню
        chrome.runtime.onMessage.addListener(bg.onMessage);             //  обработка событий, полученных фоновым скриптом

        // метод ниже обновляет горячую клавишу
        bg.getChrotcut();


        window.addEventListener('load', bg.onWindowLoad);
    }

  , onBrowserAction: function(tab){
        //  обработчик нажатия на кнопку в панели инструментов
        bg.execDataInit(tab);
    }

  , onContextMenus: function(info, tab){
        //  обработчик событий от элементов контекстного меню
        switch(info.menuItemId){
            case bg.menuItems[0].id: bg.execDataInit(tab); break;
        }
    }

  , onMessage: function(message, sender, sendResponse){
        //  обработчик событий, полученных фоновым скриптом

        if (sender.id !== chrome.runtime.id){
            console.warn('This extension do not allow external connections yet.');
            return;
        }

        if (!message || !message.action){
            console.warn('Message received but no action specified.', message, sender);
            return;
        }

        if (!sender.tab || !sender.tab.id){
            console.warn('Request sent not from a tab but only tabs are supported.', sender.tab);
            return;
        }

        switch (message.action){
            case 'options_changed': bg.settings_read(); break;
            case 'settings_read': bg.settings_read(sendResponse); break;
        }

        return false;
    }

  , execDataInit: function(tab){
        //  выполнение действия "ОТПРАВИТЬ В HR CRM"
        //  01. ЗАПРОС КОНФИГА
        bg.tab      =   tab;
        bg.url      =   bg.tab.url;
        bg.url = bg.url.split('source')[0];

        var params  =   {
            entryPoint: 'plugin',
            action: 'ParsingTune',
            source: bg.url,
            ver: chrome.runtime.getManifest().version
        };
        $.get(bg.server, params, function(data, textStatus, jqXHR){
            if (data && data.error && data.error.code){
                if ('version_expired' === data.error.code){
                    var page    =   bg.server + '/plugin/work/outdate.php?data='+JSON.stringify(data)
                        , v       =
                        'left'      + '=' + '100,' +
                        'top'       + '=' + '100,' +
                        'width'     + '=' + '820,' +
                        'height'    + '=' + '600,' +
                        'location'  + '=' + 'no';
                    (bg.form !== null) ? bg.form.close() : null;
                    bg.form = window.open(page, 'HR_FORM', v);
                    bg.form.focus();
                }
                else if (data.error.code == 'need_authorization'){
                    cr = {wx: 500, wy: 500, ww: 600, wh: 300}; //  позиция и размеры popup-window авторизации
                    var window_param       =   'left'      + '=' + cr.wx + ',' +
                        'top'       + '=' + cr.wy + ',' +
                        'width'     + '=' + cr.ww + ',' +
                        'height'    + '=' + cr.wh + ',' +
                        'location'  + '=' + 'no';
                    var w = window.open('login_form.html', 'AUTH',window_param);
                    w.focus();
                    // с интевалом 0.1 секунды, проверяем, значение check_json_token
                    // если оно будет true, то окно авторизации пропадет и
                    // пользователь сможет дальше пользоваться программой
                    var setInt = setInterval(function(){
                        if(w.document.getElementById("check_json_token").value == 'true' ){
                            console.log(w.document.getElementById("check_json_token").value);
                            w.close();
                            bg.execDataInit(tab);
                            clearInterval(setInt);
                        }
                    },100);
                }
                else{
                    alert('Ошибка выполнения запроса:' + "\r\n" + data.error.code + "\r\n" + data.error.message);
                }
            } else {
                //  02. ВЫПОЛНЕНИЕ СКРИПТА
                var params  = data.schema[data.source];

                bg.performPageActions(bg.tab, data.source, params)
            }
        }, 'json');
    }


    /*, execFormDrop: function(tab){
            //  обработка закрытия окна
            bg.form = null;
        }   */

  , execFormShow: function(/*data*/){
        //  обработчик выполнения пользовательского скрипта
        var jscode     =
        'var result = {};' +
        'result.wx = window.screenLeft;' +
        'result.wy = window.screenTop;' +
        'result.ww = window.outerWidth;' +
        'result.wh = window.outerHeight;' +
//      'result.b = document.getElementById("HH-React-Root").outerHTML;' +
        'result.b = document.body.outerHTML;' +
        'result;' +
        '';

        chrome.tabs.executeScript(bg.tab.id, {code: jscode}, function(data){
            //   парсинг данных и вывод окна
            if (data.length === 0){
                alert('Ошибка background.js-181: Данные не найдены!');
                return false;
            }


            
            //  03. ВЫВОД ОКНА
            var r = data[0];
            bg.cr = {wx: 0, wy: 0, ww: 1216, wh: 759}; //  позиция и размеры popup-window
            bg.cr.wx = Math.floor(r.wx  + (r.ww - bg.cr.ww) / 2);
            bg.cr.wy = r.wy  +  130;

            var ver     =   chrome.runtime.getManifest().version,
                show    =   JSON.stringify({
                                user: bg.valueRead('show_user', 'false'),
                                host: bg.valueRead('show_host', 'false'),
                                jobs: bg.valueRead('show_jobs', 'false')
                            }),
                page    =   bg.server +
                            '/?entryPoint=plugin&action=work' +
                            '&ver='     + ver +
                            '&show='    + show +
                            '&source='  + bg.url +
                            '#content=' + encodeURI(r.b);
            var cr      =   bg.cr,
                v       =   'left'      + '=' + cr.wx + ',' +
                            'top'       + '=' + cr.wy + ',' +
                            'width'     + '=' + cr.ww + ',' +
                            'height'    + '=' + cr.wh + ',' +
                            'location'  + '=' + 'no';

           (bg.form !== null) ? bg.form.close() : null;
            bg.form = window.open(page, 'HR_FORM', v);
            bg.form.focus();
        });
    }

  , processUserScript: function(data){
        //  обработчик выполнения пользовательского скрипта
        setTimeout(bg.execFormShow, 1000);
    }

  , settings_read: function(sendResponse = null){
        //  чтение настроек
        var data        = {};
            data.index  = this.valueRead('view_index', -1);
        var list        = this.valueRead('view_list',  '');

            data.index  = parseInt(data.index);

//      if (list.indexOf(bg.production) < 0){
//          list        = bg.production + "\r\n" + list;
//          data.index += 1;
//      }

        data.items = (list !== '') ? list.split("\r\n") : [''];

        if ((data.index >= 0) && (data.items[data.index] !== undefined)){
            bg.server = data.items[data.index];
        }

        data.show_host  = this.valueRead('show_host', 'false');
        data.show_user  = this.valueRead('show_user', 'false');
        data.show_jobs  = this.valueRead('show_jobs', 'false');

        console.log('Settings has been loaded');
        console.log('Working server: %s', bg.server);

        if (sendResponse){
            sendResponse(data);
        }
    }

  , valueRead: function(name, default_value){
        //  чтение значения характеристики с заданным наименованием
        return  ((localStorage !== undefined) && (localStorage[name] !== undefined)) ? localStorage[name] : default_value;
    }

  , valueSave: function(name, value){
        //  сохранение значения характеристики с заданным наименованием
        if (localStorage !== undefined){
            localStorage[name] = value;
        }
    },

    getChrotcut: function() {
      chrome.commands.getAll((commands) => {
          chrome.browserAction.setTitle({title: chrome.runtime.getManifest().browser_action.default_title + '. \nГорячие клавиши: ' + commands[0].shortcut});
          chrome.contextMenus.update('hrcrm.plugin.Send2Server',{
              'title': chrome.runtime.getManifest().browser_action.default_title + '. Горячие клавиши: ' + commands[0].shortcut,
          });
      })
    },

    performPageActions: function (tab, source, params){
        switch (source) {
            case 'facebook.com':
                bg.FacebookPageAction(tab,params)
                break;
            default:
                bg.defoultPageAction(tab, params)
                break;
        }
    },

    defoultPageAction: function (tab, params){

      if(params.need_refresh){
            setTimeout(function(){
                if (params.clickable_items_refresh){
                    chrome.tabs.executeScript(tab.id, {file: "clicker.js"}, function(){
                        setTimeout(function() {
                            chrome.tabs.sendMessage(tab.id, {scriptOptions: {param1: params.clickable_items_refresh}}, function(){});
                        }, 1);
                    });
                }
            },1500);
        }
        setTimeout(function(){
            if (params.clickable_items){
                chrome.tabs.executeScript(tab.id, {file: "clicker.js"}, function(){
                    setTimeout(function() {
                        chrome.tabs.sendMessage(tab.id, {scriptOptions: {param1: params.clickable_items}}, function(){});
                    }, 1);
                });
                setTimeout(bg.processUserScript(),1500);
            } else {
                bg.execFormShow();
            }
        },3000);
    },


    FacebookPageAction: function (tab, params){
        // данные из страницы
        let p1 = new Promise((resolve, reject)=>{
            chrome.tabs.executeScript(tab.id, {file: "facebook.js"}, function () {
                chrome.tabs.sendMessage(tab.id, {scriptOptions: {getProfileSelection: params.profileSection}}, function(resultsArray){
                    resolve(resultsArray)
                })
            });
        })
        p1.then((facebookProfileUrls)=>{
            let facebookProfile = new Array(0);
            return new Promise((resolve, reject)=>{
                facebookProfileUrls.forEach((element, i) => {
                    // меняем URL страницы
                    setTimeout(()=>{
                        chrome.tabs.update(tab.id,{"url":element});
                        console.log(element)
                        // достаем из страницы данные
                        chrome.tabs.executeScript(tab.id, {runAt:'document_end', file: "facebook.js"}, function () {
                            chrome.tabs.sendMessage(tab.id, {scriptOptions: {profileInfo: params.profileInfoUnit}}, function(resultsArray){
                                facebookProfile.push(resultsArray)
                            })
                        })
                    },3000 * i)
                })
                setTimeout(()=>{
                    resolve(facebookProfile)
                },3000 * facebookProfileUrls.length)
            })
        }).then((facebookProfile)=>{
            // подставляем в страницу данные
            return new Promise((resolve, reject)=>{
                chrome.tabs.executeScript(tab.id, {file: "facebook.js"}, function () {
                    chrome.tabs.sendMessage(tab.id,
                        {scriptOptions: {profileSelector:
                                    [params.profileInfoUnit,
                                    facebookProfile,
                                    params.profileAva]}},
                        function(){
                            resolve()
                    })
                })
            })
        }).then(()=>{
            setTimeout(bg.execFormShow,3000);
        })
    },

};

bg.init();

//                           ##