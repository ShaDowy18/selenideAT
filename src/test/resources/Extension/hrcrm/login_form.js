/**
 * Created by alex on 08.12.20.
 */
// адрес для отправки на сервер
var server = window.opener.bg.server + 'index.php?module=Users&action=Login&to_pdf=true';

window.onload = init;

function init(){
    $('#bigbutton').click(function(e){

        $.ajax({
            type:'post',
            url: server,
            dataType: 'text',
            data: $('#login_form').serialize(),
            async:false,
            success: function(rec){
                alert('Форма отправлена');
                if(rec=='true'){
                    alert('Вы успешно авторизовались!');
                    $("#check_json_token").val(true) ;
                }else{
                    alert('Введите верные данные для входа!');
                }
            },
            error: function(e){
                alert('Возникла какая-то ошибка!');
            },
            complete: function(e){

            }
        });
    });
}
