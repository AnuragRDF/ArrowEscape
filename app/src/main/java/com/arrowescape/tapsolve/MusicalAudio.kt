package com.arrowescape.tapsolve

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/** Main-thread sound controller. Missing/unloaded samples never block gameplay. */
class MusicalAudio(context: Context) {
    private val app = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val pool = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    ).build()
    private val notes = intArrayOf(R.raw.marimba_1,R.raw.marimba_2,R.raw.marimba_3,R.raw.marimba_4,
        R.raw.marimba_5,R.raw.marimba_6,R.raw.marimba_7,R.raw.marimba_8)
    private val ids = mutableMapOf<Int,Int>()
    private val ready = mutableSetOf<Int>()
    private val streams = ArrayDeque<Int>()
    private var closed = false
    init {
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0 && !closed) ready.add(id) }
        (notes.toList()+listOf(R.raw.blocked,R.raw.hint,R.raw.undo,R.raw.coin,R.raw.victory,R.raw.perfect)).forEach {
            ids[it] = pool.load(app,it,1)
        }
    }
    fun effect(resource: Int) {
        if (closed) return
        val id = ids[resource] ?: return
        if (id !in ready) return
        val stream = pool.play(id,.75f,.75f,1,0,1f)
        if (stream != 0) { streams.addLast(stream); if(streams.size > 16) streams.removeFirst() }
    }
    fun note(index: Int) = effect(notes[Math.floorMod(index,notes.size)])
    fun celebrate(perfect: Boolean) { handler.postDelayed({ effect(if(perfect) R.raw.perfect else R.raw.victory) },380) }
    fun preview() { stop(); notes.indices.forEach { i -> handler.postDelayed({ note(i) },i*360L) } }
    @Suppress("DEPRECATION")
    fun vibrate(success: Boolean) {
        val vibrator = app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if(vibrator.hasVibrator()) runCatching { vibrator.vibrate(VibrationEffect.createOneShot(if(success) 12L else 35L,VibrationEffect.DEFAULT_AMPLITUDE)) }
    }
    fun stop() { handler.removeCallbacksAndMessages(null); if(!closed) streams.forEach { pool.stop(it) }; streams.clear() }
    fun close() { if(closed)return; stop();closed=true;pool.release() }
}
