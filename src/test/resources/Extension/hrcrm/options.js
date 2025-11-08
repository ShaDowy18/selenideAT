//  ##############################################################################################
//  ФУНКЦИОНАЛ НАСТРОЕК                                                                         ##
//  2021.01.18.00075                                                                            ##
//  ##############################################################################################

var Page = {

    //  элементы управления
    $button_save    :   null,               //  кнопка "СОХРАНИТЬ"
    $button_exit    :   null,               //  кнопка "ЗАКРЫТЬ"

    $list_view      :   null,               //  список контроллеров
    $edit_control   :   null,               //  редактор URL контроллера
    $button_insert  :   null,               //  кнопка добавления контроллера

    execButtonInsert: function(){           //  обработка нажатия кнопки "ДОБАВИТЬ" - добавление контроллера в список
        if (Page.$edit_control.length === 0){
            alert('Cannot insert controller');
            return false;
        }

        var v = Page.$edit_control.val(), found = false;
            if (v === ''){
                return;
            }

        Page.$list_view.find('div.item').each(function(index, item){
            var $item = $(item), t = $item.text();
            found = t === v;
            if (found){
                return;
            }
        });

        if (found){
            return;
        }

        Page.$list_view.itemInsert(v, true);
    },

    execButtonRemove:   function(){         //  обработка нажатия кнопки "УДАЛИТЬ" - удаление контроллера из списка
        var $item = $(this).parent();
            $item.remove();
        return false;
    },

    execItemSelect  :   function(){         //  выбор элемента из списка контроллеров
        Page.execItemUnselect();            //  сброс выбранного элемента
        var $sel = $(this), t = $sel.text();
            $sel.addClass('selected');
            Page.$edit_control.val(t);
    },

    execItemUnselect:   function(){         //  сброс выбранного элемента
        Page.$list_view.find('div.item.selected').removeClass('selected');
    },

    execSave        :   function(){         //  нажатие на кнопку "СОХРАНИТЬ"
        Page.settingsSave();
        chrome.runtime.sendMessage({'action': 'options_changed'});
        window.close();
    },

    execExit        :   function(){         //  нажатие на кнопку "ЗАКРЫТЬ"
        window.close();
    },


    settingsRead    :   function(){         //  чтение значений параметров настроек
        chrome.runtime.sendMessage({action: 'settings_read'}, function(data){
            var items = data.items;
            for(var i = 0; i < items.length; i++){
                var item = items[i];
                if (item === ''){
                    continue;
                }

                Page.$list_view.itemInsert(item, i === data.index);
            }

            $('input[name="show-user"]').prop('checked', data.show_user === 'true');
            $('input[name="show-host"]').prop('checked', data.show_host === 'true');
            $('input[name="show-jobs"]').prop('checked', data.show_jobs === 'true');
        });
    },

    settingsSave    :   function(){         //  сохранение значений параметров настроек
        //  to-do: перенести в background.js
        var list    = '', index = -1;
        Page.$list_view.find('div.item').each(function(i, item){
            var $item = $(item), t = $item.text();
            list += t + "\r\n";
            if ($item.hasClass('selected')){
                index = i;
            }
        });
        Page.valueSave('view_list',  list  );
        Page.valueSave('view_index', index );
        Page.valueSave('show_user',  $('input[name="show-user"]').prop('checked'));
        Page.valueSave('show_host',  $('input[name="show-host"]').prop('checked'));
        Page.valueSave('show_jobs',  $('input[name="show-jobs"]').prop('checked'));
    },

    valueRead       :   function(name, default_value){  //  чтение значения характеристики с заданным наименованием
        //  to-do: перенести в background.js
        return  ((localStorage !== null) && (localStorage[name] !== null) && (localStorage[name] !== undefined)) ? localStorage[name] : default_value;
    },

    valueSave       :   function(name, value){          //  сохранение значения характеристики с заданным наименованием
        //  to-do: перенести в background.js
        if (localStorage !== null){
            localStorage[name] = value;
        }
    },

    init            :   function(){         //  инициализация
        this.$button_save   = $('button#button_save');
        this.$button_exit   = $('button#button_exit');
        this.$list_view     = $('div.list');
        this.$edit_control  = $('input[name="edit_controller"]');
        this.$button_insert = $('button[name="button_insert"]');

        this.$list_view.itemInsert = function(text, selected = false){
            var $drop = $('<span class="drop"></span>').click(Page.execButtonRemove),
                $item = $('<div class="item"><span>' + text + '</span></div>').click(Page.execItemSelect);
                $item.append($drop);
                if (selected){
                    this.find('div.item.selected').removeClass('selected');
                    $item.click();
                }
            this.append($item);             //  this ==> div.list
        };

        this.$button_save.click(this.execSave);
        this.$button_exit.click(this.execExit);

        this.$list_view.find('div.item').click(this.execItemSelect);

        this.$button_insert.click(this.execButtonInsert);

        this.settingsRead();
    }

};


function init(){
    //  инициализация страницы настроек
    Page.init();
}




$(document).ready(init);

//                                                                                                                            --
