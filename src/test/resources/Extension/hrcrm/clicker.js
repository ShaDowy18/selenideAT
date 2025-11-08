class Clicker {

    clickElem (clickable_items){
        Object.values(clickable_items).forEach(element =>{
            let selector  =   document.querySelectorAll(element.selector);
            let selector_condition = element['selector_condition'];
            let check_select = element['check_select'];
            if(check_select && document.querySelectorAll(selector_condition).length > 0){
                return;
            }
            for(var i = 0; i < selector.length; i++){
                selector[i].click();
            }
        })
    }
}

chrome.runtime.onMessage.addListener(function(message, sender, sendResponse) {
    let scriptOptions = message.scriptOptions;
    let clicker = new Clicker();
    clicker.clickElem(scriptOptions.param1);
    delete clicker;
});

