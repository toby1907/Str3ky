package com.toby1907.str3ky.ui.session

sealed class SessionEvent{
    data class Break(val value:Long): SessionEvent()
    data class Session(val value:Long): SessionEvent()
    object BreakSession: SessionEvent()
    object SessionTime: SessionEvent()


}















