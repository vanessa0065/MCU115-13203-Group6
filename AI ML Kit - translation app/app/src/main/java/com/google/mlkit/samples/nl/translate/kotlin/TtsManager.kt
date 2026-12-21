/*
 * Copyright 2024 Google Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package com.google.mlkit.samples.nl.translate.kotlin

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Toast
import com.google.mlkit.samples.nl.translate.R
import java.util.Locale

/**
 * Helper class for managing TextToSpeech synthesis.
 */
class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
  private var isInitialized = false

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      isInitialized = true

      // Direct audio output to MEDIA stream for clear volume control
      val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
      tts?.setAudioAttributes(audioAttributes)
      tts?.setSpeechRate(1.0f)
      tts?.setPitch(1.0f)

      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          Log.d(TAG, "TTS started utterance: $utteranceId")
        }

        override fun onDone(utteranceId: String?) {
          Log.d(TAG, "TTS completed utterance: $utteranceId")
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          Log.e(TAG, "TTS error on utterance: $utteranceId")
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
          Log.e(TAG, "TTS error $errorCode on utterance: $utteranceId")
        }
      })

      Log.d(TAG, "TextToSpeech initialized successfully")
    } else {
      Log.e(TAG, "Initialization of TextToSpeech failed with status: $status")
    }
  }

  fun speak(text: String, languageCode: String) {
    if (text.isBlank()) return

    if (!isInitialized) {
      Toast.makeText(context, R.string.tts_error, Toast.LENGTH_SHORT).show()
      return
    }

    val localesToTry = getLocalesForLanguage(languageCode)
    var successLocale: Locale? = null

    for (locale in localesToTry) {
      val result = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
      if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
        successLocale = locale
        break
      }
    }

    if (successLocale == null) {
      Log.w(TAG, "No supported TTS voice found for languageCode: $languageCode")
      Toast.makeText(
        context,
        context.getString(R.string.tts_not_supported, languageCode),
        Toast.LENGTH_SHORT
      ).show()
      return
    }

    tts?.stop()

    val params = Bundle().apply {
      putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
    }

    val speakResult = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID)
    if (speakResult == TextToSpeech.ERROR) {
      Log.e(TAG, "TTS speak command returned TextToSpeech.ERROR")
      Toast.makeText(context, R.string.tts_error, Toast.LENGTH_SHORT).show()
    }
  }

  private fun getLocalesForLanguage(languageCode: String): List<Locale> {
    val list = mutableListOf<Locale>()
    val codeLower = languageCode.lowercase()

    when {
      codeLower == "zh" || codeLower.startsWith("zh-") || codeLower.startsWith("zh_") -> {
        list.add(Locale.TRADITIONAL_CHINESE) // zh_TW (繁體中文)
        list.add(Locale("zh", "HK"))
        list.add(Locale.TAIWAN)
        list.add(Locale.SIMPLIFIED_CHINESE) // zh_CN
        list.add(Locale.CHINA)
        list.add(Locale("zh"))
      }
      codeLower == "en" || codeLower.startsWith("en-") -> {
        list.add(Locale.US)
        list.add(Locale.UK)
        list.add(Locale.ENGLISH)
      }
      codeLower == "ja" -> {
        list.add(Locale.JAPAN)
        list.add(Locale.JAPANESE)
      }
      codeLower == "ko" -> {
        list.add(Locale.KOREA)
        list.add(Locale.KOREAN)
      }
      else -> {
        list.add(Locale.forLanguageTag(languageCode))
        list.add(Locale(languageCode))
      }
    }
    return list
  }

  fun stop() {
    tts?.stop()
  }

  fun close() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }

  companion object {
    private const val TAG = "TtsManager"
    private const val UTTERANCE_ID = "TranslateTtsUtterance"
  }
}
