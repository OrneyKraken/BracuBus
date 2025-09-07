package com.example.bracubus.model.util


import com.google.firebase.Timestamp
import java.time.*


fun LocalDate.startOfDayTimestamp(zoneId: ZoneId = ZoneId.systemDefault()): Timestamp {
    val zdt = this.atStartOfDay(zoneId)
    return Timestamp(zdt.toEpochSecond(), 0)
}


fun LocalDate.endOfDayTimestamp(zoneId: ZoneId = ZoneId.systemDefault()): Timestamp {
    val zdt = this.plusDays(1).atStartOfDay(zoneId)
    return Timestamp(zdt.toEpochSecond(), 0)
}