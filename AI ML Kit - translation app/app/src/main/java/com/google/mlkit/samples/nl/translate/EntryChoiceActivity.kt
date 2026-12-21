package com.google.mlkit.samples.nl.translate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.mlkit.samples.nl.translate.java.MainActivity as JavaMainActivity
import com.google.mlkit.samples.nl.translate.kotlin.MainActivity as KotlinMainActivity

class EntryChoiceActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_entry_choice)

    val listView = findViewById<ListView>(R.id.choice_list)
    val choices = listOf(
      Choice(
        "Java",
        "Run the ML Kit Translate quickstart written in Java.",
        Intent(this, JavaMainActivity::class.java)
      ),
      Choice(
        "Kotlin",
        "Run the ML Kit Translate quickstart written in Kotlin.",
        Intent(this, KotlinMainActivity::class.java)
      )
    )

    val adapter = object : ArrayAdapter<Choice>(
      this,
      android.R.layout.simple_list_item_2,
      android.R.id.text1,
      choices
    ) {
      override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent)
        val choice = getItem(position)
        val text1 = view.findViewById<TextView>(android.R.id.text1)
        val text2 = view.findViewById<TextView>(android.R.id.text2)
        text1.text = choice?.title
        text2.text = choice?.description
        return view
      }
    }

    listView.adapter = adapter
    listView.setOnItemClickListener { _, _, position, _ ->
      startActivity(choices[position].intent)
    }
  }

  data class Choice(val title: String, val description: String, val intent: Intent)

  companion object {
    init {
      AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
    }
  }
}
