
package com.example.calculatorpro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.*
import android.text.InputType
import android.animation.ValueAnimator
import org.json.JSONArray
import java.util.Locale
import kotlin.math.ceil

class MainActivity : Activity() {

    private val bg = Color.rgb(16, 16, 16)
    private val panel = Color.rgb(34, 34, 34)
    private val keyColor = Color.rgb(56, 56, 56)
    private val gold = Color.rgb(217, 173, 105)
    private val white = Color.WHITE

    private lateinit var display: TextView
    private lateinit var keypad: GridLayout
    private lateinit var drawer: LinearLayout
    private lateinit var drawerContent: LinearLayout

    private var drawerOpen = false
    private var currentInput = "0"
    private var firstNumber = 0.0
    private var operator = ""
    private var startNewNumber = false
    private var history = mutableListOf<String>()

    private val prefs by lazy {
        getSharedPreferences("calculator_data", MODE_PRIVATE)
    }

    private val icons = listOf(
        "🧮", "🏗️", "📐", "📏", "📦", "🏛️", "🔩", "🕘"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadHistory()
        showCalculator()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun background(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = white
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT
        }
    }

    private fun button(
        value: String,
        color: Int = keyColor,
        textColor: Int = white
    ): TextView {
        return text(value, 21f, textColor).apply {
            background = background(color, 12)
            isClickable = true
            isFocusable = true
            setPadding(dp(4), dp(12), dp(4), dp(12))
        }
    }

    private fun baseLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
    }

    // ================= CALCULATOR =================

    private fun showCalculator() {
        val root = baseLayout()

        val title = text("CALCULATOR PRO", 19f, gold)
        title.typeface = Typeface.DEFAULT_BOLD
        root.addView(
            title,
            LinearLayout.LayoutParams(-1, dp(48))
        )

        display = text("0", 42f, white).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = background(panel, 14)
        }

        root.addView(
            display,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                bottomMargin = dp(12)
            }
        )

        // ប្រអប់តារាងលេខ និង Menu នៅក្នុងប្រអប់តែមួយ
        val keypadBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = background(panel, 16)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            gravity = Gravity.CENTER_VERTICAL
        }

        // បន្ទាត់បញ្ឈនៅខាងឆ្វេង
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            background = background(keyColor, 10)
            clipToOutline = true
        }

        drawerContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            alpha = 0f
        }

        drawer.addView(
            drawerContent,
            LinearLayout.LayoutParams(-1, -1)
        )

        val collapsedWidth = dp(9)
        val expandedWidth = dp(58)

        drawer.layoutParams = LinearLayout.LayoutParams(
            collapsedWidth,
            -1
        ).apply {
            rightMargin = dp(8)
        }

        drawer.setOnClickListener {
            toggleDrawer(collapsedWidth, expandedWidth)
        }

        keypad = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            useDefaultMargins = false
        }

        keypadBox.addView(drawer)

        keypadBox.addView(
            keypad,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        root.addView(
            keypadBox,
            LinearLayout.LayoutParams(-1, 0, 3f)
        )

        createDrawerIcons()
        createKeys()

        setContentView(root)
    }

    // ================= DRAWER ANIMATION =================

    private fun toggleDrawer(
        collapsedWidth: Int,
        expandedWidth: Int
    ) {
        drawerOpen = !drawerOpen

        val start = drawer.width
        val end = if (drawerOpen) expandedWidth else collapsedWidth

        ValueAnimator.ofInt(start, end).apply {
            duration = 280
            interpolator = DecelerateInterpolator()

            addUpdateListener { animator ->
                val width = animator.animatedValue as Int
                drawer.layoutParams.width = width
                drawer.requestLayout()

                val progress =
                    (width - collapsedWidth).toFloat() /
                    (expandedWidth - collapsedWidth)

                drawerContent.alpha = progress.coerceIn(0f, 1f)
            }

            start()
        }
    }

    private fun createDrawerIcons() {
        drawerContent.removeAllViews()

        icons.forEachIndexed { index, icon ->
            val item = text(icon, 21f).apply {
                setPadding(0, dp(7), 0, dp(7))
                setOnClickListener {
                    when (index) {
                        0 -> showCalculator()
                        1 -> showConstructionMenu()
                        2 -> showUnitConverter()
                        3 -> showQuantityTools()
                        4 -> showConstructionMenu()
                        5 -> showEngineeringTools()
                        6 -> showUnitConverter()
                        7 -> showHistory()
                    }
                }
            }

            drawerContent.addView(
                item,
                LinearLayout.LayoutParams(-1, dp(46))
            )
        }
    }

    // ================= KEYPAD =================

    private fun createKeys() {
        keypad.removeAllViews()

        val keys = listOf(
            "AC", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        )

        keys.forEach { key ->
            val color = when (key) {
                "=", "+", "−", "×", "÷" -> gold
                "AC", "⌫", "%" -> Color.rgb(75, 75, 75)
                else -> keyColor
            }

            val textColor = if (key in listOf(
                "=", "+", "−", "×", "÷"
            )) Color.BLACK else white

            val b = button(key, color, textColor)

            b.setOnClickListener {
                handleKey(key)
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED, 1f
                )
                rowSpec = GridLayout.spec(
                    GridLayout.UNDEFINED, 1f
                )
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }

            keypad.addView(b, params)
        }
    }

    private fun updateDisplay() {
        display.text = currentInput
    }

    private fun handleKey(key: String) {
        when (key) {
            "AC" -> {
                currentInput = "0"
                firstNumber = 0.0
                operator = ""
                startNewNumber = false
            }

            "⌫" -> {
                if (!startNewNumber) {
                    currentInput =
                        if (currentInput.length > 1)
                            currentInput.dropLast(1)
                        else "0"
                }
            }

            "%" -> {
                currentInput =
                    format(currentInput.toDouble() / 100)
            }

            "±" -> {
                currentInput =
                    if (currentInput.startsWith("-"))
                        currentInput.drop(1)
                    else "-$currentInput"
            }

            "+", "−", "×", "÷" -> {
                firstNumber = currentInput.toDoubleOrNull() ?: 0.0
                operator = key
                startNewNumber = true
            }

            "=" -> calculate()

            "." -> {
                if (startNewNumber) {
                    currentInput = "0."
                    startNewNumber = false
                } else if (!currentInput.contains(".")) {
                    currentInput += "."
                }
            }

            else -> {
                if (startNewNumber || currentInput == "0") {
                    currentInput = key
                    startNewNumber = false
                } else {
                    currentInput += key
                }
            }
        }

        updateDisplay()
    }

    private fun calculate() {
        val second = currentInput.toDoubleOrNull() ?: 0.0

        val result = when (operator) {
            "+" -> firstNumber + second
            "−" -> firstNumber - second
            "×" -> firstNumber * second
            "÷" -> {
                if (second == 0.0) {
                    Toast.makeText(
                        this,
                        "Cannot divide by zero",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                firstNumber / second
            }
            else -> second
        }

        val expression =
            "${format(firstNumber)} $operator ${format(second)} = ${format(result)}"

        currentInput = format(result)
        addHistory(expression)
        operator = ""
        startNewNumber = true
    }

    private fun format(number: Double): String {
        if (!number.isFinite()) return "Error"
        return if (number % 1.0 == 0.0) {
            number.toLong().toString()
        } else {
            String.format(Locale.US, "%.8f", number)
                .trimEnd('0')
                .trimEnd('.')
        }
    }

    // ================= HISTORY =================

    private fun loadHistory() {
        val saved = prefs.getString("history", "[]") ?: "[]"
        try {
            val array = JSONArray(saved)
            history.clear()
            for (i in 0 until array.length()) {
                history.add(array.getString(i))
            }
        } catch (_: Exception) {
            history.clear()
        }
    }

    private fun saveHistory() {
        val array = JSONArray()
        history.forEach { array.put(it) }

        prefs.edit()
            .putString("history", array.toString())
            .apply()
    }

    private fun addHistory(value: String) {
        history.add(0, value)
        if (history.size > 100) {
            history = history.take(100).toMutableList()
        }
        saveHistory()
    }

    private fun showHistory() {
        val root = baseLayout()
        addHeader(root, "History")

        val clear = button("Clear History", keyColor, gold)
        clear.setOnClickListener {
            history.clear()
            saveHistory()
            showHistory()
        }
        root.addView(clear)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        if (history.isEmpty()) {
            list.addView(text("No history yet", 16f))
        } else {
            history.forEach {
                val item = text(it, 15f, white).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(10), dp(12), dp(10), dp(12))
                    background = background(panel, 10)
                }
                list.addView(
                    item,
                    LinearLayout.LayoutParams(-1, dp(55)).apply {
                        bottomMargin = dp(6)
                    }
                )
            }
        }

        scroll.addView(list)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        addBackButton(root)
        setContentView(root)
    }

    // ================= CONSTRUCTION =================

    private fun showConstructionMenu() {
        val root = baseLayout()
        addHeader(root, "Construction")

        val options = listOf(
            "Load Calculation",
            "Beam Design",
            "Column Design",
            "Slab Design",
            "Foundation Design"
        )

        options.forEachIndexed { index, name ->
            val item = button(name, keyColor, white)
            item.textSize = 16f
            item.setOnClickListener {
                when (index) {
                    0 -> loadCalculation()
                    1 -> beamCalculation()
                    2 -> columnCalculation()
                    3 -> slabCalculation()
                    4 -> footingCalculation()
                }
            }

            root.addView(
                item,
                LinearLayout.LayoutParams(-1, dp(52)).apply {
                    bottomMargin = dp(8)
                }
            )
        }

        addBackButton(root)
        setContentView(root)
    }

    private fun inputBox(
        hint: String,
        decimal: Boolean = true
    ): EditText {
        return EditText(this).apply {
            this.hint = hint
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            textSize = 16f
            inputType = if (decimal)
                InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    InputType.TYPE_NUMBER_FLAG_SIGNED
            else InputType.TYPE_CLASS_NUMBER
            background = background(panel, 10)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
    }

    private fun calculationPage(
        title: String,
        fields: List<String>,
        calculate: (List<Double>) -> String
    ) {
        val root = baseLayout()
        addHeader(root, title)

        val inputs = mutableListOf<EditText>()

        fields.forEach { hint ->
            val edit = inputBox(hint)
            inputs.add(edit)

            root.addView(
                edit,
                LinearLayout.LayoutParams(-1, dp(54)).apply {
                    bottomMargin = dp(10)
                }
            )
        }

        val result = text("Result", 20f, gold).apply {
            gravity = Gravity.CENTER
            background = background(panel, 12)
        }

        val calculateButton = button("CALCULATE", gold, Color.BLACK)
        calculateButton.setOnClickListener {
            val values = inputs.map {
                it.text.toString().toDoubleOrNull() ?: 0.0
            }

            val answer = calculate(values)
            result.text = answer
            addHistory("$title: $answer")
        }

        root.addView(calculateButton)
        root.addView(
            result,
            LinearLayout.LayoutParams(-1, dp(100)).apply {
                topMargin = dp(16)
            }
        )

        val warning = text(
            "Preliminary calculation only. Verify with applicable design codes and a qualified engineer.",
            11f,
            Color.LTGRAY
        )
        root.addView(warning)

        addBackButton(root)
        setContentView(root)
    }

    // 1. Load: 1.2D + 1.6L
    private fun loadCalculation() {
        calculationPage(
            "Load Calculation",
            listOf("Dead Load D (kN)", "Live Load L (kN)")
        ) { v ->
            val result = 1.2 * v[0] + 1.6 * v[1]
            "Factored Load = ${format(result)} kN"
        }
    }

    // 2. Simply supported beam with UDL
    private fun beamCalculation() {
        calculationPage(
            "Beam Design",
            listOf("Span L (m)", "Dead Load D (kN/m)", "Live Load L (kN/m)")
        ) { v ->
            val span = v[0]
            val load = 1.2 * v[1] + 1.6 * v[2]
            val moment = load * span * span / 8.0
            val shear = load * span / 2.0

            "Mu = ${format(moment)} kN.m\nVu = ${format(shear)} kN"
        }
    }

    // 3. Preliminary axial column load
    private fun columnCalculation() {
        calculationPage(
            "Column Load",
            listOf("Dead Load (kN)", "Live Load (kN)", "Area (m²)")
        ) { v ->
            val load = 1.2 * v[0] + 1.6 * v[1]
            val pressure =
                if (v[2] > 0) load / v[2] else 0.0

            "Factored Load = ${format(load)} kN\n" +
                "Average Stress = ${format(pressure)} kN/m²"
        }
    }

    // 4. One-way slab preliminary load
    private fun slabCalculation() {
        calculationPage(
            "Slab Design",
            listOf("Span (m)", "Dead Load (kN/m²)", "Live Load (kN/m²)")
        ) { v ->
            val load = 1.2 * v[1] + 1.6 * v[2]
            val moment = load * v[0] * v[0] / 8.0

            "Factored Load = ${format(load)} kN/m²\n" +
                "Moment per 1m strip = ${format(moment)} kN.m/m"
        }
    }

    // 5. Preliminary footing bearing pressure
    private fun footingCalculation() {
        calculationPage(
            "Foundation Design",
            listOf("Column Load (kN)", "Footing Length (m)", "Footing Width (m)")
        ) { v ->
            val area = v[1] * v[2]
            val pressure =
                if (area > 0) v[0] / area else 0.0

            "Footing Area = ${format(area)} m²\n" +
                "Bearing Pressure = ${format(pressure)} kN/m²"
        }
    }

    private fun showEngineeringTools() {
        showConstructionMenu()
    }

    // ================= UNIT CONVERTER =================

    private fun showUnitConverter() {
        val root = baseLayout()
        addHeader(root, "Unit Converter")

        val categories = listOf(
            "Length",
            "Area",
            "Weight"
        )

        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        val amount = inputBox("Enter value")

        val from = Spinner(this)
        val to = Spinner(this)

        val units = listOf(
            listOf("m", "cm", "mm", "km", "ft"),
            listOf("m²", "cm²", "ft²", "ha"),
            listOf("kg", "g", "ton", "lb")
        )

        fun updateUnits(index: Int) {
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                units[index]
            )
            from.adapter = adapter
            to.adapter = adapter
            if (units[index].size > 1) to.setSelection(1)
        }

        updateUnits(0)

        spinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updateUnits(position)
                }
            }

        root.addView(spinner)
        root.addView(amount)
        root.addView(from)
        root.addView(to)

        val result = text("Result", 22f, gold)
        val convert = button("CONVERT", gold, Color.BLACK)

        convert.setOnClickListener {
            val value =
                amount.text.toString().toDoubleOrNull() ?: 0.0

            val category = spinner.selectedItemPosition
            val source = from.selectedItem.toString()
            val target = to.selectedItem.toString()

            val answer = convertUnits(
                value, category, source, target
            )

            result.text = "$value $source = ${format(answer)} $target"
            addHistory(result.text.toString())
        }

        root.addView(convert)
        root.addView(result)

        addBackButton(root)
        setContentView(root)
    }

    private fun convertUnits(
        value: Double,
        category: Int,
        from: String,
        to: String
    ): Double {
        val factors = when (category) {
            0 -> mapOf(
                "m" to 1.0,
                "cm" to 0.01,
                "mm" to 0.001,
                "km" to 1000.0,
                "ft" to 0.3048
            )
            1 -> mapOf(
                "m²" to 1.0,
                "cm²" to 0.0001,
                "ft²" to 0.092903,
                "ha" to 10000.0
            )
            else -> mapOf(
                "kg" to 1.0,
                "g" to 0.001,
                "ton" to 1000.0,
                "lb" to 0.453592
            )
        }

        val source = factors[from] ?: 1.0
        val target = factors[to] ?: 1.0

        return value * source / target
    }

    // ================= QUANTITY TOOLS =================

    private fun showQuantityTools() {
        val root = baseLayout()
        addHeader(root, "Quantity Tools")

        val options = listOf(
            "Concrete Volume",
            "Brick Quantity",
            "Steel Weight"
        )

        options.forEachIndexed { index, name ->
            val item = button(name)
            item.setOnClickListener {
                when (index) {
                    0 -> concreteCalculation()
                    1 -> brickCalculation()
                    2 -> steelCalculation()
                }
            }
            root.addView(
                item,
                LinearLayout.LayoutParams(-1, dp(54)).apply {
                    bottomMargin = dp(8)
                }
            )
        }

        addBackButton(root)
        setContentView(root)
    }

    private fun concreteCalculation() {
        calculationPage(
            "Concrete Volume",
            listOf("Length (m)", "Width (m)", "Thickness (m)")
        ) { v ->
            val volume = v[0] * v[1] * v[2]
            "Concrete Volume = ${format(volume)} m³"
        }
    }

    private fun brickCalculation() {
        calculationPage(
            "Brick Quantity",
            listOf("Wall Length (m)", "Wall Height (m)", "Bricks per m²")
        ) { v ->
            val count = ceil(v[0] * v[1] * v[2])
            "Estimated Bricks = ${format(count)} pcs"
        }
    }

    private fun steelCalculation() {
        calculationPage(
            "Steel Weight",
            listOf("Diameter (mm)", "Length (m)", "Number of Bars")
        ) { v ->
            val weightPerMeter =
                v[0] * v[0] / 162.0

            val total = weightPerMeter * v[1] * v[2]

            "Unit Weight = ${format(weightPerMeter)} kg/m\n" +
                "Total Weight = ${format(total)} kg"
        }
    }

    // ================= NAVIGATION =================

    private fun addHeader(root: LinearLayout, title: String) {
        val header = text(title, 22f, gold)
        header.typeface = Typeface.DEFAULT_BOLD

        root.addView(
            header,
            LinearLayout.LayoutParams(-1, dp(58))
        )
    }

    private fun addBackButton(root: LinearLayout) {
        val back = button("BACK TO CALCULATOR", gold, Color.BLACK)
        back.setOnClickListener {
            showCalculator()
        }

        root.addView(
            back,
            LinearLayout.LayoutParams(-1, dp(52)).apply {
                topMargin = dp(12)
            }
        )
    }
}
