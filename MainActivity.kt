package com.studio.python

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Typeface
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val ink = 0xFF17243A.toInt()
    private val muted = 0xFF738097.toInt()
    private val blue = 0xFF4169E1.toInt()
    private val pale = 0xFFEAF0FF.toInt()
    private val page = 0xFFF4F7FC.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private lateinit var editor: EditText
    private lateinit var console: TextView
    private lateinit var fileNameView: TextView
    private lateinit var run: Button
    private var activeFile = "main.py"
    private val worker = Executors.newSingleThreadExecutor()
    private val workspace by lazy { File(filesDir, "workspace").apply { mkdirs() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        if (!File(workspace, "main.py").exists()) {
            File(workspace, "main.py").writeText(
                "# Python Studio\\n" +
                "def greet(name):\\n" +
                "    return f\\"Привет, {name}!\\"\\n\\n" +
                "print(greet('мир'))\\n" +
                "for i in range(1, 4):\\n" +
                "    print('Шаг', i)\\n"
            )
        }
        buildScreen()
        openFile(activeFile)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(page)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(12))
            setBackgroundColor(white)
        }
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(TextView(this).apply {
            text = "Python Studio"
            textSize = 25f
            setTextColor(ink)
            setTypeface(typeface, Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        titleRow.addView(pillButton("Сохранить") { saveFile() })
        header.addView(titleRow)
        fileNameView = TextView(this).apply {
            text = activeFile
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(5), 0, 0)
        }
        header.addView(fileNameView)
        root.addView(header)

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(9), dp(14), dp(7))
        }
        toolbar.addView(pillButton("Мои файлы") { chooseFile() })
        toolbar.addView(space())
        toolbar.addView(pillButton("+ Файл") { newFile() })
        toolbar.addView(space())
        run = Button(this).apply {
            text = "▶ Запустить"
            isAllCaps = false
            textSize = 13f
            setTextColor(white)
            setBackgroundColor(blue)
            setOnClickListener { runCode() }
        }
        toolbar.addView(run)
        root.addView(toolbar)

        root.addView(sectionLabel("РЕДАКТОР"))
        editor = EditText(this).apply {
            textSize = 14f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFF25344D.toInt())
            setHintTextColor(muted)
            hint = "# Напиши Python-код здесь"
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(15), dp(14), dp(15), dp(14))
            setBackgroundColor(white)
            minLines = 10
            isVerticalScrollBarEnabled = true
            setHorizontallyScrolling(true)
        }
        val editorFrame = FrameLayout(this).apply {
            setPadding(dp(13), 0, dp(13), dp(8))
            addView(editor, FrameLayout.LayoutParams(-1, -1))
        }
        root.addView(editorFrame, LinearLayout.LayoutParams(-1, 0, 1f))

        val consoleBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), dp(8), dp(17), dp(6))
        }
        consoleBar.addView(sectionLabel("КОНСОЛЬ"), LinearLayout.LayoutParams(0, -2, 1f))
        consoleBar.addView(pillButton("Очистить") { console.text = "Результат выполнения появится здесь." })
        root.addView(consoleBar)

        console = TextView(this).apply {
            text = "Результат выполнения появится здесь."
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFFE4ECFA.toInt())
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(0xFF17243A.toInt())
            minLines = 4
            maxLines = 8
            isVerticalScrollBarEnabled = true
        }
        val consoleFrame = FrameLayout(this).apply {
            setPadding(dp(13), 0, dp(13), dp(12))
            addView(console, FrameLayout.LayoutParams(-1, -2))
        }
        root.addView(consoleFrame)
        setContentView(root)
    }

    private fun runCode() {
        saveFile(showToast = false)
        val source = editor.text.toString()
        run.isEnabled = false
        run.text = "Выполняется…"
        console.text = "Запуск Python 3.13…"
        worker.execute {
            val result = try {
                Python.getInstance().getModule("runner")
                    .callAttr("run_code", source, workspace.absolutePath).toString()
            } catch (e: Exception) {
                "Ошибка Python runtime: ${e.message}"
            }
            runOnUiThread {
                console.text = result
                run.isEnabled = true
                run.text = "▶ Запустить"
            }
        }
    }

    private fun saveFile(showToast: Boolean = true) {
        try {
            File(workspace, safeFileName(activeFile)).writeText(editor.text.toString())
            if (showToast) Toast.makeText(this, "Сохранено: $activeFile", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openFile(name: String) {
        val safe = safeFileName(name)
        val file = File(workspace, safe)
        if (!file.exists()) file.writeText("# Новый Python-файл\\n")
        activeFile = safe
        editor.setText(file.readText())
        fileNameView.text = safe
    }

    private fun chooseFile() {
        saveFile(false)
        val names = workspace.listFiles()
            ?.filter { it.isFile && it.extension == "py" }
            ?.map { it.name }
            ?.sorted()
            ?.toTypedArray() ?: emptyArray()
        if (names.isEmpty()) {
            Toast.makeText(this, "Пока нет Python-файлов", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Файлы проекта")
            .setItems(names) { _, which -> openFile(names[which]) }
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun newFile() {
        val field = EditText(this).apply {
            hint = "например, tools.py"
            setSingleLine(true)
        }
        AlertDialog.Builder(this)
            .setTitle("Создать Python-файл")
            .setView(field)
            .setPositiveButton("Создать") { _, _ ->
                var name = field.text.toString().trim()
                if (name.isNotEmpty()) {
                    if (!name.endsWith(".py")) name += ".py"
                    if (name.matches(Regex("[A-Za-z0-9_-]+\\.py"))) {
                        saveFile(false)
                        openFile(name)
                    } else {
                        Toast.makeText(this, "Используй латиницу, цифры, _ и -", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun safeFileName(value: String): String {
        val name = value.substringAfterLast('/').substringAfterLast('\\')
        return if (name.matches(Regex("[A-Za-z0-9_-]+\\.py"))) name else "main.py"
    }

    private fun sectionLabel(value: String) = TextView(this).apply {
        text = value
        textSize = 11f
        setTextColor(muted)
        setTypeface(typeface, Typeface.BOLD)
    }

    private fun pillButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setTextColor(blue)
        setBackgroundColor(pale)
        setOnClickListener { action() }
    }

    private fun space() = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(6), 1)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
