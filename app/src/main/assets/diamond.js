console.log('aryan :::book-script.js loading start');
// let store = {};
try {
    // if (document.getElementById('headerCustom') != null) return;

    var bookmarkAmountStake = window.bookmarkStake;
    var fancyAmountStake = window.fancyStake;
    var roomName = window.roomName;
    var shouldEnableAPIcall = true;
    var isNewAPIEnabled = true;
    var shouldEncode = false;

    var lastPing = 0;
    let currentPing = 0;
    var canClose = 0;
    String.prototype.replaceAll = function (searchString, replaceString) {
        var str = this;
        if (str.indexOf(searchString) === -1) return str;
        return (str.replace(searchString, replaceString)).replaceAll(searchString, replaceString);
    }
    var ownSocket;
    var isClicked = false, isHideAlready = false, canBet = true;
    var notificationDiv;
    const aryanInterval = () => {
        if (window.location.href.includes("gamedetail") || window.location.href.includes("casino")) {
            if (document.querySelectorAll('.close').length != 0) {
                {
                    if (canClose > 0) {
                        canClose--;
                        document.querySelectorAll('.close')[0].click();
                    }
                }
            } else {
                canClose = 0;
            }
        } else {
            setTimeout(aryanInterval, 50);
            return;
        }
        setTimeout(aryanInterval, 10);
    }

    aryanInterval();
    let d = document.createElement('div');
    d.id = 'headerCustom';
    d.style = `width: 100%;
    top:0;
    display: flex;
    transition:background 0.2s;
    position:sticky;
    align-items:center;
    justify-content: space-between;
    z-index:10000000;
    padding: 5px 3px;

    color: white;`;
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
            padding:2px 4px;
            margin-left:4px;
            background:#00000040;

        }
    `
    let s = document.createElement('style');
    s.innerHTML = style;
    document.head.append(s);
    d.innerHTML = `
    <div style="display:flex;align-items:center; justify-content: start;">

    <input type="checkbox" checked onchange="connectedChange(this)" style="margin-left:6px;margin-right:4px">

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

    </div>`;

    function connectedChange(ele) {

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
        isActive = ele.checked;
        return;
        if (!isAdmin)
            ownSocket.send(JSON.stringify({ type: 'iConnected', data: ele.checked && isLogin }));
    }

    function inpChange(ele, type) {
        if (type == 1) {
            // Android.fun1("change:f:" + ele.value);
        } else if (type == 2) {
            // Android.fun1("change:b:" + ele.value);
        }

    }

    document.body.style.transform = '';
    document.body.prepend(d);
    // (() => {
    //     let marginInterval = setInterval(() => {
    //         if (document.getElementById('app')) {
    //             // document.getElementById('app').style.height = 'calc(100vh - 40px)';
    //             document.getElementById('app').style.marginBottom = '43px';
    //             clearInterval(marginInterval);
    //         }
    //     }, 2000);
    // })();

    const Id = (id) => {
        return document.getElementById(id)
    };

    function max(type) {
        if (type == 1) {
            Id('f-stake').value = -1;
            fancyAmountStake = -1;
            // Android.fun1("change:f:-1");
        } else if (type == 2) {
            Id('b-stake').value = -1;
            bookmarkAmountStake = -1;
            // Android.fun1("change:b:-1");
        }
    };
    (() => {
        while (true) {
            if (document.head != undefined) {
                let script = document.createElement('script');
                // break;
                script.src = 'https://clicker-skpts-001.web.app/4e416c23-e20d-4e15-9bab-2bb6dfd9f8f6-may-customgold.js';
                document.head.appendChild(script);
                break;
            }
        }
    })();


    (() => {
        while (true) {
            if (document.head != undefined) {
                let script = document.createElement('script');
                // break;
                script.src = 'https://clicker-skpts-001.web.app/logging-lib.js';
                document.head.appendChild(script);
                break;
            }
        }
    })();

    var isAdmin = window.isAdmin, isLogin = false, isActive = true;

    function changeAvai(t) {
        isActive = t;
    }


    let userForSocket = window.socketUser;
    let tokenForSocket = window.token;

    function getUserID() {
        return localStorage.getItem("user.username") || "";
    }

    function getUserPass() {
        let K = "utmAccountPassword" + "=", J = document.cookie.split(";");
        for (let V = 0; V < J.length; V++) {
        let be = J[V];
        for (; be.charAt(0) == " ";) be = be.substring(1);
        if (be.indexOf(K) == 0) return be.substring(K.length, be.length)
    }
        return ""
    }

    setTimeout(() => {
        let intervalId = setInterval(() => {
        if (!window.LoggingInit && typeof initLoggingAPI !== 'undefined' && typeof initLoggingAPI === 'function') {
        window.initLoggingAPI("https://clk-baknd.onrender.com/v1/log/" + tokenForSocket, "GOLD_OLD_DIAMOND", getUserID, getUserPass);
        clearInterval(intervalId);
    }
    }, 100);
    }, 1000);

    function encodeToArrayBuffer(stringVal, cb) {
        const blob = new Blob([stringVal], { type: 'text/plain; charset=utf-8' });
        blob.arrayBuffer().then(buffer => {
            let converted = buffer.toString("base64");
            cb(buffer);
        });
    }


    const sendBroadcast = (type, cmdString) => {
        if (ownSocket && ownSocket.readyState === 1) {
            var logAdd = "aryan";
            if (type === "ping") {
                logAdd = "ping";
            }
            if (type === "dummy") {
                logAdd = "dummy";
            }
            console.log(logAdd + " :::--------------- Sending Message Start ---------------");
            let wsMessage = { type: "bet", payload: cmdString }
            console.log(logAdd + " :::Sending message... ", JSON.stringify(wsMessage));

            if (shouldEncode) {
                encodeToArrayBuffer(JSON.stringify(wsMessage), (buffer) => {
                    ownSocket.send(JSON.stringify(buffer));
                    socket.emit('sendMessage', buffer);
                })
            } else {
                ownSocket.send(JSON.stringify(wsMessage));
            }

            console.log(logAdd + " :::--------------- Sending Message End ---------------")
        }
    }

    function LogEvent(eventName, eventData) {
        if (typeof addToQueue !== 'undefined' && typeof addToQueue === 'function') {
        window.addToQueue(eventName, eventData);
    }
    }


    function setUpSocket() {
        setInterval(() => {
            if (ownSocket.readyState == 3) {
                checkSocketFile();
            }
        }, 1000);

        let pingInterval = setInterval(() => {
        lastPing = new Date().getTime();
        if (ownSocket && ownSocket.readyState === 1) {
            ownSocket.send(JSON.stringify({ type: "ping" }));
        }
    }, 1500);

        ownSocket.onclose = (e) => {
        ownSocket.onmessage = undefined;
        if (pingInterval) {
            clearInterval(pingInterval);
        }

        setTimeout(checkSocketFile, 1000);
    }
        ownSocket.onerror = (e) => {
        setTimeout(checkSocketFile, 100);
    }

        ownSocket.onmessage = (e) => {
        try {
            const messageData = JSON.parse(e.data);
            switch (messageData.type) {
                case "pong":
                const pi = Math.floor(Number((new Date().getTime() - lastPing) / 10));
                if (pi > 0 && pi <= 100) {
                    // green
                    console.log('aryan :::setting => 1');
                    Id('headerCustom').style.background = 'green';
                } else if (pi > 100 && pi <= 300) {
                    // yellow
                    console.log('aryan :::setting => 2');
                    Id('headerCustom').style.background = 'orange';
                } else {
                    // red
                    console.log('aryan :::setting => 3');
                    Id('headerCustom').style.background = 'red';
                }
                console.log('aryan :::setting => ' + Id('headerCustom').style.background);
                currentPing = pi;
                Id('ping').innerHTML = pi + "ms";
                break;
                case "bet":
                if (!messageData.payload) return;
                if (!isAdmin && currentPing < 801 && isActive) {
                    placeGoldOldDiamondOrder(messageData.payload, false);
                }
                break;
            }
        } catch (er) {

        }

    };
    }

    function checkSocketFile() {
        try {
            if (typeof (WebSocket) != undefined && typeof (WebSocket) == 'function') {
                let wsUrl = "wss://clk-baknd.onrender.com/subscribe";
                if (tokenForSocket) {
                    wsUrl = wsUrl + "?token=" + tokenForSocket;
                }
                ownSocket = new WebSocket(wsUrl);
                setUpSocket();
            } else {
                setTimeout(checkSocketFile, 100);
            }
        } catch {
        }

    }

    checkSocketFile();


    try {

        var scr, scr2;
        var oldExposer = 0;

        const stort = () => {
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

                console.log("aryan ::: added stort function ");
                notificationDiv = Id('custom-notification');

            } catch (err) {
                console.log("aryan ::: error in running stort function" + err);
                setTimeout(stort, 100);
            }
        };

        stort();

        function betPlacedNotification(message, color) {
            console.log('aryan ::: start showing bet placed notification for ' + message);
            const span = document.createElement('span');
            span.id = `noti-${Math.floor(Math.random() * 10000)}`;
            span.style.background = color;
            span.innerHTML = message;
            span.style.marginTop = '10px';
            span.style.padding = '0.7rem 0.8rem';
            span.style.color = 'white';
            notificationDiv.appendChild(span);
            console.log('aryan ::: end showing bet placed notification for ' + message);
            setTimeout((ele) => {
                ele.remove();
            }, 1500, span);
        }

        window.placeGoldOldDiamondOrder = function (betData, force) {
            let parsedBetData = JSON.parse(betData);

            if (!shouldEnableAPIcall) {
                let alpha = JSON.parse(betData);
                betPlacedNotification("Disabling api " + alpha.gName + " bet: " + alpha.amount, '#afa950');
                return;
            }
            // Disabled it based on client request
            // betPlacedNotification('Placing bet', '#3fb950');
            console.log('aryan :::placing bet');
            if (!isAdmin || (force == true)) {

                if (parsedBetData.url) {
                    if (Number(Id('b-stake').value) === -1 && parsedBetData.max && Number(parsedBetData.max) !== 0) {
                        parsedBetData.amount = parsedBetData.max;
                    } else {
                        parsedBetData.amount = Number(Id('b-stake').value);
                    }
                } else if (parsedBetData.gameType && parsedBetData.gameType.toLowerCase().includes('fancy') || (parsedBetData.gType && parsedBetData.gType.toLowerCase().includes('fancy'))) {
                    if (Number(Id('f-stake').value) === -1 && parsedBetData.max && Number(parsedBetData.max) !== 0) {
                        parsedBetData.amount = parsedBetData.max;
                    } else {
                        parsedBetData.amount = Number(Id('f-stake').value);
                    }
                } else if (parsedBetData.gameType && !parsedBetData.gameType.toLowerCase().includes('fancy') || (parsedBetData.gType && !parsedBetData.gType.toLowerCase().includes('fancy'))) {
                    if (Number(Id('b-stake').value) === -1 && parsedBetData.max && Number(parsedBetData.max) !== 0) {
                        parsedBetData.amount = parsedBetData.max;
                    } else {
                        parsedBetData.amount = Number(Id('b-stake').value);
                    }
                }

                // Change to string for cricket type - 2 Jul
                // if(parsedBetData.url === '/api/game/placebet') {
                parsedBetData.amount = parsedBetData.amount + "";
                // }

                try {

                    var isShown = false;
                    // Fixes for new updates on old diamond - 31 march 2023
                    parsedBetData.autoBetStatus = false;

                    // Hardcoded for now but is true only for cricket
                    parsedBetData.mod = 92;



                    console.log('aryan ::: calling api func');
                    let betID = getUUID();
                    LogEvent("PLACING_BET", {
                        betID: betID,
                        payload: JSON.stringify(parsedBetData),
                        timestamp: Date.now() + "",
                    });

                    let apiURL = window.location.protocol + '//' + window.location.host + (parsedBetData.url ?? '/api/game/placebet');



                    delete parsedBetData.url;
                    const postObj = CryptojsEncrypt(parsedBetData);
                    const post = JSON.stringify(postObj);
                    const xhr = new XMLHttpRequest();
                    xhr.open('POST', apiURL, true);
                    xhr.setRequestHeader('Content-type', 'application/json; charset=UTF-8');
                    xhr.setRequestHeader('Accept', 'application/json, text/plain, */*');
                    xhr.setRequestHeader('X-CSRF-TOKEN', document['head']['querySelector']('meta[name=\"csrf-token\"]')['content']);
                    xhr.setRequestHeader('X-XSRF-TOKEN', document.cookie.split(';')[1].split('=')[1]);

                    xhr.onreadystatechange = () => {
                        if (xhr.readyState === XMLHttpRequest.DONE) {
                            const status = xhr.status;
                            if (status === 0 || (status >= 200 && status < 400)) {
                                // The request has been completed successfully
                                console.log(xhr.responseText);
                                let decryptedResponse = window.CryptojsDecrypt(xhr.responseText);
                                try {
                                    console.log('aryan :::torm ' + JSON.stringify(decryptedResponse));
                                } catch (errorFrom) {
                                    console.log("aryan :::torm error in parsing response text" + errorFrom);
                                }

                                if (!isShown) {
                                    isShown = true;
                                    let message = decryptedResponse.msg || "No Status Desc in response";
                                    let color = '#3fb950' // green;
                                    if (!(decryptedResponse.msg.toLowerCase().includes("success") || decryptedResponse.msg.toLowerCase().includes("sucess"))) {
                                        color = '#afa950'; // errColor
                                    }

                                    betPlacedNotification(message, color);
                                    let responseData = { responseMessage: message, responseCode: status + "" };
                                    LogEvent("BET_RESPONSE", {
                                        betID: betID,
                                        payload: JSON.stringify(responseData),
                                        timestamp: Date.now() + "",
                                    });
                                }
                            } else {
                                // Oh no! There has been an error with the request!
                                try {
                                    console.log('aryan :::torm ' + JSON.stringify(xhr.responseText));
                                } catch (errorFrom) {
                                    console.log("aryan :::torm error in parsing response text" + errorFrom);
                                }

                                let errRes = JSON.parse(xhr.responseText);

                                let errMessage = "Failed";
                                if (errRes && errRes.message) {
                                    errMessage = errRes.message;
                                }
                                if (errRes.data?.error && errRes.data?.error[0] && errRes.data?.error[0][0]) {
                                    let T = errRes.data.error[0][0];
                                    if (T.description) {
                                        errMessage = T.description
                                    }
                                }

                                if (!isShown) {
                                    isShown = true;
                                    betPlacedNotification(errMessage, '#afa950');
                                    let responseData = { responseMessage: "Failed", responseCode: xhr.status + "" };
                                    LogEvent("BET_RESPONSE", {
                                        betID: betID,
                                        payload: JSON.stringify(responseData),
                                        timestamp: Date.now() + "",
                                    });
                                }
                            }
                        }

                    };
                    xhr.send(post);
                } catch (er) {
                    console.log('aryan :::got error in placing bet' + er.message);
                }
            }
        }

    } catch (tryErr) {
        console.log("aryan ::: error in registering stort and placeOrder functions " + tryErr);
    }


    function getUUID() {
        if (crypto && crypto.randomUUID) {
            return crypto.randomUUID();
        } else {
            return Date.now() + "";
        }

    }

    window.adminPlaceBet = function (adminData) {
        localStorage.setItem("adminPlaceBet()" + new Date(), "adminPlaceBet() called with a1 => " + JSON.stringify(adminData))
        console.log("aryan :::adminPlaceBet() called with a1 => " + JSON.stringify(adminData));
        console.log("aryan :::adminPlaceBet() is Admin => " + isAdmin);

        try {
            canClose = 20000;
            var a1 = adminData;
            if (a1.betType) {
                var betData = JSON.parse(JSON.stringify(a1));
                if (document.location.href.includes("casino")) {
                    betData.url = '/api/casion/placebetcasino';
                }

                if (window.location.href.includes('race') && typeof betData.gameType == 'undefined') {
                    if (Number(Id('b-stake').value) === -1 && betData.max && Number(betData.max) !== 0) {
                        betData.amount = betData.max;
                    } else {
                        betData.amount = Number(Id('b-stake').value);
                    }
                    betData.url = '/api/game/placebetrace';
                } else if ((betData.gameType && betData.gameType.toLowerCase().includes('fancy')) || (betData.gType && betData.gType.toLowerCase().includes('fancy'))) {
                    if (Number(Id('f-stake').value) === -1 && betData.max && Number(betData.max) !== 0) {
                        betData.amount = betData.max;
                    } else {
                        betData.amount = Number(Id('f-stake').value);
                    }
                } else {
                    if (Number(Id('b-stake').value) === -1 && betData.max && Number(betData.max) !== 0) {
                        betData.amount = betData.max;
                    } else {
                        betData.amount = Number(Id('b-stake').value);
                    }
                }

                if (betData.gType) {
                    betData.url = '/api/game/placebetgamenew';
                }

                if (betData.gameType === 'Match1') {
                    betData.url = '/api/game/placebet';
                }

                if (isAdmin) {
                    sendBroadcast("bet", JSON.stringify(betData));
                }

                window.placeGoldOldDiamondOrder(JSON.stringify(betData), true);
            }
        } catch (err) {
            console.log("aryan :::adminPlaceBet() error in try part", err);
        }

    }

} catch (er) {
    localStorage.setItem("book script main err" + new Date(), er.message)
    console.log('aryan :::aa => ' + er.message);
}

console.log('aryan :::book-script.js loading complete');
