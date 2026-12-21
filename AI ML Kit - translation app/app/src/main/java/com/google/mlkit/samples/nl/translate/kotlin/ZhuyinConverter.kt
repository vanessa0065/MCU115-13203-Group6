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
 * Utility to map Traditional Chinese characters to Zhuyin (ㄅㄆㄇㄈ) phonetics.
 */
object ZhuyinConverter {

  private val charToZhuyin = mapOf(
    '你' to "ㄋㄧˇ", '好' to "ㄏㄠˇ", '我' to "ㄨㄛˇ", '他' to "ㄊㄚ", '她' to "ㄊㄚ",
    '它' to "ㄊㄚ", '們' to "˙ㄇㄣ", '這' to "ㄓㄜˋ", '那' to "ㄋㄚˋ", '是' to "ㄕˋ",
    '不' to "ㄅㄨˋ", '在' to "ㄗㄞˋ", '有' to "ㄧㄡˇ", '個' to "ㄍㄜˋ", '人' to "ㄖㄣˊ",
    '中' to "ㄓㄨㄥ", '國' to "ㄍㄨㄛˊ", '大' to "ㄉㄚˋ", '小' to "ㄒㄧㄠˇ", '上' to "ㄕㄤˋ",
    '下' to "ㄒㄧㄚˋ", '來' to "ㄌㄞˊ", '去' to "ㄑㄩˋ", '說' to "ㄕㄨㄛ", '看' to "ㄎㄢˋ",
    '聽' to "ㄊㄧㄥ", '寫' to "ㄒㄧㄝˇ", '讀' to "ㄉㄨˊ", '學' to "ㄒㄩㄝˊ", '習' to "ㄒㄧˊ",
    '翻' to "ㄈㄢ", '譯' to "ㄧˋ", '應' to "ㄧㄥ", '用' to "ㄩㄥˋ", '程' to "ㄔㄥˊ",
    '式' to "ㄕˋ", '歡' to "ㄏㄨㄢ", '迎' to "ㄧㄥˊ", '謝' to "ㄒㄧㄝˋ", '早' to "ㄗㄠˇ",
    '安' to "ㄢ", '晚' to "ㄨㄢˇ", '再' to "ㄗㄞˋ", '見' to "ㄐㄧㄢˋ", '請' to "ㄑㄧㄥˇ",
    '問' to "ㄨㄣˋ", '為' to "ㄨㄟˋ", '什' to "ㄕㄣˊ", '麼' to "˙ㄇㄜ", '怎' to "ㄗㄣˇ",
    '樣' to "ㄧㄤˋ", '台' to "ㄊㄞˊ", '灣' to "ㄨㄢ", '日' to "ㄖˋ", '本' to "ㄅㄣˇ",
    '美' to "ㄇㄟˇ", '語' to "ㄩˇ", '文' to "ㄨㄣˊ", '字' to "ㄗˋ", '鍵' to "ㄐㄧㄢˋ",
    '盤' to "ㄆㄢˊ", '注' to "ㄓㄨˋ", '音' to "ㄧㄣ", '符' to "ㄈㄨˊ", '號' to "ㄏㄠˋ",
    '愛' to "ㄞˋ", '吃' to "㔇", '喝' to "ㄏㄜ", '玩' to "ㄨㄢˊ", '樂' to "ㄌㄜˋ",
    '喜' to "ㄒㄧˇ", '家' to "ㄐㄧㄚ", '水' to "ㄕㄨㄟˇ", '火' to "ㄏㄨㄛˇ",
    '天' to "ㄊㄧㄢ", '地' to "ㄉㄧˋ", '年' to "ㄋㄧㄢˊ", '月' to "ㄩㄝˋ",
    '時' to "ㄕˊ", '分' to "ㄈㄣ", '秒' to "ㄇㄧㄠˇ", '快' to "ㄎㄨㄞˋ", '慢' to "ㄇㄢˋ",
    '高' to "ㄍㄠ", '低' to "ㄉㄧ", '多' to "ㄉㄨㄛ", '少' to "ㄕㄠˇ",
    '生' to "ㄕㄥ", '師' to "ㄕ", '朋' to "ㄆㄥˊ", '友' to "ㄧㄡˇ", '心' to "ㄒㄧㄣ",
    '想' to "ㄒㄧㄤˇ", '念' to "ㄋㄧㄢˋ", '講' to "ㄐㄧㄤˇ", '話' to "ㄏㄨㄚˋ"
  )

  /**
   * Converts a given text to Zhuyin phonetic notation if Chinese characters exist.
   */
  fun getZhuyin(text: String): String {
    if (text.isBlank()) return ""
    val sb = StringBuilder()
    var hasZhuyin = false

    for (ch in text) {
      val zhuyin = charToZhuyin[ch]
      if (zhuyin != null) {
        sb.append(zhuyin).append(" ")
        hasZhuyin = true
      } else if (ch.isWhitespace()) {
        sb.append("  ")
      } else {
        sb.append(ch).append(" ")
      }
    }

    return if (hasZhuyin) sb.toString().trim() else ""
  }
}
