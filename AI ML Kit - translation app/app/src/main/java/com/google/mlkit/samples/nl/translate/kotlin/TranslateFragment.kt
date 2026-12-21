/*
 * Copyright 2019 Google Inc. All Rights Reserved.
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

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.ToggleButton
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.mlkit.samples.nl.translate.R

/***
 * Fragment view for handling translations
 */
class TranslateFragment : Fragment() {

  private var ttsManager: TtsManager? = null
  private val compositionEngine = ZhuyinCompositionEngine()
  private var isZhuyinMode = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setHasOptionsMenu(false)
  }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?,
  ): View? {
    return inflater.inflate(R.layout.translate_fragment, container, false)
  }

  @SuppressLint("ClickableViewAccessibility")
  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    ttsManager = TtsManager(requireContext())

    val switchButton = view.findViewById<Button>(R.id.buttonSwitchLang)
    val sourceSyncButton = view.findViewById<ToggleButton>(R.id.buttonSyncSource)
    val targetSyncButton = view.findViewById<ToggleButton>(R.id.buttonSyncTarget)
    val textInputLayout = view.findViewById<TextInputLayout>(R.id.textInputLayout)
    val srcTextView: TextInputEditText = view.findViewById(R.id.sourceText)
    val targetTextView = view.findViewById<TextView>(R.id.targetText)
    val buttonSpeakTarget = view.findViewById<ImageButton>(R.id.buttonSpeakTarget)
    val downloadedModelsTextView = view.findViewById<TextView>(R.id.downloadedModels)
    val sourceLangSelector = view.findViewById<Spinner>(R.id.sourceLangSelector)
    val targetLangSelector = view.findViewById<Spinner>(R.id.targetLangSelector)
    val zhuyinPhoneticText = view.findViewById<TextView>(R.id.zhuyinPhoneticText)
    val viewModel = ViewModelProvider(this).get(
      TranslateViewModel::class.java
    )

    // Set up Zhuyin keyboard
    setupZhuyinKeyboard(view, srcTextView, sourceLangSelector)

    // Get available language list and set up source and target language spinners
    // with default selections.
    val adapter = ArrayAdapter(
      requireContext(),
      android.R.layout.simple_spinner_dropdown_item, viewModel.availableLanguages
    )
    sourceLangSelector.adapter = adapter
    targetLangSelector.adapter = adapter
    sourceLangSelector.setSelection(adapter.getPosition(TranslateViewModel.Language("en")))
    targetLangSelector.setSelection(adapter.getPosition(TranslateViewModel.Language("zh")))

    targetLangSelector.onItemSelectedListener = object : OnItemSelectedListener {
      override fun onItemSelected(
        parent: AdapterView<*>?,
        view: View?,
        position: Int,
        id: Long,
      ) {
        setProgressText(targetTextView)
        viewModel.targetLang.value = adapter.getItem(position)
      }

      override fun onNothingSelected(parent: AdapterView<*>?) {
        targetTextView.text = ""
      }
    }

    switchButton.setOnClickListener {
      val targetText = targetTextView.text.toString()
      setProgressText(targetTextView)
      val sourceLangPosition = sourceLangSelector.selectedItemPosition
      sourceLangSelector.setSelection(targetLangSelector.selectedItemPosition)
      targetLangSelector.setSelection(sourceLangPosition)

      // Also update srcTextView with targetText
      srcTextView.setText(targetText)
      viewModel.sourceText.value = targetText
    }

    // Set up toggle buttons to delete or download remote models locally.
    sourceSyncButton.setOnCheckedChangeListener { buttonView, isChecked ->
      if (!buttonView.isPressed) return@setOnCheckedChangeListener
      val language = adapter.getItem(sourceLangSelector.selectedItemPosition) ?: return@setOnCheckedChangeListener
      if (isChecked) {
        viewModel.downloadLanguage(language)
      } else {
        viewModel.deleteLanguage(language)
      }
    }
    targetSyncButton.setOnCheckedChangeListener { buttonView, isChecked ->
      if (!buttonView.isPressed) return@setOnCheckedChangeListener
      val language = adapter.getItem(targetLangSelector.selectedItemPosition) ?: return@setOnCheckedChangeListener
      if (isChecked) {
        viewModel.downloadLanguage(language)
      } else {
        viewModel.deleteLanguage(language)
      }
    }

    // Set up Text-To-Speech button click listeners
    textInputLayout.setEndIconOnClickListener {
      val text = srcTextView.text.toString()
      val selectedLang = sourceLangSelector.selectedItem as? TranslateViewModel.Language
      if (selectedLang != null) {
        ttsManager?.speak(text, selectedLang.code)
      }
    }

    buttonSpeakTarget.setOnClickListener {
      val text = targetTextView.text.toString()
      val selectedLang = targetLangSelector.selectedItem as? TranslateViewModel.Language
      if (selectedLang != null && text != getString(R.string.translate_progress)) {
        ttsManager?.speak(text, selectedLang.code)
      }
    }

    // Prefill default sample text if empty
    if (srcTextView.text.isNullOrEmpty()) {
      srcTextView.setText(R.string.default_source_text)
    }

    // Translate input text as it is typed
    srcTextView.addTextChangedListener(object : TextWatcher {
      override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
      override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
      override fun afterTextChanged(s: Editable) {
        setProgressText(targetTextView)
        viewModel.sourceText.postValue(s.toString())
      }
    })
    viewModel.translatedText.observe(
      viewLifecycleOwner,
      { resultOrError ->
        if (resultOrError.error != null) {
          srcTextView.error = resultOrError.error!!.localizedMessage
          zhuyinPhoneticText.visibility = View.GONE
        } else {
          val resultText = resultOrError.result ?: ""
          targetTextView.text = resultText

          val selectedTarget = targetLangSelector.selectedItem as? TranslateViewModel.Language
          if (selectedTarget != null && (selectedTarget.code == "zh" || selectedTarget.code.startsWith("zh")) && resultText.isNotEmpty()) {
            val zhuyin = ZhuyinConverter.getZhuyin(resultText)
            if (zhuyin.isNotEmpty()) {
              zhuyinPhoneticText.text = getString(R.string.zhuyin_phonetic_label, zhuyin)
              zhuyinPhoneticText.visibility = View.VISIBLE
            } else {
              zhuyinPhoneticText.visibility = View.GONE
            }
          } else {
            zhuyinPhoneticText.visibility = View.GONE
          }
        }
      }
    )

    // Update sync toggle button states based on downloaded models list.
    viewModel.availableModels.observe(
      viewLifecycleOwner,
      { translateRemoteModels ->
        val context = context ?: return@observe
        val output = context.getString(
          R.string.downloaded_models_label,
          translateRemoteModels
        )
        downloadedModelsTextView.text = output

        val sourceItem = adapter.getItem(sourceLangSelector.selectedItemPosition)
        if (sourceItem != null) {
          sourceSyncButton.isChecked = !viewModel.requiresModelDownload(
            sourceItem,
            translateRemoteModels
          )
        }
        val targetItem = adapter.getItem(targetLangSelector.selectedItemPosition)
        if (targetItem != null) {
          targetSyncButton.isChecked = !viewModel.requiresModelDownload(
            targetItem,
            translateRemoteModels
          )
        }
      }
    )
  }

  private fun setupZhuyinKeyboard(
    view: View,
    srcTextView: TextInputEditText,
    sourceLangSelector: Spinner
  ) {
    val zhuyinKeyboardPanel = view.findViewById<View>(R.id.zhuyinKeyboardPanel)
    val buttonCloseZhuyin = view.findViewById<ImageButton>(R.id.buttonCloseZhuyin)
    val buttonSwitchToAbc = view.findViewById<Button>(R.id.buttonSwitchToAbc)
    val buttonZhuyinSpace = view.findViewById<Button>(R.id.buttonZhuyinSpace)
    val buttonZhuyinBackspace = view.findViewById<Button>(R.id.buttonZhuyinBackspace)
    val buttonZhuyinFirstTone = view.findViewById<Button>(R.id.buttonZhuyinFirstTone)
    val buttonZhuyinDone = view.findViewById<Button>(R.id.buttonZhuyinDone)
    val zhuyinKeysContainer = view.findViewById<LinearLayout>(R.id.zhuyinKeysContainer)
    val compositionBufferText = view.findViewById<TextView>(R.id.compositionBufferText)
    val candidatesContainer = view.findViewById<LinearLayout>(R.id.candidatesContainer)

    val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    fun updateCandidateBar() {
      val buffer = compositionEngine.getBuffer()
      if (buffer.isNotEmpty()) {
        compositionBufferText.text = buffer
        compositionBufferText.visibility = View.VISIBLE
      } else {
        compositionBufferText.text = ""
        compositionBufferText.visibility = View.GONE
      }

      candidatesContainer.removeAllViews()
      val candidates = compositionEngine.getCandidates()
      for (candidate in candidates) {
        val candidateBtn = MaterialButton(
          requireContext(),
          null,
          com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
          text = candidate
          textSize = 15f
          minHeight = 0
          minWidth = 0
          val dp36 = (36 * resources.displayMetrics.density).toInt()
          layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp36
          ).apply {
            setMargins(4, 0, 4, 0)
          }
          setPadding(16, 0, 16, 0)
          setOnClickListener {
            insertTextAtCursor(srcTextView, candidate)
            compositionEngine.clear()
            updateCandidateBar()
          }
        }
        candidatesContainer.addView(candidateBtn)
      }
    }

    val switchToZhuyin = view.findViewById<Button>(R.id.buttonSwitchToZhuyin)
    var imeVisible = false
    var wantsZhuyin = false

    val back = object : OnBackPressedCallback(false) {
      override fun handleOnBackPressed() {
        wantsZhuyin = false
        isEnabled = false
        zhuyinKeyboardPanel.visibility = View.GONE
        compositionEngine.clear()
        updateCandidateBar()
        srcTextView.clearFocus()
      }
    }
    requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, back)

    fun renderKeyboard() {
      back.isEnabled = wantsZhuyin
      zhuyinKeyboardPanel.visibility =
        if (wantsZhuyin && !imeVisible) View.VISIBLE else View.GONE
      switchToZhuyin.visibility =
        if (imeVisible && !wantsZhuyin && srcTextView.hasFocus()) View.VISIBLE else View.GONE
    }

    // adjustResize reserves IME space. Wait for it to be released before showing the panel.
    view.addOnLayoutChangeListener { root, _, _, _, _, _, _, _, _ ->
      val insets = androidx.core.view.ViewCompat.getRootWindowInsets(root)
      imeVisible = insets?.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()) == true
      root.post { renderKeyboard() }
    }

    fun openKeyboard() {
      wantsZhuyin = isZhuyinMode
      srcTextView.showSoftInputOnFocus = !isZhuyinMode
      srcTextView.requestFocus()
      renderKeyboard()
      if (isZhuyinMode) {
        imm.hideSoftInputFromWindow(srcTextView.windowToken, 0)
      } else {
        compositionEngine.clear()
        updateCandidateBar()
        imm.showSoftInput(srcTextView, InputMethodManager.SHOW_IMPLICIT)
      }
    }

    sourceLangSelector.onItemSelectedListener = object : OnItemSelectedListener {
      override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        val selectedLang = sourceLangSelector.getItemAtPosition(position) as? TranslateViewModel.Language
        isZhuyinMode = selectedLang?.code?.startsWith("zh") == true
        srcTextView.showSoftInputOnFocus = !isZhuyinMode
        if (android.os.Build.VERSION.SDK_INT >= 24) {
          srcTextView.imeHintLocales = android.os.LocaleList(
            if (isZhuyinMode) java.util.Locale.ENGLISH
            else java.util.Locale.forLanguageTag(selectedLang?.code ?: "en")
          )
        }
        ViewModelProvider(this@TranslateFragment).get(TranslateViewModel::class.java)
          .sourceLang.value = selectedLang
        if (wantsZhuyin || (imeVisible && srcTextView.hasFocus())) openKeyboard()
      }

      override fun onNothingSelected(parent: AdapterView<*>?) {}
    }

    srcTextView.setOnFocusChangeListener { _, focused ->
      if (focused && isZhuyinMode && srcTextView.isInTouchMode) openKeyboard()
    }
    srcTextView.setOnClickListener { openKeyboard() }
    buttonCloseZhuyin.setOnClickListener { back.handleOnBackPressed() }
    buttonSwitchToAbc.setOnClickListener {
      isZhuyinMode = false
      openKeyboard()
    }
    switchToZhuyin.setOnClickListener {
      isZhuyinMode = true
      openKeyboard()
    }

    buttonZhuyinSpace.setOnClickListener {
      if (compositionEngine.hasComposition()) {
        val candidates = compositionEngine.getCandidates()
        val word = if (candidates.isNotEmpty()) candidates[0] else compositionEngine.getBuffer()
        insertTextAtCursor(srcTextView, word)
        compositionEngine.clear()
        updateCandidateBar()
      } else {
        insertTextAtCursor(srcTextView, " ")
      }
    }

    buttonZhuyinFirstTone.setOnClickListener {
      compositionEngine.appendSymbol("ˉ")
      updateCandidateBar()
    }

    buttonZhuyinBackspace.setOnClickListener {
      if (compositionEngine.hasComposition()) {
        compositionEngine.backspace()
        updateCandidateBar()
      } else {
        val start = srcTextView.selectionStart
        val end = srcTextView.selectionEnd
        val editable = srcTextView.text ?: return@setOnClickListener
        if (start == end && start > 0) {
          editable.delete(start - 1, start)
        } else if (start != end) {
          val minPos = kotlin.math.min(start, end)
          val maxPos = kotlin.math.max(start, end)
          editable.delete(minPos, maxPos)
        }
      }
    }

    buttonZhuyinDone.setOnClickListener {
      if (compositionEngine.hasComposition()) {
        val candidates = compositionEngine.getCandidates()
        val word = if (candidates.isNotEmpty()) candidates[0] else compositionEngine.getBuffer()
        insertTextAtCursor(srcTextView, word)
        compositionEngine.clear()
        updateCandidateBar()
      }
      back.handleOnBackPressed()
    }

    // Standard 4-row Dachen Zhuyin Keyboard layout
    val rows = listOf(
      listOf("ㄅ", "ㄉ", "ˇ", "ˋ", "ㄓ", "ˊ", "˙", "ㄚ", "ㄞ", "ㄢ", "ㄦ"),
      listOf("ㄆ", "ㄊ", "ㄍ", "ㄐ", "ㄔ", "ㄗ", "ㄧ", "ㄛ", "ㄟ", "ㄣ"),
      listOf("ㄇ", "ㄋ", "ㄎ", "ㄑ", "ㄕ", "ㄘ", "ㄨ", "ㄜ", "ㄠ", "ㄤ"),
      listOf("ㄈ", "ㄌ", "ㄏ", "ㄒ", "ㄖ", "ㄙ", "ㄩ", "ㄝ", "ㄡ", "ㄥ")
    )

    val density = resources.displayMetrics.density
    val keyHeight = (resources.configuration.screenHeightDp / 14).coerceIn(34, 50)
    val surface = com.google.android.material.color.MaterialColors.getColor(
      view, com.google.android.material.R.attr.colorSurface
    )
    zhuyinKeysContainer.removeAllViews()

    for (row in rows) {
      val rowLayout = LinearLayout(requireContext()).apply {
        orientation = LinearLayout.HORIZONTAL
        weightSum = row.size.toFloat()
        layoutParams = LinearLayout.LayoutParams(
          LinearLayout.LayoutParams.MATCH_PARENT,
          LinearLayout.LayoutParams.WRAP_CONTENT
        )
      }
      for (key in row) {
        val btn = MaterialButton(
          requireContext(),
          null,
          com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
          text = key
          textSize = 19f
          cornerRadius = (6 * density).toInt()
          backgroundTintList = android.content.res.ColorStateList.valueOf(surface)
          setTextColor(com.google.android.material.color.MaterialColors.getColor(
            view, com.google.android.material.R.attr.colorOnSurface
          ))
          minHeight = 0
          minWidth = 0
          setPadding(0, 0, 0, 0)
          layoutParams = LinearLayout.LayoutParams(
            0,
            (keyHeight * density).toInt(),
            1f
          ).apply {
            val gap = (2 * density).toInt()
            setMargins(gap, gap, gap, gap)
          }
          setOnClickListener {
            compositionEngine.appendSymbol(key)
            updateCandidateBar()
          }
        }
        rowLayout.addView(btn)
      }
      zhuyinKeysContainer.addView(rowLayout)
    }

    updateCandidateBar()
  }

  private fun insertTextAtCursor(editText: TextInputEditText, text: String) {
    val editable = editText.text ?: return
    val start = Math.max(editText.selectionStart, 0)
    val end = Math.max(editText.selectionEnd, 0)
    val minPos = Math.min(start, end)
    val maxPos = Math.max(start, end)
    editable.replace(minPos, maxPos, text, 0, text.length)
  }

  private fun setProgressText(tv: TextView) {
    val context = context ?: return
    tv.text = context.getString(R.string.translate_progress)
  }

  override fun onDestroyView() {
    ttsManager?.close()
    ttsManager = null
    super.onDestroyView()
  }

  companion object {
    fun newInstance(): TranslateFragment {
      return TranslateFragment()
    }
  }
}
