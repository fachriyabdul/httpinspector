package com.fachriyabdul.httpinspector.core.model

import kotlinx.serialization.Serializable

@Serializable
public data class HttpHeader(
    public val name: String,
    public val value: String,
)
