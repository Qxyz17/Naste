package net.naste.utils.annotations

import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.annotation.AnnotationTarget.PROPERTY

@Target(FUNCTION, PROPERTY, CLASS)
@Retention(RUNTIME)
annotation class JNICExclude