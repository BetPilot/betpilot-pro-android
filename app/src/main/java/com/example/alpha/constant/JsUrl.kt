package com.example.alpha.constant

import com.example.alpha.helpers.decrypt1

object ValuesObj {

    private const val k = "api.github.com"

    private var FIREBASE_BASE_URL: String = "nRvT2he1Jq8JBDNi/af/ottYcLJvldP3WQymzSXgNpjfnRrKDtnpgD5nCrj7xBI5".decrypt1(k)


    object BookScript {
        const val ID = "best"
        var URL = FIREBASE_BASE_URL + "nC8ekmWEc20hRxDUCOnKVYveUjkMPMlnZvLMRlyGtAUdGrS81aQMMYbCtQpXAN7B+xEsQ2USu+EIxiiV2Z9z+g==".decrypt1(k)
    }

    object SocketScript {
        var ID = "GYzsXgICYAe3ySsmccW1dA==".decrypt1(k)
        var URL = "+AyOQ7uKfoyC3C6TQqyfeN4i85oJjqmvy7YydKCd7xhcEQExNEtAhJeIY97UDgDPisXmkzQWT0iWC+dr0YE+Fu0LNKLytSm/qprzfUWltNU=".decrypt1(k)
    }

    val BLOCKED_URLS = listOf("fANHOczyfe0HF5P7JB7Nww==".decrypt1(k))

}