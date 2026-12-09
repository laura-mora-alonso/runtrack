package es.lauramora.runtrack

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.Locale

class MainActivity : Activity() {
    private val ink = Color.rgb(21,38,62)
    private val accent = Color.rgb(23,107,112)
    private val muted = Color.rgb(82,100,122)
    private val prefs by lazy { getSharedPreferences("runtrack", MODE_PRIVATE) }
    private var runs = mutableListOf<Run>()
    private var date = LocalDate.now()
    private lateinit var metrics: TextView
    private lateinit var history: LinearLayout
    private lateinit var dateButton: Button
    private lateinit var distance: EditText
    private lateinit var duration: EditText
    private lateinit var message: TextView
    private val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("es", "ES"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ink
        window.navigationBarColor = Color.WHITE
        runs = load()
        date = savedInstanceState?.getString("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(234,241,243)); isFillViewport = true }
        val root = column().apply { setPadding(dp(20),dp(20),dp(20),dp(28)) }
        scroll.addView(root)
        val header = card(ink)
        header.addView(label("RunTrack", 27, Color.WHITE, true))
        header.addView(label("Tu diario de running", 14, Color.rgb(185,209,218)))
        root.addView(header, margins())
        val goal = card(Color.rgb(209,237,230))
        goal.addView(label("MEDIA MARATÓN · 4 ABRIL 2027", 12, accent, true))
        goal.addView(label("${Training.daysUntil(LocalDate.now())} días restantes · 21,1 km", 23, ink, true))
        root.addView(goal, margins())
        metrics = label("", 17, ink, true)
        val stats = card()
        stats.addView(label("Resumen", 14, muted))
        stats.addView(metrics)
        root.addView(stats, margins())
        val form = card()
        form.addView(label("Registrar entrenamiento", 20, ink, true))
        dateButton = button(date.format(formatter)) { chooseDate() }
        form.addView(dateButton, margins())
        distance = field("Distancia (km)")
        duration = field("Tiempo (minutos)")
        form.addView(distance, margins())
        form.addView(duration, margins())
        form.addView(button("Guardar entrenamiento") { saveRun() }, margins())
        message = label("", 13, accent)
        form.addView(message)
        root.addView(form, margins())
        val h = card()
        h.addView(label("Historial", 20, ink, true))
        history = column()
        h.addView(history)
        root.addView(h, margins())
        root.addView(label("Datos almacenados solo en este dispositivo. Sin GPS ni recomendaciones de entrenamiento.", 12, muted))
        setContentView(scroll)
        savedInstanceState?.let { distance.setText(it.getString("km","")); duration.setText(it.getString("minutes","")) }
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("date", date.toString())
        outState.putString("km", distance.text.toString())
        outState.putString("minutes", duration.text.toString())
    }

    private fun chooseDate() {
        DatePickerDialog(this, { _, y, m, d ->
            date = LocalDate.of(y,m+1,d); dateButton.text = date.format(formatter)
        }, date.year,date.monthValue-1,date.dayOfMonth).show()
    }

    private fun saveRun() {
        val km = distance.text.toString().replace(',','.').toDoubleOrNull()
        val min = duration.text.toString().replace(',','.').toDoubleOrNull()
        if (km == null || min == null || !Training.valid(km,min)) {
            message.text = "Introduce una distancia y una duración válidas."; return
        }
        runs.add(Run(UUID.randomUUID().toString(),date,km,min))
        persist(); distance.text.clear(); duration.text.clear()
        message.text = "Entrenamiento guardado."
        render()
    }

    private fun render() {
        val s = Training.summary(runs)
        metrics.text = "${fmt(s.km)} km   ·   ${s.pace} /km   ·   ${s.count} sesiones"
        history.removeAllViews()
        if(runs.isEmpty()) history.addView(label("Todavía no hay entrenamientos.",14,muted))
        runs.sortedByDescending { it.date }.forEach { run ->
            val row = column()
            row.addView(label("${run.date.format(formatter)} · ${fmt(run.km)} km",16,ink,true))
            row.addView(label("${fmt(run.minutes)} min · ${Training.pace(run.minutes,run.km)} /km",14,muted))
            row.addView(button("Eliminar sesión") {
                AlertDialog.Builder(this).setTitle("Eliminar entrenamiento").setMessage("¿Quieres eliminar esta sesión?")
                    .setNegativeButton("Cancelar",null).setPositiveButton("Eliminar") { _,_ ->
                        runs.removeAll { it.id==run.id }; persist(); render()
                    }.show()
            })
            history.addView(row,margins())
        }
    }

    private fun persist() {
        val a = JSONArray()
        runs.forEach { a.put(JSONObject().put("id",it.id).put("date",it.date.toString()).put("km",it.km).put("minutes",it.minutes)) }
        prefs.edit().putString("runs",a.toString()).apply()
    }

    private fun load(): MutableList<Run> {
        val result = mutableListOf<Run>()
        try {
            val a = JSONArray(prefs.getString("runs","[]") ?: "[]")
            for(i in 0 until a.length()) {
                val r = a.getJSONObject(i)
                runCatching {
                    val km=r.getDouble("km");val min=r.getDouble("minutes")
                    if(Training.valid(km,min)) result.add(Run(r.getString("id"),LocalDate.parse(r.getString("date")),km,min))
                }
            }
        } catch (_: Exception) { }
        return result
    }

    private fun fmt(value: Double) = String.format(Locale("es","ES"),"%.1f",value)
    private fun dp(value: Int) = (value * resources.displayMetrics.density + .5f).toInt()
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun margins() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin=dp(12);topMargin=dp(4) }
    private fun card(color: Int = Color.WHITE) = column().apply {
        background=GradientDrawable().apply { setColor(color);cornerRadius=dp(16).toFloat() }
        setPadding(dp(16),dp(16),dp(16),dp(16))
    }
    private fun label(text: String, size: Int, color: Int, bold: Boolean=false) = TextView(this).apply {
        this.text=text;textSize=size.toFloat();setTextColor(color);setPadding(0,dp(4),0,dp(4))
        if(bold)setTypeface(Typeface.DEFAULT,Typeface.BOLD)
    }
    private fun field(hint: String) = EditText(this).apply {
        this.hint=hint;contentDescription=hint;inputType=InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        setSingleLine(true);setTextColor(ink);setHintTextColor(muted)
    }
    private fun button(text: String, action: ()->Unit) = Button(this).apply {
        this.text=text;isAllCaps=false;setTextColor(Color.WHITE)
        background=GradientDrawable().apply{setColor(accent);cornerRadius=dp(10).toFloat()}
        minHeight=dp(48);setOnClickListener{action()}
    }
}
