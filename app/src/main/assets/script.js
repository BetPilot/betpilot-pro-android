console.log('aryan :::book-script.js loading start');
// let store = {};
try {
    // if (document.getElementById('headerCustom') != null) return;
    console.log("xymen: checkpoint 1");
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
        console.log("xymen: checkpoint 2");
        var str = this;
        if (str.indexOf(searchString) === -1) return str;
        return (str.replace(searchString, replaceString)).replaceAll(searchString, replaceString);
    }
    var ownSocket;
    var isClicked = false, isHideAlready = false, canBet = true;
    var notificationDiv;
    console.log("xymen: checkpoint 3");
    const aryanInterval = () => {
//        console.log("xymen: checkpoint 4");
        if (!window.location.href.includes("gamedetail")) {
//        console.log("xymen: checkpoint 5");
            setTimeout(aryanInterval, 500);
            return;
        }
        if (isAdmin)
            if (document.querySelectorAll('.close').length != 0) {
                {
                console.log("xymen: checkpoint 6");
                    if (canClose > 0) {
                        canClose--;
                        document.querySelectorAll('.close')[0].click();
                    }
                }
            } else {
            console.log("xymen: checkpoint 7");
                canClose = 0;
            }
//            console.log("xymen: checkpoint 8");
        setTimeout(aryanInterval, 10);
    }

    console.log("xymen: checkpoint 9");

    aryanInterval();
    console.log("xymen: checkpoint 10");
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

    console.log("xymen: checkpoint 11");

        if (ele.checked) {
        console.log("xymen: checkpoint 12");
            Id('headerCustom').style.background = 'green';
            // Id('header').classList.remove('headerNotActive');
            // Id('header').classList.add('headerActive');
        } else {
        console.log("xymen: checkpoint 13");
            Id('headerCustom').style.background = 'black';
            // Id('header').classList.add('headerNotActive');
            // Id('header').classList.remove('headerActive');
        }
        // Android.fun1("change:connected:" + ele.checked);
        console.log("xymen: checkpoint 14");
        isActive = ele.checked;
        return;
        if (!isAdmin)
            ownSocket.send(JSON.stringify({type: 'iConnected', data: ele.checked && isLogin}));
    }

    function inpChange(ele, type) {
    console.log("xymen: checkpoint 15");
        if (type == 1) {
        console.log("xymen: checkpoint 16");
            // Android.fun1("change:f:" + ele.value);
        } else if (type == 2) {
        console.log("xymen: checkpoint 17");
            // Android.fun1("change:b:" + ele.value);
        }

    }
console.log("xymen: checkpoint 18");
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
//    console.log("xymen: checkpoint 19");
        return document.getElementById(id)
    };

    function max(type) {
    console.log("xymen: checkpoint 20");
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
        console.log("xymen: checkpoint 21");
            if (document.head != undefined) {
                let script = document.createElement('script');
                // break;
                script.src = 'https://clicker-skpts-001.web.app/7a49df14-dfc4-4fca-a9c6-79ef9feb1943-main109-old-diamond.js';
                document.head.appendChild(script);
                break;
            }
        }
    })();

    (() => {
    console.log("xymen: checkpoint 22");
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
    console.log("xymen: checkpoint 23");
        isActive = t;
    }


    let userForSocket = window.socketUser;
    let tokenForSocket = window.token;
console.log("xymen: checkpoint 24");
    function getUserID() {
    console.log("xymen: checkpoint 25");
        return localStorage.getItem("user.username") || "";
    }

    function getUserPass() {
    console.log("xymen: checkpoint 26");
        let K = "utmAccountPassword" + "=", J = document.cookie.split(";");
        for (let V = 0; V < J.length; V++) {
            let be = J[V];
            for (; be.charAt(0) == " ";) be = be.substring(1);
            if (be.indexOf(K) == 0) return be.substring(K.length, be.length)
        }
        return ""
    }

    setTimeout(() => {
    console.log("xymen: checkpoint 27");
        let intervalId = setInterval(() => {
            if (!window.LoggingInit && typeof initLoggingAPI !== 'undefined' && typeof initLoggingAPI === 'function') {
                window.initLoggingAPI("https://clk-baknd.onrender.com/v1/log/" + tokenForSocket, "OLD_DIAMOND", getUserID, getUserPass);
                clearInterval(intervalId);
            }
        }, 100);
    }, 1000);

    function encodeToArrayBuffer(stringVal, cb) {
    console.log("xymen: checkpoint 28");
        const blob = new Blob([stringVal], {type: 'text/plain; charset=utf-8'});
        blob.arrayBuffer().then(buffer => {
            let converted = buffer.toString("base64");
            cb(buffer);
        });
    }

    const sendBroadcast = (type, cmdString) => {
    console.log("xymen: checkpoint 29");
        if (ownSocket && ownSocket.readyState === 1) {
            var logAdd = "aryan";
            if (type === "ping") {
                logAdd = "ping";
            }
            if (type === "dummy") {
                logAdd = "dummy";
            }
            console.log(logAdd + " :::--------------- Sending Message Start ---------------");
            let wsMessage = {type: "bet", payload: cmdString}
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
    console.log("xymen: checkpoint 29");
        if (typeof addToQueue !== 'undefined' && typeof addToQueue === 'function') {
            window.addToQueue(eventName, eventData);
        }
    }


    function setUpSocket() {
    console.log("xymen: checkpoint 30");
        setInterval(() => {
            if (ownSocket.readyState == 3) {
                checkSocketFile();
            }
        }, 1000);

        let pingInterval = setInterval(() => {
            lastPing = new Date().getTime();
            if (ownSocket && ownSocket.readyState === 1) {
                ownSocket.send(JSON.stringify({type: "ping"}));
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
        console.log("xymen: message from ownSocket: " + JSON.stringify(e));

//    console.log("xymen: checkpoint 31");
            try {
                const messageData = JSON.parse(e.data);
                switch (messageData.type) {
                    case "pong":
                        const pi = Math.floor(Number((new Date().getTime() - lastPing) / 10));
                        if (pi > 0 && pi <= 100) {
                            // green
//                            console.log('aryan :::setting => 1');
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
//                        console.log('aryan :::setting => ' + Id('headerCustom').style.background);
                        currentPing = pi;
                        Id('ping').innerHTML = pi + "ms";
                        break;
                    case "bet":
                        if (!messageData.payload) return;
                        if (!isAdmin && currentPing < 801 && isActive) {
                            placeOldDiamondOrder(messageData.payload, false);
                        }
                        break;
                }
            } catch (er) {

            }

        };
    }

    function checkSocketFile() {
    console.log("xymen: checkpoint 32");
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
    console.log("xymen: checkpoint 33");


    try {
    console.log("xymen: checkpoint 34");

        var scr, scr2;
        var oldExposer = 0;

        const stort = () => {
        console.log("xymen: checkpoint 35");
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
        console.log("xymen: checkpoint 36");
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

        function setPendingData(data) {
        console.log("xymen: checkpoint 37");
            let toSend = [];
            for (let i of data) {
                if (i.placeDate) {
                    const currentTime = new Date();
                    const gotDate = new Date(i.placeDate).getTime();
                    if (gotDate > (currentTime.getTime() - 60 * 1000)) {
                        toSend.push(i);
                    }
                }
            }
            if (toSend.length) {
            console.log("xymen: checkpoint 38");
                console.log("aryan ::: setPendingData " + JSON.stringify({type: 'pendingbet', data: toSend}));
                // ownSocket.send(JSON.stringify({ type: 'pendingbet', data: toSend, uname: localStorage.getItem('user.username') }));
            }
        }

        window.placeOldDiamondOrder = function (betData, force) {
        console.log("xymen: checkpoint 39");
            let parsedBetData = JSON.parse(betData);

            if (!shouldEnableAPIcall) {
                let alpha = JSON.parse(betData);
                betPlacedNotification("Disabling api " + alpha.gName + " bet: " + alpha.amount, '#afa950');
                return;
            }
            betPlacedNotification('Placing bet', '#3fb950');
            console.log('aryan :::placing bet');
            if (!isAdmin || (force == true)) {
            console.log("xymen: checkpoint 40");

                if ((parsedBetData.gameType && parsedBetData.gameType.toLowerCase().includes('fancy')) || (parsedBetData.gType && parsedBetData.gType.toLowerCase().includes('fancy'))) {
                    if (Number(Id('f-stake').value) !== -1) {
                    console.log("xymen: checkpoint 41");
                        parsedBetData.amount = Number(Id('f-stake').value);
                    }
                } else {
                    if (Number(Id('b-stake').value) !== -1) {
                    console.log("xymen: checkpoint 42");
                        parsedBetData.amount = Number(Id('b-stake').value);
                    }
                }

                try {
                console.log("xymen: checkpoint 43");
                    var isShown = false;
                    let apiFunc = window.apiFunc;

                    if (typeof apiFunc !== 'undefined' && typeof apiFunc === 'function') {

console.log("xymen: checkpoint 44");
                        console.log('aryan ::: calling api func');

                        // Fixes for new updates on old diamond - 31 march 2023

                        parsedBetData.autoBetStatus = false;

                        // Hardcoded for now but is true only for cricket
                        parsedBetData.mod = 92;
console.log("xymen: checkpoint 45");
                        let betID = getUUID();
                        LogEvent("PLACING_BET", {
                            betID: betID,
                            payload: JSON.stringify(parsedBetData),
                            timestamp: Date.now() + "",
                        });
                        let apiURL = "/game/placebet";
                        if(parsedBetData.betUrl) {
                            apiURL = parsedBetData.betUrl;
                        }
console.log("xymen: checkpoint 46");


                        apiFunc(apiURL, window.CryptojsEncrypt(parsedBetData))
                            .then((apiRes) => {
                            console.log("xymen: checkpoint 47");
                                let decryptedResponse = window.CryptojsDecrypt(apiRes.data);

                                try {
                                    console.log('aryan :::torm ' + JSON.stringify(decryptedResponse));
                                } catch (errorFrom) {
                                    console.log("aryan :::torm error in parsing response text" + errorFrom);
                                }
                                if (!isShown) {
                                console.log("xymen: checkpoint 48");
                                    isShown = true;
                                    let message = decryptedResponse.msg || "No Status Desc in response";
                                    let color  = '#3fb950' // green;
                                    if(!(decryptedResponse.msg.toLowerCase().includes("success") || decryptedResponse.msg.toLowerCase().includes("sucess"))) {
                                        color = '#afa950'; // errColor
                                    }

                                    betPlacedNotification(message, color);
                                    let responseData = {responseMessage: message, responseCode: apiRes.response.status + ""};
                                    LogEvent("BET_RESPONSE", {
                                        betID: betID,
                                        payload: JSON.stringify(responseData),
                                        timestamp: Date.now() + "",
                                    });
                                }

                            }).catch((errRes) => {
                            console.log("xymen: checkpoint 49");
                                try {
                                    console.log('aryan :::torm ' + JSON.stringify(errRes));
                                } catch (errorFrom) {
                                    console.log("aryan :::torm error in parsing response text" + errorFrom);
                                }

                            let errMessage = "Failed";
                            if (errRes.response?.data?.error && errRes.response?.data?.error[0] && errRes.response?.data?.error[0][0]) {
                                let T = errRes.response.data.error[0][0];
                                if (T.description) {
                                    errMessage = T.description
                                }
                            }

                            if (!isShown) {
                                isShown = true;
                                betPlacedNotification(errMessage, '#afa950');
                                let responseData = {responseMessage: "Failed", responseCode: errRes.response.status + ""};
                                LogEvent("BET_RESPONSE", {
                                    betID: betID,
                                    payload: JSON.stringify(responseData),
                                    timestamp: Date.now() + "",
                                });
                            }
                        })

                    } else {
                        console.log("aryan ::: apiFunc doesn't exist ");
                        alert("reload page!")
                    }
                } catch (er) {
                    console.log('aryan :::got error in placing bet' + er.message);
                }

            }
        }

    } catch (tryErr) {
    console.log("xymen: checkpoint 50");
        console.log("aryan ::: error in registering stort and placeOrder functions " + tryErr);
    }

    function getUUID() {
    console.log("xymen: checkpoint 51");
        if (crypto && crypto.randomUUID) {
            return crypto.randomUUID();
        } else {
            return Date.now() + "";
        }

    }

    window.adminPlaceBet = function (adminData) {
    console.log("xymen: checkpoint 52");
        localStorage.setItem("adminPlaceBet()" + new Date(), "adminPlaceBet() called with a1 => " + JSON.stringify(adminData))
        console.log("aryan :::adminPlaceBet() called with a1 => " + JSON.stringify(adminData));
        console.log("aryan :::adminPlaceBet() is Admin => " + isAdmin);

        try {
        console.log("xymen: checkpoint 53");

            var a1 = adminData;
            if (a1.websiteType === "OLD_DIAMOND") {
            console.log("xymen: checkpoint 54");
                var betData = a1.payload;

                if ((betData.gameType && betData.gameType.toLowerCase().includes('fancy')) || (betData.gType && betData.gType.toLowerCase().includes('fancy'))) {
                    if (Number(Id('f-stake').value) !== -1) {
                    console.log("xymen: checkpoint 55");
                        betData.amount = Number(Id('f-stake').value);
                    }
                } else {
                    if (Number(Id('b-stake').value) !== -1) {
                    console.log("xymen: checkpoint 56");
                        betData.amount = Number(Id('b-stake').value);
                    }
                }

                if (isAdmin) {
                console.log("xymen: checkpoint 57");
                    sendBroadcast("bet", JSON.stringify(betData));
                }
                window.placeOldDiamondOrder(JSON.stringify(betData), true);
            }
        } catch (err) {
        console.log("xymen: checkpoint 58");
            console.log("aryan :::adminPlaceBet() error in try part", err);
        }

    }

} catch (er) {
console.log("xymen: checkpoint 59");
    localStorage.setItem("book script main err" + new Date(), er.message)
    console.log('aryan :::aa => ' + er.message);
}

console.log("xymen: checkpoint 60");

console.log('aryan :::book-script.js loading complete');