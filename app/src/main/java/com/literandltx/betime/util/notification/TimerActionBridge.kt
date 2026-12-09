package com.literandltx.betime.util.notification

object TimerActionBridge {
    @Volatile var onToggle: (() -> Unit)? = null
    @Volatile var onAddMinute: (() -> Unit)? = null
    @Volatile var onFinish: (() -> Unit)? = null
}
