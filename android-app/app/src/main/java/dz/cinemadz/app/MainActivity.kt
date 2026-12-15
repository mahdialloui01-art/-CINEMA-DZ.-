package dz.cinemadz.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

data class CinemaTitle(val name: String, val type: String, val year: String, val description: String, val seasons: Int = 0)

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 11, 18)
    private val panel = Color.rgb(20, 27, 40)
    private val gold = Color.rgb(232, 182, 90)
    private val muted = Color.rgb(160, 170, 188)
    private lateinit var body: LinearLayout
    private var tab = "الرئيسية"
    private val favorites = mutableSetOf<String>()
    private val films = listOf(
        CinemaTitle("Big Buck Bunny", "فيلم مفتوح الحقوق", "2008", "رسوم متحركة من Blender Foundation"),
        CinemaTitle("Sintel", "فيلم مفتوح الحقوق", "2010", "مغامرة خيالية من Blender Foundation"),
        CinemaTitle("Tears of Steel", "فيلم مفتوح الحقوق", "2012", "خيال علمي من Blender Foundation")
    )
    private val shows = listOf(
        CinemaTitle("Vikings", "مسلسل", "2013", "ملحمة تاريخية", 6),
        CinemaTitle("Game of Thrones", "مسلسل", "2011", "فانتازيا وصراع على العرش", 8),
        CinemaTitle("The 100", "مسلسل", "2014", "خيال علمي وبقاء", 7),
        CinemaTitle("Breaking Bad", "مسلسل", "2008", "دراما وجريمة", 5),
        CinemaTitle("Prison Break", "مسلسل", "2005", "إثارة وتشويق", 5),
        CinemaTitle("Peaky Blinders", "مسلسل", "2013", "دراما عصابات", 6),
        CinemaTitle("The Walking Dead", "مسلسل", "2010", "رعب وبقاء", 11),
        CinemaTitle("Dark", "مسلسل", "2017", "غموض وخيال علمي", 3),
        CinemaTitle("Stranger Things", "مسلسل", "2016", "خيال علمي", 5),
        CinemaTitle("House of the Dragon", "مسلسل", "2022", "من عالم ويستروس", 2),
        CinemaTitle("Sherlock", "مسلسل", "2010", "تحقيقات وجريمة", 4),
        CinemaTitle("Lost", "مسلسل", "2004", "غموض ومغامرة", 6),
        CinemaTitle("The Sopranos", "مسلسل", "1999", "دراما الجريمة", 6),
        CinemaTitle("Money Heist", "مسلسل", "2017", "سرقة وإثارة", 5),
        CinemaTitle("Squid Game", "مسلسل", "2021", "دراما وتشويق", 2),
        CinemaTitle("The Witcher", "مسلسل", "2019", "فانتازيا ومغامرة", 4),
        CinemaTitle("Better Call Saul", "مسلسل", "2015", "دراما قانونية", 6),
        CinemaTitle("Vikings: Valhalla", "مسلسل", "2022", "دراما تاريخية", 3),
        CinemaTitle("Chernobyl", "مسلسل قصير", "2019", "دراما تاريخية", 1)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(18), dp(20), dp(14)) }
        header.addView(TextView(this).apply {
            text = "CINEMA DZ"
            textSize = 25f
            letterSpacing = .12f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
        })
        header.addView(TextView(this).apply { text = "عالم الأفلام والمسلسلات بين يديك"; textSize = 12f; setTextColor(muted) })
        root.addView(header)
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(8), dp(18), dp(18)) }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { gravity = Gravity.CENTER; setBackgroundColor(panel) }
        listOf("الرئيسية", "بحث", "المفضلة").forEach { label ->
            val b = Button(this).apply {
                text = label; isAllCaps = false; setTextColor(if (label == tab) gold else Color.WHITE)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    tab = label
                    when (label) {
                        "الرئيسية" -> home()
                        "بحث" -> search()
                        else -> favoritesScreen()
                    }
                    for (i in 0 until nav.childCount) {
                        val x = nav.getChildAt(i) as Button
                        x.setTextColor(if (x.text == tab) gold else Color.WHITE)
                    }
                }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, dp(50), 1f))
        }
        root.addView(nav)
        setContentView(root)
        home()
    }

    private fun title(text: String) {
        body.addView(TextView(this).apply {
            this.text = text; textSize = 20f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(14), 0, dp(12))
        })
    }

    private fun home() {
        body.removeAllViews()
        title("اكتشف CINEMA DZ")
        val input = EditText(this).apply {
            hint = "ابحث عن فيلم أو مسلسل"; setSingleLine(); setTextColor(Color.WHITE)
            setHintTextColor(muted); setPadding(dp(14), 0, dp(14), 0); setBackgroundColor(panel)
            setOnEditorActionListener { _, _, _ -> search(text.toString()); true }
        }
        body.addView(input, LinearLayout.LayoutParams(-1, dp(50)))
        title("أفلام مفتوحة الحقوق")
        films.forEach { card(it) }
        title("مسلسلات عالمية")
        shows.forEach { card(it) }
    }

    private fun search(initial: String = "") {
        body.removeAllViews()
        title("البحث")
        val input = EditText(this).apply {
            hint = "اكتب اسم العمل"; setSingleLine(); setTextColor(Color.WHITE)
            setHintTextColor(muted); setPadding(dp(14), 0, dp(14), 0); setBackgroundColor(panel)
            setText(initial)
        }
        body.addView(input, LinearLayout.LayoutParams(-1, dp(50)))
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(results)
        fun filter(q: String) {
            results.removeAllViews()
            (films + shows).filter { it.name.contains(q, true) }.forEach { card(it, results) }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { filter(s.toString()) }
            override fun afterTextChanged(s: Editable?) {}
        })
        filter(initial)
    }

    private fun favoritesScreen() {
        body.removeAllViews()
        title("المفضلة")
        val saved = (films + shows).filter { favorites.contains(it.name) }
        if (saved.isEmpty()) message("قائمتك فارغة. اضغط ☆ لإضافة عمل.")
        saved.forEach { card(it) }
    }

    private fun card(item: CinemaTitle, parent: LinearLayout = body) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(13), dp(15), dp(12)); setBackgroundColor(panel)
        }
        box.addView(TextView(this).apply {
            text = item.name; textSize = 17f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(this).apply {
            text = item.type + "  •  " + item.year + if (item.seasons > 0) "  •  " + item.seasons + " مواسم" else ""
            textSize = 11f; setTextColor(gold); setPadding(0, dp(5), 0, dp(5))
        })
        box.addView(TextView(this).apply { text = item.description; textSize = 12f; setTextColor(muted) })
        val row = LinearLayout(this).apply { gravity = Gravity.END }
        row.addView(Button(this).apply {
            text = if (favorites.contains(item.name)) "★" else "☆"; isAllCaps = false; setTextColor(gold)
            setOnClickListener {
                if (!favorites.add(item.name)) favorites.remove(item.name)
                text = if (favorites.contains(item.name)) "★" else "☆"
            }
        })
        row.addView(Button(this).apply {
            text = if (item.seasons > 0) "المواسم والحلقات" else "التفاصيل"
            isAllCaps = false; setTextColor(gold); setOnClickListener { details(item) }
        })
        box.addView(row)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(10)
        parent.addView(box, lp)
    }

    private fun details(item: CinemaTitle) {
        body.removeAllViews()
        title(item.name)
        message(item.description)
        if (item.seasons > 0) {
            title("اختر الموسم")
            val episodes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            for (s in 1..item.seasons) {
                body.addView(Button(this).apply {
                    text = "الموسم " + s; isAllCaps = false; setTextColor(gold)
                    setOnClickListener {
                        episodes.removeAllViews()
                        episodes.addView(TextView(this@MainActivity).apply {
                            text = "حلقات الموسم " + s; textSize = 18f; setTextColor(gold)
                        })
                        for (e in 1..10) episodes.addView(Button(this@MainActivity).apply {
                            text = "الحلقة " + e; isAllCaps = false; setTextColor(Color.WHITE)
                            setOnClickListener {
                                Toast.makeText(this@MainActivity, "الحلقة غير متاحة حتى إضافة مصدر مرخّص.", Toast.LENGTH_LONG).show()
                            }
                        })
                    }
                })
            }
            body.addView(episodes)
        } else {
            message("هذا العنوان مدرج في الكتالوج. لم تتم إضافة رابط مشاهدة مباشر مرخّص بعد.")
            body.addView(Button(this).apply {
                text = "مشاهدة داخل التطبيق"; isAllCaps = false; setTextColor(Color.BLACK); setBackgroundColor(gold)
                setOnClickListener { Toast.makeText(this@MainActivity, "أضف مصدر فيديو مرخّص لتفعيل المشاهدة.", Toast.LENGTH_LONG).show() }
            })
        }
    }

    private fun message(text: String) {
        body.addView(TextView(this).apply { this.text = text; textSize = 13f; setTextColor(muted); setPadding(0, dp(5), 0, dp(12)) })
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
