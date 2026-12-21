package com.natzxdev.oritylauncher.bridge

import com.natzxdev.oritylauncher.ority.perf.OrityLogPipeline

object LogMultiplexer : LoggerBridge.EventLogListener {
    private val listeners = mutableListOf<LoggerBridge.EventLogListener>()

    fun addListener(listener: LoggerBridge.EventLogListener) {
        synchronized(listeners) {
            if (listeners.isEmpty()) {
                listeners.add(listener)
                LoggerBridge.setListener(this)
                //Ority: lines are batched (ring buffer, one delivery every 1.5 s) instead of one callback per line
                OrityLogPipeline.start { batch -> deliver(batch) }
                return
            }
            if (listener !in listeners) {
                listeners.add(listener)
            }
        }
    }

    fun removeListener(listener: LoggerBridge.EventLogListener) {
        synchronized(listeners) {
            listeners.remove(listener)
            if (listeners.isEmpty()) {
                LoggerBridge.setListener(null)
                OrityLogPipeline.stop()
            }
        }
    }

    override fun onEventLogged(text: String) {
        OrityLogPipeline.offer(text)
    }

    private fun deliver(batch: List<String>) {
        val snapshot = synchronized(listeners) { listeners.toList() }
        for (line in batch) {
            for (l in snapshot) {
                try { l.onEventLogged(line) } catch (_: Throwable) { }
            }
        }
    }
}
