package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView

class PhrasesActivity : Activity() {
    private val limit = 16

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draw()
    }

    private fun draw() {
        val content = column()
        content.addView(TextView(this).apply { text = "Sentence keys for: ${Prefs.profile(this@PhrasesActivity)}. Press ★ on the keyboard to use them. Tap one to edit it."; textSize = 16f; setTextColor(Ui.soft) })
        val phrases = Prefs.phrases(this)
        phrases.forEachIndexed { index, phrase ->
            content.addView(button("${phrase.label}: ${phrase.text}") { edit(index) })
        }
        if (phrases.size < limit) content.addView(button("+ Add a sentence key") { edit(-1) })
        show(content)
    }

    private fun edit(index: Int) {
        val phrases = Prefs.phrases(this).toMutableList()
        val old = phrases.getOrNull(index)
        var color = old?.color ?: 0
        val form = column()
        val label = EditText(this).apply { hint = "Name on the key"; setSingleLine(); setText(old?.label ?: "") }
        val text = EditText(this).apply { hint = "Sentence it types"; setText(old?.text ?: "") }
        val enter = CheckBox(this).apply { this.text = "Press Enter afterwards (send it)"; isChecked = old?.enter ?: false }
        form.addView(label)
        form.addView(text)
        form.addView(enter)
        form.addView(button("Key color") { pickColor("Key color") { color = it } })

        val builder = AlertDialog.Builder(this)
            .setTitle(if (old == null) "New sentence key" else "Edit sentence key")
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val sentence = text.text.toString()
                if (sentence.isNotEmpty()) {
                    val name = label.text.toString().ifBlank { sentence.take(10) }
                    val phrase = Phrase(name, sentence, enter.isChecked, color)
                    if (old == null) phrases.add(phrase) else phrases[index] = phrase
                    Prefs.setPhrases(this, phrases)
                    draw()
                }
            }
        if (old != null) builder.setNeutralButton("Delete") { _, _ ->
            phrases.removeAt(index)
            Prefs.setPhrases(this, phrases)
            draw()
        }
        builder.show()
    }
}
