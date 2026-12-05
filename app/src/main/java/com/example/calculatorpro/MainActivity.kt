package com.example.calculatorpro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.DecimalFormat

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 17)
    private val panel = Color.rgb(27, 29, 35)
    private val gold = Color.rgb(218, 170, 99)
    private val white = Color.WHITE
    private val muted = Color.rgb(155, 158, 168)

    private lateinit var content: LinearLayout
    private lateinit var screen: TextView
    private val history = mutableListOf<String>()
    private val df = DecimalFormat("#,##0.####")
    private var display = "0"
    private var first = 0.0
    private var operator = ""
    private var newNumber = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildShell()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "CALCULATOR PRO"
            textSize = 22f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(12, 22, 12, 18)
        })
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 8, 16, 12)
        }
        val scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(panel)
            gravity = Gravity.CENTER
        }
        listOf("Home", "លេខ", "សំណង់", "ខ្នាត", "ប្រវត្តិ").forEach { page ->
            nav.addView(Button(this).apply {
                text = page
                textSize = 11f
                setTextColor(gold)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { openPage(page) }
            }, LinearLayout.LayoutParams(0, 58, 1f))
        }
        root.addView(nav)
        setContentView(root)
        openPage("Home")
    }

    private fun openPage(page: String) {
        content.removeAllViews()
        when (page) {
            "Home" -> homePage()
            "លេខ" -> calculatorPage()
            "សំណង់" -> constructionPage()
            "ខ្នាត" -> converterPage()
            "ប្រវត្តិ" -> historyPage()
        }
    }

    private fun title(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 21f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 16, 0, 14)
        })
    }

    private fun label(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(white)
            setPadding(2, 12, 2, 5)
        })
    }

    private fun shape(color: Int, radius: Int = 16): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(14, 12, 14, 12)
        background = shape(panel, 18)
    }

    private fun txt(value: String, size: Float = 16f, color: Int = white) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
        }

    private fun button(value: String, action: () -> Unit) =
        Button(this).apply {
            text = value
            textSize = 14f
            setTextColor(white)
            background = shape(if (value == "=" || value == "គណនា" || value == "បម្លែង") gold else panel, 14)
            setOnClickListener { action() }
        }

    private fun field(hintText: String, default: String = "") =
        EditText(this).apply {
            hint = hintText
            setText(default)
            textSize = 16f
            setTextColor(white)
            setHintTextColor(muted)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            background = shape(panel, 12)
            setPadding(14, 12, 14, 12)
            isSingleLine = true
        }

    private fun addResult(value: String) {
        content.addView(txt(value, 16f, gold).apply { setPadding(4, 14, 4, 10) })
    }

    private fun saveHistory(expression: String, result: String) {
        history.add(0, "$expression = $result")
    }

    private fun format(value: Double): String =
        if (value.isFinite()) df.format(value) else "Error"

    private fun number(edit: EditText): Double =
        edit.text.toString().toDoubleOrNull() ?: 0.0

    private fun homePage() {
        title("សូមស្វាគមន៍")
        content.addView(txt("All-in-One Calculator", 17f, muted))
        listOf(
            "លេខ" to "គណនាលេខ បូក ដក គុណ ចែក",
            "សំណង់" to "ដែក បេតុង ឥដ្ឋ ស៊ីម៉ង់ត៍",
            "ខ្នាត" to "បម្លែងប្រវែង ផ្ទៃក្រឡា និងមាឌ",
            "ប្រវត្តិ" to "មើលលទ្ធផលដែលបានគណនា"
        ).forEach { (name, description) ->
            val c = card()
            c.addView(txt(name, 19f, gold))
            c.addView(txt(description, 14f, muted))
            c.setOnClickListener { openPage(name) }
            content.addView(c, LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 8, 0, 8)
            })
        }
    }

    private fun calculatorPage() {
        title("Calculator")
        val displayBox = card()
        screen = txt(display, 34f, white).apply {
            gravity = Gravity.RIGHT
            setPadding(8, 25, 8, 25)
        }
        displayBox.addView(screen)
        content.addView(displayBox)
        val keys = listOf(
            listOf("AC", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )
        keys.forEach { row ->
            val line = LinearLayout(this)
            row.forEach { key ->
                line.addView(button(key) { press(key) }, LinearLayout.LayoutParams(0, 65, 1f).apply {
                    setMargins(3, 4, 3, 4)
                })
            }
            content.addView(line)
        }
    }

    private fun press(key: String) {
        when (key) {
            "AC" -> {
                display = "0"; first = 0.0; operator = ""; newNumber = true
            }
            "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
            "±" -> display = if (display.startsWith("-")) display.drop(1) else "-$display"
            "%" -> display = format((display.toDoubleOrNull() ?: 0.0) / 100.0)
            "+", "−", "×", "÷" -> {
                first = display.toDoubleOrNull() ?: 0.0
                operator = key
                newNumber = true
            }
            "=" -> {
                val second = display.toDoubleOrNull() ?: 0.0
                val result = when (operator) {
                    "+" -> first + second
                    "−" -> first - second
                    "×" -> first * second
                    "÷" -> if (second != 0.0) first / second else Double.NaN
                    else -> second
                }
                val old = "$first $operator $second"
                display = format(result)
                if (result.isFinite()) saveHistory(old, display)
                operator = ""
                newNumber = true
            }
            "." -> {
                if (newNumber) { display = "0."; newNumber = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                if (newNumber || display == "0" || display == "Error") {
                    display = key; newNumber = false
                } else display += key
            }
        }
        screen.text = display
    }

    private fun section(name: String): LinearLayout {
        label(name)
        val box = card()
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(0, 5, 0, 12)
        })
        return box
    }

    private fun addField(box: LinearLayout, hintText: String, default: String = ""): EditText {
        val edit = field(hintText, default)
        box.addView(edit, LinearLayout.LayoutParams(-1, 54).apply {
            setMargins(0, 5, 0, 5)
        })
        return edit
    }

    private fun constructionPage() {
        title("Construction Calculator")
        concreteCalculator()
        brickCalculator()
        steelCalculator()
        cementCalculator()
    }

    private fun concreteCalculator() {
        val box = section("① គណនាបរិមាណបេតុង")
        val l = addField(box, "បណ្ដោយ (m)")
        val w = addField(box, "ទទឹង (m)")
        val h = addField(box, "កម្រាស់ / កម្ពស់ (m)")
        val result = txt("លទ្ធផលនឹងបង្ហាញនៅទីនេះ", 15f, gold)
        box.addView(button("គណនា") {
            val volume = number(l) * number(w) * number(h)
            result.text = "មាឌបេតុង: ${format(volume)} m³\nបូកបន្ថែម 5%: ${format(volume * 1.05)} m³"
            saveHistory("Concrete volume", "${format(volume)} m³")
        })
        box.addView(result)
    }

    private fun brickCalculator() {
        val box = section("② គណនាចំនួនឥដ្ឋ")
        val l = addField(box, "បណ្ដោយជញ្ជាំង (m)")
        val h = addField(box, "កម្ពស់ជញ្ជាំង (m)")
        val bl = addField(box, "បណ្ដោយឥដ្ឋ (m)", "0.20")
        val bh = addField(box, "កម្ពស់ឥដ្ឋ (m)", "0.06")
        val result = txt("លទ្ធផល", 15f, gold)
        box.addView(button("គណនា") {
            val area = number(l) * number(h)
            val brickArea = number(bl) * number(bh)
            result.text = if (brickArea > 0.0) {
                val count = area / brickArea * 1.1
                "ផ្ទៃជញ្ជាំង: ${format(area)} m²\nចំនួនឥដ្ឋប្រហែល: ${format(count)} ដុំ (បូក 10%)"
                    .also { saveHistory("Brick estimate", "${format(count)} pcs") }
            } else "សូមបញ្ចូលទំហំឥដ្ឋឱ្យត្រឹមត្រូវ"
        })
        box.addView(result)
    }

    private fun steelCalculator() {
        val box = section("③ គណនាទម្ងន់ដែក")
        val d = addField(box, "អង្កត់ផ្ចិតដែក (mm)", "12")
        val length = addField(box, "ប្រវែងដែកមួយដើម (m)", "12")
        val qty = addField(box, "ចំនួនដើម", "1")
        val result = txt("លទ្ធផល", 15f, gold)
        box.addView(button("គណនា") {
            val diameter = number(d)
            val len = number(length)
            val count = number(qty)
            result.text = if (diameter > 0 && len > 0 && count > 0) {
                val unitWeight = diameter * diameter / 162.0
                val total = unitWeight * len * count
                "ទម្ងន់ 1m: ${format(unitWeight)} kg\nទម្ងន់សរុប: ${format(total)} kg\nប្រវែងសរុប: ${format(len * count)} m"
                    .also { saveHistory("Steel weight", "${format(total)} kg") }
            } else "សូមបញ្ចូលទិន្នន័យឱ្យបានត្រឹមត្រូវ"
        })
        box.addView(result)
    }

    private fun cementCalculator() {
        val box = section("④ គណនាស៊ីម៉ង់ត៍")
        val volume = addField(box, "មាឌបេតុង (m³)")
        val rate = addField(box, "ស៊ីម៉ង់ត៍ក្នុង 1m³ (kg)", "350")
        val bag = addField(box, "ទម្ងន់មួយបាវ (kg)", "50")
        val result = txt("លទ្ធផល", 15f, gold)
        box.addView(button("គណនា") {
            val total = number(volume) * number(rate)
            val bagWeight = number(bag)
            result.text = if (bagWeight > 0) {
                "ស៊ីម៉ង់ត៍សរុប: ${format(total)} kg\nចំនួនបាវ: ${format(total / bagWeight)} បាវ"
                    .also { saveHistory("Cement estimate", "${format(total / bagWeight)} bags") }
            } else "សូមពិនិត្យទម្ងន់បាវ"
        })
        box.addView(result)
    }

    private fun converterPage() {
        title("Unit Converter")
        val categories = listOf("ប្រវែង", "ផ្ទៃក្រឡា", "មាឌ")
        val fromUnits = listOf(
            listOf("m", "cm", "mm", "km"),
            listOf("m²", "cm²", "mm²", "ha"),
            listOf("m³", "cm³", "L", "ml")
        )
        val factors = mapOf(
            "m" to 1.0, "cm" to 0.01, "mm" to 0.001, "km" to 1000.0,
            "m²" to 1.0, "cm²" to 0.0001, "mm²" to 0.000001, "ha" to 10000.0,
            "m³" to 1.0, "cm³" to 0.000001, "L" to 0.001, "ml" to 0.000001
        )
        val category = Spinner(this)
        category.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        content.addView(category)
        val input = field("បញ្ចូលចំនួន")
        content.addView(input)
        label("ពីខ្នាត")
        val from = Spinner(this)
        content.addView(from)
        label("បម្លែងទៅជា")
        val to = Spinner(this)
        content.addView(to)
        val result = txt("លទ្ធផលនឹងបង្ហាញនៅទីនេះ", 18f, gold)
        content.addView(result)

        fun updateUnits(index: Int) {
            val units = fromUnits[index]
            val adapter1 = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)
            from.adapter = adapter1
            to.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)
            if (units.size > 1) to.setSelection(1)
        }
        updateUnits(0)
        category.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateUnits(position)
            }
        }
        content.addView(button("បម្លែង") {
            val value = input.text.toString().toDoubleOrNull()
            if (value == null) {
                result.text = "សូមបញ្ចូលលេខ"
            } else {
                val source = from.selectedItem.toString()
                val destination = to.selectedItem.toString()
                val answer = value * (factors[source] ?: 1.0) / (factors[destination] ?: 1.0)
                result.text = "លទ្ធផល: ${format(answer)} $destination"
                saveHistory("Convert $value $source", "${format(answer)} $destination")
            }
        })
    }

    private fun historyPage() {
        title("ប្រវត្តិគណនា")
        content.addView(button("លុបប្រវត្តិទាំងអស់") {
            history.clear()
            historyPage()
        })
        if (history.isEmpty()) {
            content.addView(txt("មិនទាន់មានប្រវត្តិគណនាទេ", 15f, muted))
        } else {
            history.forEach { item ->
                val box = card()
                box.addView(txt(item, 15f, white))
                content.addView(box, LinearLayout.LayoutParams(-1, -2).apply {
                    setMargins(0, 5, 0, 5)
                })
            }
        }
    }
}
