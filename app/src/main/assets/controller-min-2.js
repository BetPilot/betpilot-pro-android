window.BETPILOT_START_TIME = Date.now();

log('Bet Pilot Script Starts at ' + BETPILOT_START_TIME);

function log(m) {
    if (window.ENABLE_LOG) {
        console.log(m);
    }
};

function error(m) {
    if (window.ENABLE_LOG) {
        console.error(m);
    }
};

try {


    window.AUTO_BET_PLACE_MIN_GAP = 5000


    const OWN_ID = window.OWN_ID;

    const IS_PASSENGER = window.IS_PASSENGER;
    const OUR_PILOT = window.OUR_PILOT;
    const WS_URL = "wss://autobotx-dev-backend.onrender.com/"

    const COLOR_GREEN = '#3fb950' // green;
    const COLOR_ERROR = '#afa950';

    var ENABLE_BET_PILOT = window.ENABLE_BET_PILOT_INJECT;

    // const ENABLE_RECEIVE = window.ENABLE_RECEIVE;
    // const ENABLE_SEND = window.ENABLE_SEND;
    var bookmarkAmountStake = window.bookmarkStake;
    var fancyAmountStake = window.fancyStake;
    var betPilotWS;
    // var notificationDiv;

    // var betPilotActiveStatusDiv;

    function betPilotActiveStatusCheckboxDiv() {
        return Id("bet-pilot-active-status");
    }

    function setLastAutoBetTime(){
        window.lastAutoBetTime = Date.now()
    }

    function getLastAutoBetTime(){
        return window.lastAutoBetTime
    }


    function placeBet() {
        log('placeBet is called: Trying to auto fill and close the dialog')
        try {
            if (shouldTryPlaceBet()) {
                setLastAutoBetTime()
                betAmount(getAutoBetAmount());
                setTimeout(() => {
                    submitBet();
                    setTimeout(() => {
                        closePlaceBetDialogAfter(300);
                    }, 300)
                }, 300)
            }
        } catch (e) {
            //ignore
            console.error(e)
        }
    }


    const handleMessage = (betPilotWS, message, isBinary) => {
        log('handleMessage is called');
        try {
            const payload = decrypt(message);

            log('payload neeche:')
            log(payload);

            log('action necehce: ');
            log(payload.action);

            switch (payload.action) {
                case 'wapis-bhej-diya':
                    log(`wapis aane mein laga: ${Date.now() - payload.data} ms`);
                    // setTimeout(function timeout() {
                    //     betPilotWS.send(Date.now());
                    // }, 500);
                    break;

                case 'ignore-kar':
                    log(`kr diya ignore`);
                    // setTimeout(function timeout() {
                    //     betPilotWS.send(Date.now());
                    // }, 500);
                    break;

                case 'bet-place-kr-de':
                    if (payload.creatorId == OUR_PILOT) {
                        log('boss ne bola bet place krne ka toh krne ka');

                        showNotif('Placing Bet', COLOR_GREEN);
                        meraPlaceBet(payload);
                    } else {
                        log('Nahi karunga kyunki mera boss toh ' + BOSS_ID + ' ye hai aur tu ye ' + payload.creatorId + ' ye hai')
                    }
                    break;

            };
        } catch (e) {
            log(e);
        }

    };
    const xhrInterceptor = (data) => {
        try {
            log('xhrInteceptorSend ko mila neeche:');
            log(getLastApiCalled());
            log(data);
            processInterceptedData(data);
        } catch (e) {
            log(e);
        }

    };

    const processInterceptedData = (data) => {
        if (isBetPilotActive()) {
            log('processInterceptedData is called');
            if (data != undefined) {
                if (ifKhatuExch()) {
                    processInterceptedDataForKhatuExch(data);
                } else if (isFairbet7()) {
                    //TODO
                } else {
                    log('ye site dushman hai, iska ni karunga');
                }
            } else {
                log('not processed, data is undefined');
            }
        } else {
            log('BetPilot is disabled.')
        }

    };

    const processInterceptedDataForKhatuExch = (data) => {
        log('processInterceptedDataForKhatuExch');
        if (isDataOfMarketBetKhatuExch(data)) {
            onMarketBetPlacedBySiteWithData(data);
        } else if (isDataOfFancyBetKhatuExch(data)) {
            onFancyBetPlacedBySiteWithData(data);
        } else {
            log('This data is useless for us')
        }
    };




    const onMarketBetPlacedBySiteWithData = (data) => {
        showNotif('Market Bet Take Off', COLOR_GREEN);
        bhej(sabKoBhejPayload(betPlaceKrDePayload(data, getLastApiCalled())));
    };

    const onFancyBetPlacedBySiteWithData = (data) => {
        showNotif('Fancy Bet Take Off', COLOR_GREEN);
        bhej(sabKoBhejPayload(betPlaceKrDePayload(data, getLastApiCalled())));
    };


    const isDataOfMarketBetKhatuExch = (data) => {
        // const hit = deserialize(data);
        // if (hit.stack > 0) return true;
        // return false;
        if (getLastApiCalled() == 'https://khatuexch.com/api/bet/placeMarketBet') {
            return true;
        }

        return false;

    };

    const isDataOfFancyBetKhatuExch = (data) => {
        // const hit = deserialize(data);
        // if (hit.stack > 0) return true;
        // return false;
        if (getLastApiCalled() == 'https://khatuexch.com/api/bet/placeFancyBet') {
            // return true;
        }

        return false;

    };

    const isDataOfUserId = (data) => {
        const hit = deserialize(data);
        if (determineUserId(data) != null) return true;
        return false;
    };

    const determineUserId = (data) => {
        const hit = deserialize(data);
        if (hit.userId != undefined)
            return hit.userId;
        if (hit.id != undefined) return hit.id;
        return null;
    };

    const saveUserId = (data) => {
        const userIdContainer = deserialize(data);
        if (window.autobotUserId == undefined) {
            window.autoUserId = userIdContainer.userId;
        } else {
            log('UserId pehle hi save kr rkhi hai: ' + window.autobotUserId);
            log('save krne ke liye jo mili firse: ' + userIdContainer.userId);
        }
    };



    const meraPlaceBet = (payload) => {
        log('meraPlaceBet');
        log('betPlaceData: ' + payload.betPlaceData);

        meraPlaceBetFinal(payload.betPlaceData, payload.url);
    };

    const meraPlaceBetFinal = (joApiPePostKarnaHai, url) => {
        log('meraPlaceBetFinal');
        log('betPlaceData: ' + joApiPePostKarnaHai);


        if (ifKhatuExch()) {
            meraPlaceBetFinalKhatuExch(joApiPePostKarnaHai, url);
        } else {
            log('nahi maalum kaise bet lagani hai bet');
        }


    };

    const getUserToken = () => {
        try {
            if (ifKhatuExch()) {
                if (localStorage.token != undefined) {
                    return localStorage.token;
                }

                if (localStorage.tokenUser != undefined) {
                    return localStorage.tokenUser;
                }
            }
        } catch (e) {
            log(e);
            return null;
        }
    };

    const userInfo = () => {
        if (ifKhatuExch()) {
            if (localStorage.userinfo != null) {
                return deserialize(localStorage.userinfo)
            }
            if (localStorage.userinfoUser != null) {
                return deserialize(localStorage.userinfoUser)
            }
        }

    };

    const changeUserIdKhatuExch = (postData) => {
        try {
            const parsed = JSON.parse(postData);
            parsed.user_id = userId();
            return JSON.stringify(parsed);
        } catch (e) {
            log(e);
            return postData
        }
    };

    const changeAmountKhatuExch = (postData, amount) => {
        try {
            const parsed = JSON.parse(postData);
            parsed.stack = amount;
            return JSON.stringify(parsed);
        } catch (e) {
            log(e);
            return postData
        }
    };

    const meraPlaceBetFinalKhatuExch = (joApiPePostKarnaHai, url) => {
        log('meraPlaceBetFinalKhatuExch');

        log(joApiPePostKarnaHai);

        const body1 = changeUserIdKhatuExch(joApiPePostKarnaHai);

        let amount = getMarketBetAmount();

        if (amount < 1) {
            showNotif('Amount too low', COLOR_ERROR);
            return;
        }

        const body = changeAmountKhatuExch(body1, amount);

        const authValue = getUserToken();
        const authHeaderValue = "Bearer " + authValue;

        fetch(url, {
            "headers": {
                "accept": "application/json, text/plain, */*",
                "accept-language": "en-GB,en;q=0.9",
                "authorization": authHeaderValue,
                "content-type": "application/json",
                "sec-ch-ua": "\"Brave\";v=\"107\", \"Chromium\";v=\"107\", \"Not=A?Brand\";v=\"24\"",
                "sec-ch-ua-mobile": "?0",
                "sec-ch-ua-platform": "\"Linux\"",
                "sec-fetch-dest": "empty",
                "sec-fetch-mode": "cors",
                "sec-fetch-site": "same-origin",
                "sec-gpc": "1"
            },
            "referrer": "https://khatuexch.com/main/matchdetails/32479629",
            "referrerPolicy": "strict-origin-when-cross-origin",
            "body": body,
            "method": "POST",
            "mode": "cors",
            "credentials": "include"
        }).then((res) => log(res));
    };

    function getMarketBetAmount() {
        return Number(Id('b-stake').value);
    };

    function getFancyBetAmount() {
        return Number(Id('f-stake').value);
    };

    function getAutoBetAmount() {
        log('getAutoBetAmount is called')
        if (getLastApiCalled().includes("fancy")) {
            log('returning fancy amount')
            return getFancyBetAmount()
        }
        else {
            return getMarketBetAmount()
        }

    };

    const toJson = (obj) => {
        return JSON.stringify(obj);
    };

    const deserialize = (obj) => {
        return JSON.parse(obj);
    };

    const encrypt = (obj) => {
        return toJson(obj);
    };

    const decrypt = (obj) => {
        return deserialize(obj);
    };

    const basePayload = (obj) => {
        obj.creationDate = Date.now();
        obj.creatorId = getCreatorId();
        return encrypt(obj);
    }



    const ifKhatuExch = () => { return window.location.host == 'khatuexch.com' }
    const isFairbet7 = () => { return window.location.host == 'fairbet7.com' }

    const getCreatorId = () => {
        return OWN_ID;
    };

    const wapisBhejPayload = (joBhejnaHai) => {
        log('wapis-bhej-ka-payload-bana-rha-hun with joBhejnaHai neeche:');
        log(joBhejnaHai);
        return basePayload({
            'action': 'wapis-bhej',
            'data': joBhejnaHai,
        });
    };

    const baakiKoBhejPayload = (joBhejnaHai) => {

        log('baaki-ko-bhej-ka-payload-bana-rha-hun');
        return basePayload({
            'action': 'baaki-ko-bhej',
            'data': joBhejnaHai,
        });
    };

    const sabKoBhejPayload = (joBhejnaHai) => {

        log('sab-ko-bhej-ka-payload-bana-rha-hun');
        return basePayload({
            'action': 'sab-ko-bhej',
            'data': joBhejnaHai,
        });
    };

    const betPlaceKrDePayload = (joApiPePostKarnaHai, endpoint) => {

        log('bet-place-kr-de-ka-payload-bana-rha-hun');
        return basePayload({
            'action': 'bet-place-kr-de',
            'url': endpoint,
            'betPlaceData': joApiPePostKarnaHai,
        });
    };

    const ignoreKarPayload = () => {
        return basePayload({
            'action': 'ignore-kar',
        });
    };

    const roomId = () => {
        if (IS_PASSENGER) {
            return OUR_PILOT;
        } else {
            return getCreatorId();
        }
    }

    const userId = () => {
        if (ifKhatuExch()) {
            return userInfo().user_id;
        }
    }



    function bhej(obj) {
        log('bhej');
        try {
            if (isBetPilotActive()) {
                log('neeche wala message bhej rha hun :');
                log(obj);
                betPilotWS.send(obj);
            } else {
                log('bhej is blocked')
            }
        } catch (e) { log(e); }

    };

    const setupWS = () => {

        betPilotWS = new WebSocket(WS_URL + roomId());

        betPilotWS.onerror = console.error;

        betPilotWS.onopen = function open() {
            log('Connected to ' + WS_URL);
            bhej(wapisBhejPayload(Date.now()));
            bhej(sabKoBhejPayload(ignoreKarPayload()));
            // bhej(sabKoBhejPayload(betPlaceKrDePayload({})));
        };

        betPilotWS.onclose = function close() {
            log('Jana Padega');
        };

        betPilotWS.onmessage = function message(message, isBinary) {
            log('Message aaya neeche: ');
            log(message);

            handleMessage(betPilotWS, message.data, isBinary);
        };


    }

    function xhrInterceptorOpen(url) {
        try {
            // log('xhrInterceptorOpen ne intercept kiya url neeche: ');
            // log(url);

            setLastApiCalled(url);
        } catch (e) {
            log(e);
        }
    };

    function setLastApiCalled(url) {
        window.lastApiCalled = url;
    }

    function getLastApiCalled(url) {
        return window.lastApiCalled;
    }

    function onScriptFinished() {
        // if (ENABLE_BET_PILOT) {
        // showNotif('BetPilot Installed', COLOR_GREEN);
        // } else {
        // showNotif('BetPilot Disabled', COLOR_ERROR);
        // }
    }

    function showNotif(message, color) {
        try {
            const span = document.createElement('span');
            span.id = `noti-${Math.floor(Math.random() * 10000)}`;
            span.style.background = color;
            span.innerHTML = message;
            span.style.marginTop = '10px';
            span.style.padding = '0.7rem 0.8rem';
            span.style.color = 'white';
            notificationContainerDiv().appendChild(span);
            setTimeout((ele) => {
                ele.remove();
            }, 1500, span);
        } catch (e) { log(e); }

    }

    function notificationContainerDiv() {
        return Id('custom-notification');
    }

    function Id(id) {
        return document.getElementById(id)
    };



    const setupNotifContainer = () => {
        try {
            const div = document.createElement('div');
            div.style.position = 'fixed';
            div.style.zIndex = '100000000000';
            div.style.left = '48%';
            div.style.display = 'flex';
            div.style.flexDirection = 'column';
            div.style.top = '0';
            div.id = 'custom-notification';
            div.style.transform = 'translateX(-50%)';
            document.body.appendChild(div);
            // notificationDiv = Id('custom-notification');

        } catch (err) {
            error(err);
            setTimeout(setupNotifContainer, 100);
        }
    };

    function setupBetPilotUI() {
        try {
            let d = document.createElement('div');
            d.id = 'headerCustom';
            d.style = `
            width: 100%;
            top:0;
            display: flex;
            transition:background 0.2s;
            position:sticky;
            align-items:center;
            justify-content: space-between;
            z-index:10000000;
            padding: 5px 3px;
            color: white;
            `;
            d.className = 'headerActive';
            d.style.background = 'green';

            let style = `

@supports ((-webkit-backdrop-filter: blur(3px)) or (backdrop-filter: blur(3px))) {
  #header {
    -webkit-backdrop-filter: blur(3px);
    backdrop-filter: blur(3px);
    }

}


.modal{
    margin-top:12%!important;
}
.toast-header{
    margin-top:12%!important;
}
input[type="checkbox"].switch_1{
    margin-right:4px;
    -webkit-appearance: none;
	   -moz-appearance: none;
	        appearance: none;
	width: 2.8em;
	height: 1.4em;
	background: #ddd;

	position: relative;

	cursor: pointer;
	outline: none;
	-webkit-transition: all .2s ease-in-out;
	transition: all .2s ease-in-out;
  }

  input[type="checkbox"].switch_1:checked{
	background: #cddc39;

  }

  input[type="checkbox"].switch_1:after{
	position: absolute;
	content: "";
	width: 1.4em;
	height: 1.4em;
	background: #fff;
	-webkit-box-shadow: 0 0 .25em rgba(0,0,0,.3);
	        box-shadow: 0 0 .25em rgba(0,0,0,.3);
	-webkit-transform: scale(.7);
	        transform: scale(.7);
	left: 0;
	-webkit-transition: all .2s ease-in-out;
	transition: all .2s ease-in-out;
  }

  input[type="checkbox"].switch_1:checked:after{
	left: calc(100% - 1.4em);
  }



body{
    background:#00000030;
}

.customInp{
    margin-left: 10px;
    border: none;
    width:50%;
    padding:0 10px;
    color:black;

}
.maxBtn{
    display: none;
    padding:2px 4px;
    margin-left:4px;
    background:#00000040;

}

#ping{
    display: none;

}
`
            let s = document.createElement('style');
            s.innerHTML = style;
            document.head.append(s);
            d.innerHTML = `
            <div style="display:flex;align-items:center; justify-content: start;">

            <input id="bet-pilot-active-status" type="checkbox" checked onchange="connectedChange(this)" style="margin-left:6px;margin-right:4px">

            <div style="margin-left:6px">
            <div>
                <span>odds</span>
                <input id="b-stake" type="text" class="customInp"  onchange="inpChange(this,2)" value="${bookmarkAmountStake}" placeholder="B-Stake"/>
                <a onclick="max(2)" class="maxBtn">max</a>
            </div>
            <div style="margin-top: 8px;">
                <span>fancy</span>
                <input type="text" id="f-stake" class="customInp" onchange="inpChange(this,1)" value="${fancyAmountStake}" placeholder="F-stake"/>
                <a onclick="max(1)" class="maxBtn">max</a>
            </div>
            </div>
            <span id="ping" style="margin-left: 10px;margin-right:10px">0ms</span>
            </div>
            <div style="display:flex;align-items:center">
                <div id='adminD' style="display:flex;flex-direction:column;align-items:center;justify-content: center;margin-right:10px">

                <span id="count" style="margin-top:-2px;">-</span>
            </div>
            <img src="https://clicker-skpts-001.web.app/refresh.svg" onclick="window.location.reload()" style="width:2.5rem;padding:4px"/>

             </div>
        `;


            window.connectedChange = (ele) => {

                if (ele.checked) {
                    Id('headerCustom').style.background = 'green';
                    // Id('header').classList.remove('headerNotActive');
                    // Id('header').classList.add('headerActive');
                } else {
                    Id('headerCustom').style.background = 'black';
                    // Id('header').classList.add('headerNotActive');
                    // Id('header').classList.remove('headerActive');
                }
                // Android.fun1("change:connected:" + ele.checked);
                // isActive = ele.checked;
                setupBetPilotActivated(ele.checked);
                return;
                if (!isAdmin)
                    ownSocket.send(JSON.stringify({ type: 'iConnected', data: ele.checked && isLogin }));
            }

            window.inpChange = (ele, type) => {
                if (type == 1) {
                    // Android.fun1("change:f:" + ele.value);
                } else if (type == 2) {
                    // Android.fun1("change:b:" + ele.value);
                }

            }


            document.body.style.transform = '';
            document.body.prepend(d);

            // betPilotActiveStatusDiv = Id("bet-pilot-active-status")
        } catch (e) { log(e); }

    }

    function setupBetPilotActivated(status) {
        log('setupBetPilotActivated is called with ' + status);
        ENABLE_BET_PILOT = status;
    }

    function isBetPilotActive() {
        log('isBetPilotActive is called')
        return betPilotActiveStatusCheckboxDiv() && betPilotActiveStatusCheckboxDiv().checked;
    }

    function setupAutoBetPlace() {
        // window.autoBetPlaceInterval = setInterval(placeBet, 5000);

        window.addEventListener('click', ()=>{
            console.log('window is clicked');
            setTimeout(placeBet, 200)
        });
    }


    function shouldTryPlaceBet() {
        log('shouldTryPlaceBet is called')

        try {


            if ((Date.now() - getLastAutoBetTime()) < 5000) {
                log(`Returning false. Last Auto Bet made within ${window.AUTO_BET_PLACE_MIN_GAP}`)
                return false;
            }else {
                log(`last auto bet was more than ${window.AUTO_BET_PLACE_MIN_GAP}ms `)
            }
            if (xp("/html/body/app-root/app-dashboard/app-match-detail/div[3]").style.display == 'block') {
                log('Returning true. because style is block')
                return true;
            }
            log('Returning false. Because no scenario matched')
            return false;
        } catch (e) {
            console.error(e);
            log('Returning false')
            return false;
        }

    }


    window.xp = (path) => {
        return document.evaluate(path, document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;
    }

    function closePlaceBetDialogAfter(delay) {
        setTimeout(() => { closePlaceBetDialog() }, delay);
    }

    function closePlaceBetDialog() {
        xp("/html/body/app-root/app-dashboard/app-match-detail/div[3]/div/div/div/header/button").click();
    }

    const submitBet = () => {
        xp("/html/body/app-root/app-dashboard/app-match-detail/div[3]/div/div/div/div/div/div/div/div[2]/div[2]/div/button").click();
    }

    const betAmount = (bet) => {
        const betInput = xp("/html/body/app-root/app-dashboard/app-match-detail/div[3]/div/div/div/div/div/div/div/div[2]/div[1]/input");

        betInput.value = bet;
        betInput.dispatchEvent(new Event('input'));
    }

    function main() {
        try {

            setupBetPilotUI();

            setupNotifContainer();


            //setup the WebSocket
            setupWS();


            setupAutoBetPlace();

            onScriptFinished();
        } catch (e) { log(e); }

    }





    //Logic Starts

    //Intercept XHR send function
    (function (send) {

        XMLHttpRequest.prototype.send = function (data) {
            xhrInterceptor(data);

            if (data != null) {
                const changeData = changeAmountKhatuExch(data, getAutoBetAmount());
                send.call(this, changeData);
            } else {
                send.call(this, data)
            }

        };

    })(XMLHttpRequest.prototype.send);



    //Intercept XHR open function
    (function (open) {
        XMLHttpRequest.prototype.open = function (method, url, ...rest) {

            xhrInterceptorOpen(url);
            return open.call(this, method, url, ...rest);
        };
    })(XMLHttpRequest.prototype.open);


    window.addEventListener("load", (event) => {
        console.log("page is fully loaded");

        main();
    });



} catch (e) {
    log(e);
}



window.BETPILOT_END_TIME = Date.now();

log('Bet Pilot Script Completed at ' + BETPILOT_END_TIME);
log('Total Time taken by Bet Pilot ' + (BETPILOT_END_TIME - BETPILOT_START_TIME) + 'ms');



