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

/**
 * Manages active Zhuyin (ㄅㄆㄇㄈ) composition buffer and candidate word lookups.
 */
class ZhuyinCompositionEngine {

  private val buffer = StringBuilder()

  fun appendSymbol(symbol: String) {
    buffer.append(symbol)
  }

  fun backspace(): Boolean {
    if (buffer.isNotEmpty()) {
      buffer.deleteCharAt(buffer.length - 1)
      return true
    }
    return false
  }

  fun clear() {
    buffer.clear()
  }

  fun getBuffer(): String {
    return buffer.toString()
  }

  fun hasComposition(): Boolean {
    return buffer.isNotEmpty()
  }

  fun getCandidates(): List<String> {
    val current = buffer.toString()
    if (current.isEmpty()) return emptyList()

    val exactMatch = dictionary[current]
    if (exactMatch != null) {
      return exactMatch
    }

    // Fallback: search candidates where dictionary key starts with or contains composition
    val partialMatches = mutableListOf<String>()
    for ((key, candidates) in dictionary) {
      if (key.startsWith(current) || current.startsWith(key)) {
        for (c in candidates) {
          if (!partialMatches.contains(c)) {
            partialMatches.add(c)
          }
        }
      }
    }
    return partialMatches
  }

  companion object {
    private val dictionary = mapOf(
      "ㄋㄧˇ" to listOf("你", "擬", "妮", "旎"),
      "ㄏㄠˇ" to listOf("好", "郝", "號"),
      "ㄨㄛˇ" to listOf("我", "握", "沃"),
      "ㄊㄚ" to listOf("他", "她", "它", "踏", "榻"),
      "ㄕˋ" to listOf("是", "事", "市", "世", "視", "試", "示", "室"),
      "ㄅㄨˋ" to listOf("不", "部", "步", "布", "簿"),
      "ㄗㄞˋ" to listOf("在", "再", "載"),
      "ㄧㄡˇ" to listOf("有", "友", "酉", "莠"),
      "ㄖㄣˊ" to listOf("人", "仁", "忍", "任"),
      "ㄓㄨㄥ" to listOf("中", "鐘", "終", "忠", "衷"),
      "ㄍㄨㄛˊ" to listOf("國", "果", "過"),
      "ㄉㄚˋ" to listOf("大", "達", "踏"),
      "ㄒㄧㄠˇ" to listOf("小", "曉"),
      "ㄌㄞˊ" to listOf("來"),
      "ㄑㄩˋ" to listOf("去", "趣", "軀"),
      "ㄕㄨㄛ" to listOf("說"),
      "ㄎㄢˋ" to listOf("看", "勘"),
      "ㄊㄧㄥ" to listOf("聽", "停", "廳"),
      "ㄒㄧㄝˇ" to listOf("寫"),
      "ㄉㄨˊ" to listOf("讀", "獨", "毒"),
      "ㄒㄩㄝˊ" to listOf("學", "穴"),
      "ㄈㄢ" to listOf("翻", "凡", "帆"),
      "ㄧˋ" to listOf("譯", "意", "易", "藝", "益", "議", "異"),
      "ㄏㄨㄢ" to listOf("歡", "環", "還"),
      "ㄧㄥˊ" to listOf("迎", "贏", "營", "螢"),
      "ㄒㄧㄝˋ" to listOf("謝", "卸", "瀉"),
      "ㄗㄠˇ" to listOf("早", "澡", "棗"),
      "ㄢ" to listOf("安", "按", "案"),
      "ㄐㄧㄢˋ" to listOf("見", "建", "健", "件", "鍵"),
      "ㄑㄧㄥˇ" to listOf("請"),
      "ㄨㄣˋ" to listOf("問"),
      "ㄊㄞˊ" to listOf("台", "臺", "抬"),
      "ㄨㄢ" to listOf("灣", "玩", "萬"),
      "ㄆㄢˊ" to listOf("盤", "盼"),
      "ㄓㄨˋ" to listOf("注", "住", "助", "祝"),
      "ㄧㄣ" to listOf("音", "陰", "印", "因"),
      "ㄋ" to listOf("你", "那", "南", "ㄋ"),
      "ㄏ" to listOf("好", "喝", "歡", "ㄏ"),
      "ㄨ" to listOf("我", "無", "五", "ㄨ"),
      "ㄊ" to listOf("他", "台", "天", "ㄊ"),
      "ㄕ" to listOf("是", "說", "師", "ㄕ"),
      "ㄅ" to listOf("不", "本", "包", "ㄅ"),
      "ㄗ" to listOf("在", "早", "再", "ㄗ"),
      "ㄧ" to listOf("一", "以", "意", "ㄧ"),
      "ㄖ" to listOf("人", "日", "入", "ㄖ"),
      "ㄓ" to listOf("中", "主", "知", "ㄓ"),
      "ㄍ" to listOf("高", "國", "過", "ㄍ"),
      "ㄉ" to listOf("大", "到", "地", "ㄉ"),
      "ㄒ" to listOf("小", "寫", "學", "ㄒ"),
      "ㄌ" to listOf("來", "了", "立", "ㄌ"),
      "ㄑ" to listOf("去", "請", "七", "ㄑ"),
      "ㄈ" to listOf("翻", "分", "風", "ㄈ"),
      "ㄐ" to listOf("見", "家", "九", "ㄐ")
    )
  }
}
