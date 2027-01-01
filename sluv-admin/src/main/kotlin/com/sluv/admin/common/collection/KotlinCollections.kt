package com.sluv.admin.common.collection

import java.util.Collections

// Keep the former Stream.toList mutation contract at the Java collection boundary.
internal fun <T> Sequence<T>.toUnmodifiableList(): List<T> = Collections.unmodifiableList(toList())
