package com.vexeno.autostoptimer.domain.model

enum class DurationUnit(
    val label: String,
    val millisMultiplier: Long
) {
    SECONDS("秒", 1_000L),
    MINUTES("分钟", 60_000L),
    HOURS("小时", 3_600_000L)
}
