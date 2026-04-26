package org.freedu.chattingapplicationaib7.model


data class User(
    val uid: String = "",
    val name: String = "",
    val bio: String = "",
    val online: Boolean = false,
    val lastSeen: Long = 0L
)