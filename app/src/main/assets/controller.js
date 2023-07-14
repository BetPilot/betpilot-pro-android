const ENABLE_SEND = window.ENABLE_SEND;
const BOSS_ID = window.BOSS_ID;
const CREATOR_ID = window.CREATOR_ID;

const xhrInterceptor = (data) => {
    try {
        if (ENABLE_SEND) {
            console.log(data);
        }
        if (data != undefined) {
            if (isDataOfPlaceBet(data))
                betPlacedBySiteWithData(data);
            // else if (isDataOfUserId(data)) {
            // saveUserId(data);
            // }
        }
    } catch (e) {
        console.log(e);
    }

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
        console.log('UserId pehle hi save kr rkhi hai: ' + window.autobotUserId);
        console.log('save krne ke liye jo mili firse: ' + userIdContainer.userId);
    }
};

const isDataOfPlaceBet = (data) => {
    const hit = deserialize(data);
    if (hit.stack > 0) return true;
    return false;
};

const betPlacedBySiteWithData = (data) => {
    bhej(sabKoBhejPayload(betPlaceKrDePayload(data)));
};


(function (send) {

    XMLHttpRequest.prototype.send = function (data) {
        xhrInterceptor(data);
        send.call(this, data);

    };

})(XMLHttpRequest.prototype.send);

const meraPlaceBet = (payload) => {
    console.log('meraPlaceBet');
    console.log('betPlaceData: ' + payload.betPlaceData);

    meraPlaceBetFinal(payload.betPlaceData);
};

const meraPlaceBetFinal = (joApiPePostKarnaHai) => {
    console.log('meraPlaceBetFinal');
    console.log('betPlaceData: ' + meraPlaceBetFinal);

    meraPlaceBetFinalKhatuExch(joApiPePostKarnaHai);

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
        console.log(e);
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

const changeUserId = (postData) => {
    try {
        const parsed = JSON.parse(postData);
        parsed.user_id = userId();
        return JSON.stringify(parsed);
    } catch (e) {
        console.log(e);
        return postData
    }
};

const meraPlaceBetFinalKhatuExch = (joApiPePostKarnaHai) => {
    console.log('meraPlaceBetFinalKhatuExch');

    console.log(joApiPePostKarnaHai);

    const body = changeUserId(joApiPePostKarnaHai);

    const authValue = getUserToken();
    const authHeaderValue = "Bearer " + authValue;

    fetch("https://khatuexch.com/api/bet/placeMarketBet", {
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
    });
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

const getCreatorId = () => {
    return CREATOR_ID;
};

const wapisBhejPayload = (joBhejnaHai) => {
    console.log('wapis-bhej-ka-payload-bana-rha-hun');
    return basePayload({
        'action': 'wapis-bhej',
        'data': joBhejnaHai,
    });
};

const baakiKoBhejPayload = (joBhejnaHai) => {

    console.log('baaki-ko-bhej-ka-payload-bana-rha-hun');
    return basePayload({
        'action': 'baaki-ko-bhej',
        'data': joBhejnaHai,
    });
};

const sabKoBhejPayload = (joBhejnaHai) => {

    console.log('sab-ko-bhej-ka-payload-bana-rha-hun');
    return basePayload({
        'action': 'sab-ko-bhej',
        'data': joBhejnaHai,
    });
};

const betPlaceKrDePayload = (joApiPePostKarnaHai) => {

    console.log('bet-place-kr-de-ka-payload-bana-rha-hun');
    return basePayload({
        'action': 'bet-place-kr-de',
        'betPlaceData': joApiPePostKarnaHai,
    });
};

const ignoreKarPayload = () => {
    return basePayload({
        'action': 'ignore-kar',
    });
};

const roomId = () => {
    if (ENABLE_SEND) return getCreatorId();
    else return BOSS_ID;
}

const userId = () => {
    if (ifKhatuExch()) {
        return userInfo().user_id;
    }
}

const WS_URL = "wss://autobotx-dev-backend.onrender.com/"

const ws = new WebSocket(WS_URL + roomId());

const bhej = (obj) => {
    if (ENABLE_SEND) {
        console.log('message bhej rha hun :' + obj);
        ws.send(obj);
    }
};

ws.onerror = console.error;

ws.onopen = function open() {
    console.log('Connected to ' + WS_URL);
    bhej(wapisBhejPayload(Date.now()));
    bhej(sabKoBhejPayload(ignoreKarPayload()));
    // bhej(sabKoBhejPayload(betPlaceKrDePayload({})));
};

ws.onclose = function close() {
    console.log('Jana Padega');
};

ws.onmessage = function message(message, isBinary) {
    console.log('Message aaya: %s', message);

    handleMessage(ws, message.data, isBinary);
};

const handleMessage = (ws, message, isBinary) => {
    console.log('handleMessage: ');
    try {
        const payload = decrypt(message);

        console.log(payload);
        console.log('action: ' + payload.action);

        switch (payload.action) {
            case 'wapis-bhej-diya':
                console.log(`wapis aane mein laga: ${Date.now() - payload.data} ms`);
                // setTimeout(function timeout() {
                //     ws.send(Date.now());
                // }, 500);
                break;

            case 'ignore-kar':
                console.log(`kr diya ignore`);
                // setTimeout(function timeout() {
                //     ws.send(Date.now());
                // }, 500);
                break;

            case 'bet-place-kr-de':
                if (payload.creatorId == BOSS_ID) {
                    console.log('boss ne bola bet place krne ka toh krne ka');
                    meraPlaceBet(payload);
                } else {
                    console.log('Nahi karunga kyunki mera boss toh ' + BOSS_ID + ' ye hai aur tu ye ' + payload.creatorId + ' ye hai')
                }
                break;

        };
    } catch (e) {
        console.log(e);
    }

};



