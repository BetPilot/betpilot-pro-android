package com.example.betpilot.data

sealed class ApiException(t: Throwable) : MyException(t)
open class PropertyNotFoundException(property: String) :
    ApiException(RuntimeException("Unable to find $property"))

class RoomNameNotFoundException : PropertyNotFoundException("roomName")
class ScriptNotFoundException : PropertyNotFoundException("scripturl")