package com.elitetravels.jhunjhunu

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stamp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.Locale

// ============================================================================
// 1. BRAND THEME PALETTE (एलीट ट्रैवल झुंझुनू)
// ============================================================================
val NavyPrimary = Color(0xFF0B2545)
val NavySecondary = Color(0xFF163A6B)
val GoldAccent = Color(0xFFC9A227)
val GoldLight = Color(0xFFE5C158)
val CreamBg = Color(0xFFFAF8F5)
val EmeraldWa = Color(0xFF16A34A)

// ============================================================================
// 2. DATA MODELS
// ============================================================================
data class Candidate(
    val id: String,
    val name: String,
    val trade: String,
    val phone: String,
    val passport: String,
    val expType: String,
    val expYears: String,
    val ecnr: String,
    val status: String,
    val remarks: String
)

data class FlyerItem(
    val id: String,
    val title: String,
    val country: String,
    val note: String,
    val trades: List<String>,
    val imagePath: String,
    val isStamped: Boolean
)

// ============================================================================
// 3. TRADE & COUNTRY DICTIONARY FOR AUTO FLYER OCR
// ============================================================================
private val TRADE_RULES: List<Pair<String, List<String>>> = listOf(
    "Steel Fixer" to listOf("steel fixer", "steelfixer", "s. fixer", "bar bender", "barbenders"),
    "Shuttering Carpenter" to listOf("shuttering carpenter", "shuttering carp", "carpenter", "carp.", "gypsum carpenter"),
    "Mason" to listOf("mason", "all round mason", "civil mason"),
    "Block Mason" to listOf("block mason", "brick mason"),
    "Plaster Mason" to listOf("plaster mason", "plasterer"),
    "Tile Mason" to listOf("tile mason", "tiles mason", "marble mason"),
    "Electrician" to listOf("electrician", "elec.", "electrical tech"),
    "Plumber" to listOf("plumber", "plumbing", "sanitary fitter"),
    "Pipe Fitter" to listOf("pipe fitter", "pipefitter", "piping fitter"),
    "Welder" to listOf("welder", "mig welder", "tig welder", "3g welder", "6g welder"),
    "Fabricator" to listOf("fabricator", "pipe fabricator", "structural fabricator"),
    "Rigger" to listOf("rigger", "riggers"),
    "Scaffolder" to listOf("scaffolder", "scaffolding"),
    "Painter" to listOf("painter", "spray painter"),
    "Ductman" to listOf("ductman", "duct fabricator", "hvac duct"),
    "AC Technician" to listOf("ac technician", "a/c technician", "hvac"),
    "Helper" to listOf("helper", "helpers", "civil helper", "labour", "labor"),
    "Chargehand / Foreman" to listOf("foreman", "chargehand", "supervisor"),
    "Heavy Driver" to listOf("heavy driver", "trailer driver", "driver"),
    "Crane / JCB Operator" to listOf("crane operator", "jcb operator", "excavator", "forklift")
)

private val COUNTRY_RULES: List<Pair<String, List<String>>> = listOf(
    "Dubai" to listOf("dubai", "uae", "u.a.e", "abu dhabi", "sharjah", "ajman"),
    "Qatar" to listOf("qatar", "doha", "lusail"),
    "Saudi Arabia" to listOf("saudi", "ksa", "riyadh", "jeddah", "dammam", "jubail", "neom"),
    "Oman" to listOf("oman", "muscat", "salalah", "sohar"),
    "Kuwait" to listOf("kuwait", "ahmadi"),
    "Bahrain" to listOf("bahrain", "manama"),
    "Montenegro" to listOf("montenegro", "podgorica", "budva")
)

private val COMMON_TRADES_LIST = listOf(
    "Steel Fixer", "Shuttering Carpenter", "Mason", "Electrician",
    "Plumber", "Pipe Fitter", "Welder", "Fabricator",
    "Rigger", "Scaffolder", "Helper", "Chargehand / Foreman", "Heavy Driver"
)

fun extractTradesAndCountryFromText(rawText: String): Triple<String?, List<String>, String> {
    val norm = rawText.lowercase(Locale.ROOT)
        .replace(Regex("[\\r\\n]+"), " ")
        .replace(Regex("\\s+"), " ")

    val detectedCountry = COUNTRY_RULES.firstOrNull { (_, keywords) ->
        keywords.any { kw -> norm.contains(kw) }
    }?.first

    val foundTrades = mutableListOf<String>()
    TRADE_RULES.forEach { (canonical, patterns) ->
        val hit = patterns.any { pat ->
            val escaped = Regex.escape(pat)
            Regex("\\b${escaped}s?\\b", RegexOption.IGNORE_CASE).containsMatchIn(norm)
        }
        if (hit && !foundTrades.contains(canonical)) {
            foundTrades.add(canonical)
        }
    }

    val lines = rawText.split(Regex("\\r?\\n"))
        .map { it.trim() }
        .filter { it.length >= 4 }
    val ignored = setOf("urgent", "requirement", "wanted", "hiring", "free", "visa", "interview", "cv", "category")
    val suggestedTitle = lines.firstOrNull { line ->
        val cleaned = line.replace(Regex("[^a-zA-Z0-9\\s&.-]"), "").trim()
        cleaned.length >= 5 && !ignored.contains(cleaned.lowercase(Locale.ROOT))
    }?.take(42) ?: ""

    return Triple(detectedCountry, foundTrades, suggestedTitle)
}

// ============================================================================
// 4. BITMAP & EXACT STAMP STORAGE HELPERS
// ============================================================================
fun getCustomStampFile(context: Context): File {
    return File(context.filesDir, "elite_exact_brand_stamp.png")
}

fun generateDefaultBrandStampBitmap(): Bitmap {
    val w = 1200
    val h = 320
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    // Cream / Gold background
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.parseColor("#F5EFE0"),
                AndroidColor.parseColor("#FAF6EC"),
                AndroidColor.parseColor("#EFE5CC")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // Outer Gold Frame
    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#B5892E")
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }
    canvas.drawRect(5f, 5f, (w - 5).toFloat(), (h - 5).toFloat(), framePaint)

    // Inner White Card
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawRect(22f, 22f, (w - 22).toFloat(), (h - 22).toFloat(), cardPaint)

    val innerGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#C9A227")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    canvas.drawRect(22f, 22f, (w - 22).toFloat(), (h - 22).toFloat(), innerGoldPaint)

    // Left Circular Emblem
    val cx = 215f
    val cy = 160f
    val r = 114f

    canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FAF8F5")
    })
    canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#B5892E")
        style = Paint.Style.STROKE
        strokeWidth = 8f
    })

    // Navy Globe inside Emblem
    canvas.drawCircle(cx, cy - 28f, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0B2545")
    })

    // Gold Swoosh
    val swooshPath = android.graphics.Path().apply {
        moveTo(cx - 52f, cy - 6f)
        quadTo(cx, cy - 22f, cx + 48f, cy - 62f)
    }
    canvas.drawPath(swooshPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#C9A227")
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
    })

    // Emblem Hindi Text
    val emblemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0B2545")
        textSize = 30f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("एलीट ट्रैवल्स", cx, cy + 56f, emblemTitlePaint)

    val emblemTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#9A7814")
        textSize = 15f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("सपनों को नई उड़ान", cx, cy + 84f, emblemTagPaint)

    // Right Brand Text & Contact Number
    val rightX = 760f
    canvas.drawText("एलीट ट्रैवल झुंझुनू", rightX, 112f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0B2545")
        textSize = 64f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    })

    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#111827")
        textSize = 34f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("अधिक जानकारी और", rightX, 164f, subPaint)
    canvas.drawText("आवेदन के लिए संपर्क करें:", rightX, 206f, subPaint)

    canvas.drawText("📞 9460276124", rightX, 274f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0B2545")
        textSize = 60f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    })

    return bmp
}

fun loadActiveStampBitmap(context: Context): Bitmap {
    val customFile = getCustomStampFile(context)
    if (customFile.exists()) {
        BitmapFactory.decodeFile(customFile.absolutePath)?.let { return it }
    }
    return generateDefaultBrandStampBitmap()
}

fun stampFlyerWithBrandBanner(context: Context, flyerBitmap: Bitmap): Bitmap {
    val stampBitmap = loadActiveStampBitmap(context)
    val targetWidth = flyerBitmap.width.coerceAtLeast(720).coerceAtMost(1200)
    val scale = targetWidth.toFloat() / flyerBitmap.width.toFloat()
    val scaledFlyerH = (flyerBitmap.height * scale).toInt().coerceAtLeast(200)

    val stampAspect = stampBitmap.height.toFloat() / stampBitmap.width.toFloat()
    val scaledStampH = (targetWidth * stampAspect).toInt().coerceAtLeast(120)

    val combined = Bitmap.createBitmap(
        targetWidth,
        scaledFlyerH + scaledStampH,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(combined)
    val scaledFlyer = Bitmap.createScaledBitmap(flyerBitmap, targetWidth, scaledFlyerH, true)
    val scaledStamp = Bitmap.createScaledBitmap(stampBitmap, targetWidth, scaledStampH, true)

    canvas.drawBitmap(scaledFlyer, 0f, 0f, null)
    canvas.drawBitmap(scaledStamp, 0f, scaledFlyerH.toFloat(), null)
    return combined
}

fun saveBitmapToInternalFile(context: Context, bitmap: Bitmap, fileName: String): String {
    val dir = File(context.filesDir, "flyers")
    if (!dir.exists()) dir.mkdirs()
    val outFile = File(dir, fileName)
    FileOutputStream(outFile).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        out.flush()
    }
    return outFile.absolutePath
}

fun shareBitmapOnWhatsApp(context: Context, bitmap: Bitmap, caption: String) {
    try {
        val shareDir = File(context.cacheDir, "shared_flyers")
        if (!shareDir.exists()) shareDir.mkdirs()
        val file = File(shareDir, "Elite_Travels_JJN_Flyer.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Branded Flyer"))
    } catch (e: Exception) {
        Toast.makeText(context, "Share error: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// ============================================================================
// 5. LOCAL PREFERENCES PERSISTENCE
// ============================================================================
class EliteStorage(context: Context) {
    private val prefs = context.getSharedPreferences("elite_travels_jjn_prefs", Context.MODE_PRIVATE)

    fun getInitialCandidates(): List<Candidate> {
        val raw = prefs.getString("candidates_json", null)
        if (raw != null) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<Candidate>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        Candidate(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            trade = o.optString("trade"),
                            phone = o.optString("phone"),
                            passport = o.optString("passport", "N/A"),
                            expType = o.optString("expType", "Gulf Return"),
                            expYears = o.optString("expYears", "Experienced"),
                            ecnr = o.optString("ecnr", "ECNR"),
                            status = o.optString("status", "Available"),
                            remarks = o.optString("remarks", "")
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
            }
        }

        val defaults = listOf(
            Candidate("c1", "Vikram Singh Shekhawat", "Steel Fixer", "9829411201", "Z4918273", "Gulf Return", "4 Yrs Dubai", "ECNR", "Available", "Chirawa, Ready to fly"),
            Candidate("c2", "Rameshwar Lal Saini", "Mason", "9414688219", "P7823410", "Gulf Return", "3 Yrs Qatar", "ECR", "Shortlisted", "Block & Plaster specialist"),
            Candidate("c3", "Imran Khan", "Electrician", "9660234890", "R3094812", "Gulf Return", "5 Yrs Saudi", "ECNR", "Available", "Industrial & Building wiring"),
            Candidate("c4", "Sandeep Kumar Jat", "Shuttering Carpenter", "9782199044", "T9182736", "India Exp", "3 Yrs Jaipur", "ECNR", "Available", "Nawalgarh"),
            Candidate("c5", "Dinesh Kumawat", "Plumber", "9928374651", "U5647382", "Gulf Return", "2 Yrs Oman", "ECNR", "Available", "PPR & PVC fitting"),
            Candidate("c6", "Rajendra Prasad Verma", "Chargehand / Foreman", "9461122334", "W8192034", "Gulf Return", "7 Yrs UAE & Qatar", "ECNR", "Shortlisted", "Civil & Steel Fixer Foreman")
        )
        saveCandidates(defaults)
        return defaults
    }

    fun saveCandidates(list: List<Candidate>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("trade", c.trade)
                put("phone", c.phone)
                put("passport", c.passport)
                put("expType", c.expType)
                put("expYears", c.expYears)
                put("ecnr", c.ecnr)
                put("status", c.status)
                put("remarks", c.remarks)
            })
        }
        prefs.edit().putString("candidates_json", arr.toString()).apply()
    }

    fun getInitialFlyers(context: Context): List<FlyerItem> {
        val raw = prefs.getString("flyers_json", null)
        if (raw != null) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<FlyerItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val tradesArr = o.optJSONArray("trades") ?: JSONArray()
                    val tList = mutableListOf<String>()
                    for (j in 0 until tradesArr.length()) {
                        tList.add(tradesArr.getString(j))
                    }
                    val path = o.optString("imagePath", "")
                    if (path.isNotBlank() && File(path).exists()) {
                        list.add(
                            FlyerItem(
                                id = o.optString("id"),
                                title = o.optString("title"),
                                country = o.optString("country", "Dubai"),
                                note = o.optString("note", "Open Requirement"),
                                trades = tList,
                                imagePath = path,
                                isStamped = o.optBoolean("isStamped", true)
                            )
                        )
                    }
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
            }
        }

        // Seed 2 starter sample flyers with exact Brand Stamp
        val sample1 = createStarterFlyerBitmap(
            title = "Al Naboodah Civil Project",
            country = "UAE / DUBAI",
            trades = "Steel Fixer, Shuttering Carpenter, Mason",
            salary = "Salary: 1400 - 1800 AED + OT",
            topColor = AndroidColor.parseColor("#13315C")
        )
        val stamped1 = stampFlyerWithBrandBanner(context, sample1)
        val path1 = saveBitmapToInternalFile(context, stamped1, "sample_dubai.jpg")

        val sample2 = createStarterFlyerBitmap(
            title = "Doha MEP & Infra Co.",
            country = "QATAR",
            trades = "Electrician, Plumber, Pipe Fitter",
            salary = "Salary: 1600 - 2400 QAR + OT",
            topColor = AndroidColor.parseColor("#0B3B2E")
        )
        val stamped2 = stampFlyerWithBrandBanner(context, sample2)
        val path2 = saveBitmapToInternalFile(context, stamped2, "sample_qatar.jpg")

        val initial = listOf(
            FlyerItem("f1", "Al Naboodah Civil Project", "Dubai", "CV Selection", listOf("Steel Fixer", "Shuttering Carpenter", "Mason"), path1, true),
            FlyerItem("f2", "Doha MEP & Infra Co.", "Qatar", "Client Interview", listOf("Electrician", "Plumber", "Pipe Fitter"), path2, true)
        )
        saveFlyers(initial)
        return initial
    }

    private fun createStarterFlyerBitmap(
        title: String,
        country: String,
        trades: String,
        salary: String,
        topColor: Int
    ): Bitmap {
        val w = 800
        val h = 420
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = topColor
        })
        canvas.drawRoundRect(
            RectF(24f, 24f, (w - 24).toFloat(), (h - 24).toFloat()),
            20f, 20f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#C9A227")
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
        )
        canvas.drawText("URGENT REQUIREMENT • $country", 52f, 92f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E5C158")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText(title, 52f, 152f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText("Trades: $trades", 52f, 232f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText(salary, 52f, 304f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#34D399")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        return bmp
    }

    fun saveFlyers(list: List<FlyerItem>) {
        val arr = JSONArray()
        list.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("title", f.title)
                put("country", f.country)
                put("note", f.note)
                put("trades", JSONArray(f.trades))
                put("imagePath", f.imagePath)
                put("isStamped", f.isStamped)
            })
        }
        prefs.edit().putString("flyers_json", arr.toString()).apply()
    }
}

// ============================================================================
// 6. MAIN ACTIVITY & JETPACK COMPOSE UI
// ============================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = CreamBg) {
                    EliteTravelsApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EliteTravelsApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember { EliteStorage(context) }

    val flyers = remember { mutableStateListOf<FlyerItem>().apply { addAll(storage.getInitialFlyers(context)) } }
    val candidates = remember { mutableStateListOf<Candidate>().apply { addAll(storage.getInitialCandidates()) } }
    val selectedIds = remember { mutableStateMapOf<String, Boolean>() }

    var currentTab by remember { mutableStateOf(0) } // 0 = Flyers, 1 = Candidates, 2 = Shortlist

    // Active Candidate Trade Filter State
    var activeFlyerTrades by remember { mutableStateOf<List<String>>(emptyList()) }
    var activeFlyerSubTrade by remember { mutableStateOf("ALL") }
    var selectedDirectTrade by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    // Brand Stamp State
    var stampVersion by remember { mutableStateOf(0) }
    var showStampDialog by remember { mutableStateOf(false) }

    // Upload Flyer + Auto OCR State
    var showUploadFlyerDialog by remember { mutableStateOf(false) }
    var pickedFlyerBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isScanningOcr by remember { mutableStateOf(false) }
    var flyerTitleInput by remember { mutableStateOf("") }
    var flyerCountryInput by remember { mutableStateOf("Dubai") }
    var flyerNoteInput by remember { mutableStateOf("CV Selection") }
    val flyerTradesInput = remember { mutableStateListOf<String>() }
    var autoStampCheckbox by remember { mutableStateOf(true) }

    // Zoom / Stamp / Share Flyer Modal State
    var zoomedFlyer by remember { mutableStateOf<FlyerItem?>(null) }

    // Add Candidate Dialog State
    var showAddCandidateDialog by remember { mutableStateOf(false) }
    var newCandName by remember { mutableStateOf("") }
    var newCandTrade by remember { mutableStateOf("Steel Fixer") }
    var newCandPhone by remember { mutableStateOf("") }
    var newCandPassport by remember { mutableStateOf("") }
    var newCandExp by remember { mutableStateOf("3 Yrs Gulf") }

    // Shortlist Header
    var reqHeader by remember { mutableStateOf("Urgent Requirement - एलीट ट्रैवल झुंझुनू") }

    // Launcher for Picking Exact Brand Stamp Image
    val stampPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bmp = BitmapFactory.decodeStream(input)
                        if (bmp != null) {
                            FileOutputStream(getCustomStampFile(context)).use { out ->
                                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                            withContext(Dispatchers.Main) {
                                stampVersion++
                                Toast.makeText(context, "Exact Brand Stamp Saved!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Stamp upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Launcher for Picking WhatsApp Requirement Flyer + Automatic ML Kit OCR
    val flyerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isScanningOcr = true
                try {
                    val bmp = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    }
                    if (bmp != null) {
                        pickedFlyerBitmap = bmp
                        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                        val inputImage = InputImage.fromBitmap(bmp, 0)
                        val visionText = recognizer.process(inputImage).await()
                        val (detCountry, detTrades, detTitle) = extractTradesAndCountryFromText(visionText.text)

                        if (detCountry != null) flyerCountryInput = detCountry
                        if (detTitle.isNotBlank() && flyerTitleInput.isBlank()) flyerTitleInput = detTitle
                        detTrades.forEach { t ->
                            if (!flyerTradesInput.contains(t)) flyerTradesInput.add(t)
                        }
                        Toast.makeText(
                            context,
                            if (detTrades.isNotEmpty()) "Auto-read ${detTrades.size} trades!" else "Flyer scanned. Select trades below.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Scan complete. Choose trades manually.", Toast.LENGTH_SHORT).show()
                } finally {
                    isScanningOcr = false
                }
            }
        }
    }

    val activeStampBitmap = remember(stampVersion) { loadActiveStampBitmap(context) }

    fun saveFlyerEntry(goToFilteredCandidates: Boolean) {
        if (flyerTradesInput.isEmpty()) {
            Toast.makeText(context, "Kam se kam ek trade chunein!", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val baseBmp = pickedFlyerBitmap ?: generateDefaultBrandStampBitmap()
            val finalBmp = withContext(Dispatchers.IO) {
                if (autoStampCheckbox) stampFlyerWithBrandBanner(context, baseBmp) else baseBmp
            }
            val savedPath = withContext(Dispatchers.IO) {
                saveBitmapToInternalFile(context, finalBmp, "flyer_${System.currentTimeMillis()}.jpg")
            }
            val tradesCopy = flyerTradesInput.toList()
            val newItem = FlyerItem(
                id = "f_${System.currentTimeMillis()}",
                title = flyerTitleInput.ifBlank { "$flyerCountryInput Requirement" },
                country = flyerCountryInput,
                note = flyerNoteInput.ifBlank { "Open Requirement" },
                trades = tradesCopy,
                imagePath = savedPath,
                isStamped = autoStampCheckbox
            )
            flyers.add(0, newItem)
            storage.saveFlyers(flyers)

            // Reset modal form
            pickedFlyerBitmap = null
            flyerTitleInput = ""
            flyerTradesInput.clear()
            showUploadFlyerDialog = false

            if (goToFilteredCandidates) {
                activeFlyerTrades = tradesCopy
                activeFlyerSubTrade = "ALL"
                selectedDirectTrade = "FLYER_MATCH"
                currentTab = 1
            } else {
                Toast.makeText(context, "Flyer Saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = CreamBg,
        topBar = {
            Column {
                Surface(
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            BrandEmblemBadge()
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "एलीट ट्रैवल झुंझुनू",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "सपनों को नई उड़ान",
                                    color = GoldLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "Pipli Chowk, Jhunjhunu",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9460276124"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = NavyPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("9460276124", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                }
                HorizontalDivider(thickness = 2.dp, color = GoldAccent)

                // Active Flyer Trade Filter Banner
                if (selectedDirectTrade == "FLYER_MATCH" && activeFlyerTrades.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GoldAccent)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Flyer Trades: ${activeFlyerTrades.joinToString(", ")}",
                            color = NavyPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Clear ✕",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavyPrimary)
                                .clickable {
                                    selectedDirectTrade = "ALL"
                                    activeFlyerTrades = emptyList()
                                    activeFlyerSubTrade = "ALL"
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Flyers") },
                    label = { Text("Flyers", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = NavyPrimary,
                        indicatorColor = GoldLight.copy(alpha = 0.35f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Candidates") },
                    label = { Text("Candidates (${candidates.size})", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = NavyPrimary,
                        indicatorColor = GoldLight.copy(alpha = 0.35f)
                    )
                )
                val selCount = selectedIds.count { it.value }
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Shortlist") },
                    label = { Text("Shortlist ($selCount)", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = NavyPrimary,
                        indicatorColor = GoldLight.copy(alpha = 0.35f)
                    )
                )
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            0 -> FlyersTabScreen(
                padding = innerPadding,
                flyers = flyers,
                candidates = candidates,
                stampBitmap = activeStampBitmap,
                onOpenUpload = {
                    pickedFlyerBitmap = null
                    flyerTitleInput = ""
                    flyerTradesInput.clear()
                    showUploadFlyerDialog = true
                },
                onOpenStampSettings = { showStampDialog = true },
                onZoomFlyer = { zoomedFlyer = it },
                onFilterByFlyer = { item ->
                    activeFlyerTrades = item.trades
                    activeFlyerSubTrade = "ALL"
                    selectedDirectTrade = "FLYER_MATCH"
                    currentTab = 1
                },
                onDeleteFlyer = { item ->
                    flyers.remove(item)
                    storage.saveFlyers(flyers)
                }
            )

            1 -> CandidatesTabScreen(
                padding = innerPadding,
                candidates = candidates,
                selectedIds = selectedIds,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                selectedDirectTrade = selectedDirectTrade,
                onSelectDirectTrade = {
                    selectedDirectTrade = it
                    activeFlyerTrades = emptyList()
                    activeFlyerSubTrade = "ALL"
                },
                activeFlyerTrades = activeFlyerTrades,
                activeFlyerSubTrade = activeFlyerSubTrade,
                onSelectFlyerSubTrade = { activeFlyerSubTrade = it },
                onToggleSelect = { id ->
                    selectedIds[id] = !(selectedIds[id] ?: false)
                },
                onOpenAddCandidate = { showAddCandidateDialog = true },
                onGoShortlist = { currentTab = 2 }
            )

            else -> ShortlistTabScreen(
                padding = innerPadding,
                candidates = candidates,
                selectedIds = selectedIds,
                reqHeader = reqHeader,
                onReqHeaderChange = { reqHeader = it },
                onClearSelection = { selectedIds.clear() }
            )
        }
    }

    // ========================================================================
    // DIALOG 1: UPLOAD FLYER + AUTOMATIC OCR SCAN
    // ========================================================================
    if (showUploadFlyerDialog) {
        AlertDialog(
            onDismissRequest = { showUploadFlyerDialog = false },
            containerColor = Color.White,
            title = {
                Text("Upload & Auto-Scan Flyer", fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { flyerPickerLauncher.launch("image/*") },
                        border = BorderStroke(1.5.dp, GoldAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (pickedFlyerBitmap == null) "Select Flyer Photo (Auto-OCR)" else "Change Flyer Photo",
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isScanningOcr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavyPrimary)
                                .padding(10.dp)
                        ) {
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Reading Flyer Trades Automatically...", color = GoldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    pickedFlyerBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected Flyer",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }

                    OutlinedTextField(
                        value = flyerTitleInput,
                        onValueChange = { flyerTitleInput = it },
                        label = { Text("Company / Job Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = flyerCountryInput,
                            onValueChange = { flyerCountryInput = it },
                            label = { Text("Country") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = flyerNoteInput,
                            onValueChange = { flyerNoteInput = it },
                            label = { Text("Salary / Note") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Detected / Required Trades:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        flyerTradesInput.forEach { t ->
                            FilterChip(
                                selected = true,
                                onClick = { flyerTradesInput.remove(t) },
                                label = { Text("$t ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Text("Tap to Add Trade:", fontSize = 11.sp, color = Color.Gray)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        COMMON_TRADES_LIST.forEach { trade ->
                            if (!flyerTradesInput.contains(trade)) {
                                FilterChip(
                                    selected = false,
                                    onClick = { flyerTradesInput.add(trade) },
                                    label = { Text("+ $trade", fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CreamBg)
                            .clickable { autoStampCheckbox = !autoStampCheckbox }
                            .padding(8.dp)
                    ) {
                        Checkbox(
                            checked = autoStampCheckbox,
                            onCheckedChange = { autoStampCheckbox = it },
                            colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                        )
                        Text(
                            "Attach Exact Brand Stamp Banner at Bottom",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { saveFlyerEntry(goToFilteredCandidates = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
                ) {
                    Text("Save & Filter →", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { saveFlyerEntry(goToFilteredCandidates = false) }) {
                    Text("Save Only", color = NavyPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // ========================================================================
    // DIALOG 2: EXACT BRAND STAMP SETTINGS
    // ========================================================================
    if (showStampDialog) {
        AlertDialog(
            onDismissRequest = { showStampDialog = false },
            containerColor = Color.White,
            title = {
                Text("Exact Brand Stamp Banner", fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Apna exact stamp image upload karein jo har flyer ke niche lagega:",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    Image(
                        bitmap = activeStampBitmap.asImageBitmap(),
                        contentDescription = "Active Brand Stamp",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, GoldAccent, RoundedCornerShape(10.dp))
                    )
                    Button(
                        onClick = { stampPickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload Exact Stamp Image", fontWeight = FontWeight.Bold)
                    }
                    if (getCustomStampFile(context).exists()) {
                        TextButton(
                            onClick = {
                                getCustomStampFile(context).delete()
                                stampVersion++
                                Toast.makeText(context, "Reset to default banner", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset Default Banner", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStampDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // ========================================================================
    // DIALOG 3: FLYER ZOOM / STAMP / SHARE
    // ========================================================================
    zoomedFlyer?.let { item ->
        val bmp = remember(item.imagePath, stampVersion) {
            BitmapFactory.decodeFile(item.imagePath)
        }
        AlertDialog(
            onDismissRequest = { zoomedFlyer = null },
            containerColor = NavyPrimary,
            title = {
                Text(item.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${item.country} • ${item.trades.joinToString(", ")}",
                        color = GoldLight,
                        fontSize = 12.sp
                    )
                    bmp?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                bmp?.let { currentBmp ->
                                    scope.launch(Dispatchers.IO) {
                                        val stamped = stampFlyerWithBrandBanner(context, currentBmp)
                                        val updatedPath = saveBitmapToInternalFile(
                                            context,
                                            stamped,
                                            "stamped_${System.currentTimeMillis()}.jpg"
                                        )
                                        val idx = flyers.indexOfFirst { it.id == item.id }
                                        if (idx != -1) {
                                            val updated = flyers[idx].copy(imagePath = updatedPath, isStamped = true)
                                            flyers[idx] = updated
                                            storage.saveFlyers(flyers)
                                            withContext(Dispatchers.Main) {
                                                zoomedFlyer = updated
                                                Toast.makeText(context, "Brand Stamp Applied!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stamp", color = Color.White, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                bmp?.let { currentBmp ->
                                    val msg = "*${item.title}* (${item.country})\nTrades: ${item.trades.joinToString(", ")}\n\n*एलीट ट्रैवल झुंझुनू • सपनों को नई उड़ान*\nसंपर्क करें: *9460276124*"
                                    shareBitmapOnWhatsApp(context, currentBmp, msg)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldWa, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetTrades = item.trades
                        zoomedFlyer = null
                        activeFlyerTrades = targetTrades
                        activeFlyerSubTrade = "ALL"
                        selectedDirectTrade = "FLYER_MATCH"
                        currentTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
                ) {
                    Text("Find Matching Candidates →", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { zoomedFlyer = null }) {
                    Text("Close", color = Color.LightGray)
                }
            }
        )
    }

    // ========================================================================
    // DIALOG 4: ADD CANDIDATE
    // ========================================================================
    if (showAddCandidateDialog) {
        AlertDialog(
            onDismissRequest = { showAddCandidateDialog = false },
            containerColor = Color.White,
            title = { Text("Add Candidate", fontWeight = FontWeight.ExtraBold, color = NavyPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCandName,
                        onValueChange = { newCandName = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCandTrade,
                        onValueChange = { newCandTrade = it },
                        label = { Text("Trade (e.g., Steel Fixer, Mason) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCandPhone,
                        onValueChange = { newCandPhone = it },
                        label = { Text("Mobile / WhatsApp *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCandPassport,
                        onValueChange = { newCandPassport = it },
                        label = { Text("Passport Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCandExp,
                        onValueChange = { newCandExp = it },
                        label = { Text("Experience") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCandName.isBlank() || newCandTrade.isBlank() || newCandPhone.isBlank()) {
                            Toast.makeText(context, "Name, Trade aur Phone zaroori hain!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        candidates.add(
                            0,
                            Candidate(
                                id = "c_${System.currentTimeMillis()}",
                                name = newCandName.trim(),
                                trade = newCandTrade.trim(),
                                phone = newCandPhone.trim(),
                                passport = newCandPassport.trim().uppercase(Locale.ROOT).ifBlank { "N/A" },
                                expType = "Gulf Return",
                                expYears = newCandExp.trim().ifBlank { "Experienced" },
                                ecnr = "ECNR",
                                status = "Available",
                                remarks = ""
                            )
                        )
                        storage.saveCandidates(candidates)
                        newCandName = ""
                        newCandPhone = ""
                        newCandPassport = ""
                        showAddCandidateDialog = false
                        Toast.makeText(context, "Candidate Added!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
                ) {
                    Text("Save", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCandidateDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

// ============================================================================
// 7. COMPOSABLE SCREENS & BRAND EMBLEM
// ============================================================================
@Composable
fun BrandEmblemBadge() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(CreamBg)
            .border(2.dp, GoldAccent, CircleShape)
    ) {
        ComposeCanvas(modifier = Modifier.size(34.dp)) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val radius = size.minDimension * 0.34f
            drawCircle(color = NavyPrimary, radius = radius, center = center)
            val arcPath = Path().apply {
                moveTo(size.width * 0.15f, size.height * 0.62f)
                quadraticBezierTo(size.width * 0.52f, size.height * 0.45f, size.width * 0.85f, size.height * 0.22f)
            }
            drawPath(
                path = arcPath,
                color = GoldAccent,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "एलीट",
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NavyPrimary,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
        )
    }
}

@Composable
fun FlyersTabScreen(
    padding: PaddingValues,
    flyers: List<FlyerItem>,
    candidates: List<Candidate>,
    stampBitmap: Bitmap,
    onOpenUpload: () -> Unit,
    onOpenStampSettings: () -> Unit,
    onZoomFlyer: (FlyerItem) -> Unit,
    onFilterByFlyer: (FlyerItem) -> Unit,
    onDeleteFlyer: (FlyerItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(NavyPrimary, NavySecondary)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Auto Flyer Reader & Exact Brand Stamp",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Flyer upload karte hi trades read honge aur aapka stamp niche lagega.",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenStampSettings,
                            border = BorderStroke(1.dp, GoldAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Brand Stamp", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onOpenUpload,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload & Scan", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenStampSettings() }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Image(
                        bitmap = stampBitmap.asImageBitmap(),
                        contentDescription = "Brand Stamp",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(140.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text("Active Brand Stamp", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = NavyPrimary)
                        Text("Tap to change stamp image", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        items(flyers, key = { it.id }) { flyer ->
            val matchCount = candidates.count { c ->
                flyer.trades.any { ft ->
                    c.trade.contains(ft, ignoreCase = true) || ft.contains(c.trade, ignoreCase = true)
                }
            }
            val bmp = remember(flyer.imagePath) { BitmapFactory.decodeFile(flyer.imagePath) }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clickable { onZoomFlyer(flyer) }
                    ) {
                        bmp?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = flyer.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, NavyPrimary.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Text(
                            text = flyer.country,
                            color = NavyPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldAccent)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        IconButton(
                            onClick = { onDeleteFlyer(flyer) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(flyer.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text(flyer.trades.joinToString(" • "), color = GoldLight, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Button(
                        onClick = { onFilterByFlyer(flyer) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text("Find Matching Candidates ($matchCount Match) →", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CandidatesTabScreen(
    padding: PaddingValues,
    candidates: List<Candidate>,
    selectedIds: Map<String, Boolean>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedDirectTrade: String,
    onSelectDirectTrade: (String) -> Unit,
    activeFlyerTrades: List<String>,
    activeFlyerSubTrade: String,
    onSelectFlyerSubTrade: (String) -> Unit,
    onToggleSelect: (String) -> Unit,
    onOpenAddCandidate: () -> Unit,
    onGoShortlist: () -> Unit
) {
    val context = LocalContext.current
    val allTrades = remember(candidates) {
        candidates.map { it.trade }.distinct().sorted()
    }

    val filtered = candidates.filter { c ->
        val matchesSearch = searchQuery.isBlank() ||
            c.name.contains(searchQuery, ignoreCase = true) ||
            c.trade.contains(searchQuery, ignoreCase = true) ||
            c.passport.contains(searchQuery, ignoreCase = true) ||
            c.phone.contains(searchQuery)

        val matchesTrade = when {
            selectedDirectTrade == "FLYER_MATCH" && activeFlyerTrades.isNotEmpty() -> {
                if (activeFlyerSubTrade != "ALL") {
                    c.trade.contains(activeFlyerSubTrade, ignoreCase = true) ||
                        activeFlyerSubTrade.contains(c.trade, ignoreCase = true)
                } else {
                    activeFlyerTrades.any { ft ->
                        c.trade.contains(ft, ignoreCase = true) || ft.contains(c.trade, ignoreCase = true)
                    }
                }
            }
            selectedDirectTrade != "ALL" -> c.trade.equals(selectedDirectTrade, ignoreCase = true)
            else -> true
        }
        matchesSearch && matchesTrade
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onOpenAddCandidate,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Candidate", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Button(
                onClick = onGoShortlist,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Shortlist & Share →", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search Name, Trade, Passport, Phone...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Horizontal Trade Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selectedDirectTrade == "FLYER_MATCH" && activeFlyerTrades.isNotEmpty()) {
                FilterChip(
                    selected = activeFlyerSubTrade == "ALL",
                    onClick = { onSelectFlyerSubTrade("ALL") },
                    label = { Text("All Flyer Trades", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                activeFlyerTrades.forEach { ft ->
                    FilterChip(
                        selected = activeFlyerSubTrade.equals(ft, ignoreCase = true),
                        onClick = { onSelectFlyerSubTrade(ft) },
                        label = { Text(ft, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            } else {
                FilterChip(
                    selected = selectedDirectTrade == "ALL",
                    onClick = { onSelectDirectTrade("ALL") },
                    label = { Text("All (${candidates.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                allTrades.forEach { trade ->
                    FilterChip(
                        selected = selectedDirectTrade.equals(trade, ignoreCase = true),
                        onClick = { onSelectDirectTrade(trade) },
                        label = { Text(trade, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        Text(
            text = "${filtered.size} Matching Candidates",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { cand ->
                val isChecked = selectedIds[cand.id] ?: false
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) GoldLight.copy(alpha = 0.16f) else Color.White
                    ),
                    border = BorderStroke(1.dp, if (isChecked) GoldAccent else Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggleSelect(cand.id) },
                            colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cand.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = NavyPrimary)
                            Text(
                                "${cand.trade} • ${cand.expType} (${cand.expYears})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF334155)
                            )
                            Text(
                                "PP: ${cand.passport} (${cand.ecnr}) • Mob: ${cand.phone}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        IconButton(
                            onClick = {
                                val clean = cand.phone.filter { it.isDigit() }
                                val waNum = if (clean.length == 10) "91$clean" else clean
                                val msg = URLEncoder.encode(
                                    "Namaste ${cand.name},\n*एलीट ट्रैवल झुंझुनू (सपनों को नई उड़ान)* se aapke *${cand.trade}* trade ke liye urgent job requirement hai.\nसंपर्क करें: *9460276124*",
                                    "UTF-8"
                                )
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNum?text=$msg"))
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "WhatsApp", tint = EmeraldWa)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortlistTabScreen(
    padding: PaddingValues,
    candidates: List<Candidate>,
    selectedIds: Map<String, Boolean>,
    reqHeader: String,
    onReqHeaderChange: (String) -> Unit,
    onClearSelection: () -> Unit
) {
    val context = LocalContext.current
    val selectedList = candidates.filter { selectedIds[it.id] == true }

    val summaryText = remember(selectedList, reqHeader) {
        if (selectedList.isEmpty()) {
            "Koi candidate select nahi kiya gaya hai."
        } else {
            buildString {
                appendLine("*$reqHeader*")
                appendLine("Total Selected: *${selectedList.size}*")
                appendLine("--------------------------------")
                selectedList.forEachIndexed { idx, c ->
                    appendLine("${idx + 1}. *${c.name}* - ${c.trade} (${c.expYears})")
                    appendLine("   PP: ${c.passport} | Mob: ${c.phone}")
                }
                appendLine("--------------------------------")
                appendLine("*एलीट ट्रैवल झुंझुनू • सपनों को नई उड़ान*")
                appendLine("अधिक जानकारी और आवेदन के लिए संपर्क करें: *9460276124*")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Shortlist & Share (${selectedList.size})", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = NavyPrimary)

        OutlinedTextField(
            value = reqHeader,
            onValueChange = onReqHeaderChange,
            label = { Text("Requirement Header") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Shortlist", summaryText))
                    Toast.makeText(context, "List Copied!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val encoded = URLEncoder.encode(summaryText, "UTF-8")
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldWa, contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onClearSelection,
                modifier = Modifier.weight(0.8f)
            ) {
                Text("Clear", fontSize = 12.sp, color = Color.Red)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = summaryText,
                fontSize = 12.sp,
                color = NavyPrimary,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}