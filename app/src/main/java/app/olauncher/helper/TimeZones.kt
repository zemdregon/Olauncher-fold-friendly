package app.olauncher.helper

internal fun timeZoneCity(zoneId: String): String = zoneId.substringAfterLast('/').replace('_', ' ')
