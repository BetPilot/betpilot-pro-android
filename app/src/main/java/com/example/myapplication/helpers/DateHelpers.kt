package com.example.myapplication.helpers

import java.text.SimpleDateFormat
import java.util.*


fun Long.toDate(): String = SimpleDateFormat("dd MMM yy hh:mm:ss").format(Date().also { it.time = this })