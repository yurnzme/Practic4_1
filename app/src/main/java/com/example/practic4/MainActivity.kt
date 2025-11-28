package com.example.electricalcalculator

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.pow
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerTask: Spinner
    private lateinit var layoutTask1: LinearLayout
    private lateinit var layoutTask2: LinearLayout
    private lateinit var layoutTask3: LinearLayout

    // Task 1 views
    private lateinit var etShortCircuitCurrent: EditText
    private lateinit var etFaultDuration: EditText
    private lateinit var etTransformerPower: EditText
    private lateinit var etCalculatedLoad: EditText
    private lateinit var etLoadDuration: EditText
    private lateinit var rgIsolation: RadioGroup
    private lateinit var rgMaterial: RadioGroup
    private lateinit var btnCalculate1: Button
    private lateinit var tvResult1: TextView

    // Task 2 views
    private lateinit var etShortCircuitPower: EditText
    private lateinit var rgVoltage: RadioGroup
    private lateinit var btnCalculate2: Button
    private lateinit var tvResult2: TextView

    // Task 3 views
    private lateinit var etNormalModeR: EditText
    private lateinit var etNormalModeX: EditText
    private lateinit var etMinimalModeR: EditText
    private lateinit var etMinimalModeX: EditText
    private lateinit var btnCalculate3: Button
    private lateinit var tvResult3: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinner()
        setupListeners()
    }

    private fun initViews() {
        spinnerTask = findViewById(R.id.spinnerTask)
        layoutTask1 = findViewById(R.id.layoutTask1)
        layoutTask2 = findViewById(R.id.layoutTask2)
        layoutTask3 = findViewById(R.id.layoutTask3)

        // Task 1
        etShortCircuitCurrent = findViewById(R.id.etShortCircuitCurrent)
        etFaultDuration = findViewById(R.id.etFaultDuration)
        etTransformerPower = findViewById(R.id.etTransformerPower)
        etCalculatedLoad = findViewById(R.id.etCalculatedLoad)
        etLoadDuration = findViewById(R.id.etLoadDuration)
        rgIsolation = findViewById(R.id.rgIsolation)
        rgMaterial = findViewById(R.id.rgMaterial)
        btnCalculate1 = findViewById(R.id.btnCalculate1)
        tvResult1 = findViewById(R.id.tvResult1)

        // Task 2
        etShortCircuitPower = findViewById(R.id.etShortCircuitPower)
        rgVoltage = findViewById(R.id.rgVoltage)
        btnCalculate2 = findViewById(R.id.btnCalculate2)
        tvResult2 = findViewById(R.id.tvResult2)

        // Task 3
        etNormalModeR = findViewById(R.id.etNormalModeR)
        etNormalModeX = findViewById(R.id.etNormalModeX)
        etMinimalModeR = findViewById(R.id.etMinimalModeR)
        etMinimalModeX = findViewById(R.id.etMinimalModeX)
        btnCalculate3 = findViewById(R.id.btnCalculate3)
        tvResult3 = findViewById(R.id.tvResult3)
    }

    private fun setupSpinner() {
        val tasks = arrayOf("Завдання 1", "Завдання 2", "Завдання 3")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tasks)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTask.adapter = adapter

        spinnerTask.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                showTask(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun showTask(taskNumber: Int) {
        layoutTask1.visibility = if (taskNumber == 0) View.VISIBLE else View.GONE
        layoutTask2.visibility = if (taskNumber == 1) View.VISIBLE else View.GONE
        layoutTask3.visibility = if (taskNumber == 2) View.VISIBLE else View.GONE
    }

    private fun setupListeners() {
        btnCalculate1.setOnClickListener { calculateTask1() }
        btnCalculate2.setOnClickListener { calculateTask2() }
        btnCalculate3.setOnClickListener { calculateTask3() }
    }

    private fun calculateTask1() {
        try {
            val ik = etShortCircuitCurrent.text.toString().toDoubleOrNull()
            val tf = etFaultDuration.text.toString().toDoubleOrNull()
            val pt = etTransformerPower.text.toString().toDoubleOrNull()
            val sm = etCalculatedLoad.text.toString().toDoubleOrNull()
            val tm = etLoadDuration.text.toString().toDoubleOrNull()

            if (ik == null || tf == null || pt == null || sm == null || tm == null) {
                Toast.makeText(this, "Заповніть всі поля", Toast.LENGTH_SHORT).show()
                return
            }

            val isolationType = when (rgIsolation.checkedRadioButtonId) {
                R.id.rbUninsulated -> IsolationType.UNINSULATED
                R.id.rbPaperRubberPVC -> IsolationType.PAPER_RUBBER_PVC
                R.id.rbRubberPlastic -> IsolationType.RUBBER_PLASTIC
                else -> IsolationType.PAPER_RUBBER_PVC
            }

            val material = when (rgMaterial.checkedRadioButtonId) {
                R.id.rbCopper -> Material.COPPER
                R.id.rbAluminum -> Material.ALUMINUM
                else -> Material.ALUMINUM
            }

            val calculator = Task1Calculator(ik, tf, pt, sm, tm, isolationType, material)
            val result = calculator.calculate()

            tvResult1.text = buildString {
                append("Результат:\n\n")
                append("Розрахунковий струм для нормального режиму, Iм: ${String.format("%.2f", result.im)} A\n\n")
                append("Розрахунковий струм для аварійного режиму, Iм.па: ${String.format("%.2f", result.imp)} A\n\n")
                append("Економічний переріз, Sек: ${String.format("%.2f", result.se)} мм²\n\n")
                append("Переріз, S: ${String.format("%.2f", result.s)} мм²")
            }
            tvResult1.visibility = View.VISIBLE

        } catch (e: Exception) {
            Toast.makeText(this, "Помилка розрахунку: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateTask2() {
        try {
            val sk = etShortCircuitPower.text.toString().toDoubleOrNull()

            if (sk == null) {
                Toast.makeText(this, "Заповніть поле потужності", Toast.LENGTH_SHORT).show()
                return
            }

            val usn = when (rgVoltage.checkedRadioButtonId) {
                R.id.rbVoltage63 -> 6.3
                R.id.rbVoltage105 -> 10.5
                R.id.rbVoltage37 -> 37.0
                R.id.rbVoltage115 -> 115.0
                R.id.rbVoltage230 -> 230.0
                else -> 10.5
            }

            val calculator = Task2Calculator(sk, usn)
            val result = calculator.calculate()

            tvResult2.text = buildString {
                append("Результат:\n\n")
                append("Сумарний опір для точки К₁, X_Σ: ${String.format("%.2f", result.x)} Ом\n\n")
                append("Початкове діюче значення струму трифазного КЗ, Iп0: ${String.format("%.2f", result.i)} кА")
            }
            tvResult2.visibility = View.VISIBLE

        } catch (e: Exception) {
            Toast.makeText(this, "Помилка розрахунку: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateTask3() {
        try {
            val rsn = etNormalModeR.text.toString().toDoubleOrNull()
            val xsn = etNormalModeX.text.toString().toDoubleOrNull()
            val rsmin = etMinimalModeR.text.toString().toDoubleOrNull()
            val xsmin = etMinimalModeX.text.toString().toDoubleOrNull()

            if (rsn == null || xsn == null || rsmin == null || xsmin == null) {
                Toast.makeText(this, "Заповніть всі поля", Toast.LENGTH_SHORT).show()
                return
            }

            val calculator = Task3Calculator(rsn, xsn, rsmin, xsmin)
            val result = calculator.calculate()

            tvResult3.text = buildString {
                append("Результат:\n\n")
                append("Імпеданс для нормального режиму: ${String.format("%.2f", result.zsh)} Ом\n\n")
                append("Імпеданс для мінімального режиму: ${String.format("%.2f", result.zshmin)} Ом\n\n")
                append("Сила струму для нормального режиму: ${String.format("%.2f", result.iln3)} А\n\n")
                append("Сила струму для мінімального режиму: ${String.format("%.2f", result.iln2)} А")
            }
            tvResult3.visibility = View.VISIBLE

        } catch (e: Exception) {
            Toast.makeText(this, "Помилка розрахунку: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

// Enums and Data Classes
enum class IsolationType {
    UNINSULATED,
    PAPER_RUBBER_PVC,
    RUBBER_PLASTIC
}

enum class Material {
    COPPER,
    ALUMINUM
}

data class Task1Result(val im: Double, val imp: Double, val se: Double, val s: Double)
data class Task2Result(val x: Double, val i: Double)
data class Task3Result(val zsh: Double, val zshmin: Double, val iln3: Double, val iln2: Double)

class Task1Calculator(
    private val ik: Double,
    private val tf: Double,
    private val pt: Double,
    private val sm: Double,
    private val tm: Double,
    private val isolationType: IsolationType,
    private val material: Material
) {
    companion object {
        const val UN = 10.0
        const val CT = 92.0
    }

    private val table = mapOf(
        IsolationType.UNINSULATED to mapOf(
            Material.COPPER to mapOf(
                1000.0 to 2.5, 3000.0 to 2.1, 5000.0 to 1.8
            ),
            Material.ALUMINUM to mapOf(
                1000.0 to 1.3, 3000.0 to 1.1, 5000.0 to 1.0
            )
        ),
        IsolationType.PAPER_RUBBER_PVC to mapOf(
            Material.COPPER to mapOf(
                1000.0 to 3.0, 3000.0 to 2.5, 5000.0 to 2.0
            ),
            Material.ALUMINUM to mapOf(
                1000.0 to 1.6, 3000.0 to 1.4, 5000.0 to 1.2
            )
        ),
        IsolationType.RUBBER_PLASTIC to mapOf(
            Material.COPPER to mapOf(
                1000.0 to 3.5, 3000.0 to 3.1, 5000.0 to 2.7
            ),
            Material.ALUMINUM to mapOf(
                1000.0 to 1.9, 3000.0 to 1.7, 5000.0 to 1.6
            )
        )
    )

    fun calculate(): Task1Result {
        val je = findJe()
        val im = sm / (sqrt(3.0) * UN * 2)
        val imp = im * 2
        val se = im / je
        val s = (ik * 1000) * sqrt(tf) / CT

        return Task1Result(im, imp, se, s)
    }

    private fun findJe(): Double {
        val ranges = table[isolationType]?.get(material) ?: throw Exception("Невірні параметри")

        return when {
            tm <= 1000 -> ranges[1000.0] ?: 0.0
            tm <= 3000 -> ranges[3000.0] ?: 0.0
            else -> ranges[5000.0] ?: 0.0
        }
    }
}

class Task2Calculator(private val sk: Double, private val usn: Double) {
    companion object {
        const val UK = 10.5
        const val SN = 6.3
    }

    fun calculate(): Task2Result {
        val xc = usn.pow(2) / sk
        val xt = (UK / 100) * (usn.pow(2) / SN)
        val x = xc + xt
        val i = usn / (sqrt(3.0) * x)

        return Task2Result(x, i)
    }
}

class Task3Calculator(
    private val rsn: Double,
    private val xsn: Double,
    private val rsmin: Double,
    private val xsmin: Double
) {
    companion object {
        const val UKMAX = 11.1
        const val UVN = 115.0
        const val SNOMT = 6.3
        const val UNN = 11.0
        const val L = 12.37
        const val R0 = 0.64
        const val X0 = 0.363
    }

    fun calculate(): Task3Result {
        val rl = L * R0
        val xl = L * X0

        val xt = (UKMAX * UVN.pow(2)) / (100 * SNOMT)

        val rsh = rsn
        val xsh = xsn + xt
        val zsh = sqrt(rsh.pow(2) + xsh.pow(2))

        val rshmin = rsmin
        val xshmin = xsmin + xt
        val zshmin = sqrt(rshmin.pow(2) + xshmin.pow(2))

        val iln3 = (UNN * 1000) / (sqrt(3.0) * sqrt((rl + rsh).pow(2) + (xl + xsh).pow(2)))
        val iln2 = (UNN * 1000) / (sqrt(3.0) * sqrt((rl + rshmin).pow(2) + (xl + xshmin).pow(2)))

        return Task3Result(zsh, zshmin, iln3, iln2)
    }
}