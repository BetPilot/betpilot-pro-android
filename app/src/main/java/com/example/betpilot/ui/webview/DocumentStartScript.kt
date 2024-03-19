package com.example.betpilot.ui.webview

val documentStartScript = """
    console.log('DOCUMENT_START_SCRIPT')
    const OriginalWebsocket = window.WebSocket
    const ProxiedWebSocket = function() {
      const ws = new OriginalWebsocket(...arguments)
      const u = arguments[0]
      ws.addEventListener("message", function (e) {
        if(window.NetworkDataProcessor && window.NetworkDataProcessor.processWS){
            NetworkDataProcessor.processWS(u,e)
        }
      })
      return ws;
    };
    window.WebSocket = ProxiedWebSocket;
""".trimIndent()