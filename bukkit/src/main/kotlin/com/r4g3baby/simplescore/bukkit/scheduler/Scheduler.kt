package com.r4g3baby.simplescore.bukkit.scheduler

import org.bukkit.entity.Entity

interface Scheduler {
    fun cancelTasks()
    fun runTask(task: Runnable)
    fun runEntityTask(entity: Entity, task: Runnable)
    fun runTaskAsync(task: Runnable)
    fun runTaskTimer(delay: Long, period: Long, task: Runnable)
    fun runTaskTimerAsync(delay: Long, period: Long, task: Runnable)
}
