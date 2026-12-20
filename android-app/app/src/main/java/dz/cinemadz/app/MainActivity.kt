package dz.cinemadz.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import android.text.Editable
import android.text.TextWatcher

data class CinemaTitle(val name: String, val type: String, val year: String, val description: String, val seasons: Int = 0, val episodeCounts: List<Int> = emptyList())

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 10, 16)
    private val surface = Color.rgb(19, 23, 34)
    private val surface2 = Color.rgb(27, 33, 47)
    private val gold = Color.rgb(239, 185, 91)
    private val white = Color.rgb(247, 248, 251)
    private val muted = Color.rgb(151, 161, 180)
    private lateinit var body: LinearLayout
    private lateinit var nav: LinearLayout
    private var tab = "الرئيسية"
    private val favorites = mutableSetOf<String>()
    private var egyBestEpisodes: Map<Int, List<Int>> = emptyMap()
    private var egyBestEpisodePageUrls: Map<String, String> = emptyMap()

    private fun isEgyBestPage(url: String): Boolean {
        return try {
            val host = Uri.parse(url).host?.lowercase()?.removePrefix("www.") ?: return false
            (host == "egybest.co.in" || host.endsWith(".egybest.co.in")) &&
                (Uri.parse(url).scheme == "https" || Uri.parse(url).scheme == "http")
        } catch (_: Exception) { false }
    }

    private fun saveEpisodePageUrls(urls: Map<String, String>) {
        egyBestEpisodePageUrls = urls
        val json = JSONObject()
        urls.forEach { (key, value) -> json.put(key, value) }
        getSharedPreferences("cinema_catalog", MODE_PRIVATE).edit()
            .putString("egybest_episode_pages", json.toString()).apply()
    }

    private fun restoreEpisodePageUrls() {
        val raw = getSharedPreferences("cinema_catalog", MODE_PRIVATE)
            .getString("egybest_episode_pages", "{}") ?: "{}"
        egyBestEpisodePageUrls = try {
            val json = JSONObject(raw)
            json.keys().asSequence().mapNotNull { key ->
                val value = json.optString(key)
                if (isEgyBestPage(value)) key to value else null
            }.toMap()
        } catch (_: Exception) { emptyMap() }
    }

    private val films = listOf(
        CinemaTitle("Big Buck Bunny", "فيلم مفتوح الحقوق", "2008", "مغامرة رسوم متحركة من Blender Foundation"),
        CinemaTitle("Sintel", "فيلم مفتوح الحقوق", "2010", "رحلة خيالية مؤثرة من Blender Foundation"),
        CinemaTitle("Tears of Steel", "فيلم مفتوح الحقوق", "2012", "خيال علمي من Blender Foundation")
    )
    private val shows = listOf(
        CinemaTitle("Vikings", "مسلسل كامل", "2013–2020", "الملحمة التاريخية الكاملة: 6 مواسم و89 حلقة.", 6, listOf(9, 10, 10, 20, 20, 20)),
        CinemaTitle("Game of Thrones", "مسلسل", "2011", "صراع الممالك والعرش الحديدي", 8),
        CinemaTitle("The 100", "مسلسل", "2014", "النجاة بعد نهاية العالم", 7),
        CinemaTitle("Breaking Bad", "مسلسل", "2008", "دراما الجريمة والتحولات", 5),
        CinemaTitle("Prison Break", "مسلسل", "2005", "خطة هروب مليئة بالتشويق", 5),
        CinemaTitle("Peaky Blinders", "مسلسل", "2013", "عالم العصابات في برمنغهام", 6),
        CinemaTitle("The Walking Dead", "مسلسل", "2010", "البقاء في عالم مليء بالمخاطر", 11),
        CinemaTitle("Dark", "مسلسل", "2017", "غموض وأسرار عبر الزمن", 3),
        CinemaTitle("Stranger Things", "مسلسل", "2016", "أسرار خارقة في بلدة صغيرة", 5),
        CinemaTitle("House of the Dragon", "مسلسل", "2022", "حكاية آل تارغاريان", 2),
        CinemaTitle("Sherlock", "مسلسل", "2010", "تحقيقات وذكاء استثنائي", 4),
        CinemaTitle("Lost", "مسلسل", "2004", "لغز جزيرة مجهولة", 6),
        CinemaTitle("The Sopranos", "مسلسل", "1999", "دراما الجريمة والعائلة", 6),
        CinemaTitle("Money Heist", "مسلسل", "2017", "أكبر عملية سرقة", 5),
        CinemaTitle("Squid Game", "مسلسل", "2021", "لعبة بقاء قاسية", 2),
        CinemaTitle("The Witcher", "مسلسل", "2019", "فانتازيا ووحوش وسحر", 4),
        CinemaTitle("Better Call Saul", "مسلسل", "2015", "دراما المحاماة والجريمة", 6),
        CinemaTitle("Vikings: Valhalla", "مسلسل", "2022", "ملحمة تاريخية جديدة", 3),
        CinemaTitle("Chernobyl", "مسلسل قصير", "2019", "دراما تاريخية", 1)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        restoreEpisodePageUrls()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(15), dp(20), dp(12))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(TextView(this).apply {
            text = "CINEMA DZ"; textSize = 23f; letterSpacing = .13f
            setTextColor(gold); typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        })
        brand.addView(TextView(this).apply { text = "سينما العالم في مكان واحد"; textSize = 11f; setTextColor(muted) })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "DZ"; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; setTextColor(bg)
            gravity = Gravity.CENTER; background = shape(gold, 14); 
        }, LinearLayout.LayoutParams(dp(42), dp(38)))
        root.addView(header)

        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(22))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        nav = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(7), dp(8), dp(7))
            background = shape(surface, 22)
        }
        val navWrap = FrameLayout(this).apply {
            setPadding(dp(12), dp(7), dp(12), dp(8))
            setBackgroundColor(bg)
        }
        listOf("الرئيسية", "بحث", "المفضلة").forEach { label ->
            val b = TextView(this).apply {
                text = label; gravity = Gravity.CENTER; textSize = 12f
                setTextColor(if (label == tab) bg else muted)
                typeface = Typeface.DEFAULT_BOLD
                background = if (label == tab) shape(gold, 16) else shape(Color.TRANSPARENT, 16)
                setOnClickListener { selectTab(label) }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, dp(44), 1f))
        }
        navWrap.addView(nav, FrameLayout.LayoutParams(-1, -2))
        root.addView(navWrap)
        setContentView(root)
        home()
    }

    private fun selectTab(label: String) {
        tab = label
        when (label) { "الرئيسية" -> home(); "بحث" -> search(); else -> favoritesScreen() }
        for (i in 0 until nav.childCount) {
            val v = nav.getChildAt(i) as TextView
            val selected = v.text == tab
            v.setTextColor(if (selected) bg else muted)
            v.background = shape(if (selected) gold else Color.TRANSPARENT, 16)
        }
    }

    private fun shape(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun gradient(c1: Int, c2: Int, radius: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply {
            cornerRadius = dp(radius).toFloat()
        }

    private fun label(text: String, size: Float = 14f, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun heading(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(22), 0, dp(12)) }
        row.addView(label(text, 18f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        if (action != null) row.addView(label(action, 12f, gold, true).apply {
            setPadding(dp(8), dp(6), 0, dp(6)); setOnClickListener { onAction?.invoke() }
        })
        body.addView(row)
    }

    private fun hero() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(19), dp(20), dp(18))
            background = gradient(Color.rgb(73, 48, 28), Color.rgb(28, 31, 44), 24)
        }
        box.addView(label("وجهتك لعالم الترفيه", 12f, gold, true))
        box.addView(label("أفلام ومسلسلات\nتستحق المشاهدة", 25f, white, true).apply {
            setPadding(0, dp(12), 0, dp(7))
        })
        box.addView(label("اكتشف عناوين عالمية، واحفظ أعمالك المفضلة في مكتبة واحدة.", 12f, Color.rgb(218, 218, 222)))
        val btn = TextView(this).apply {
            text = "استكشف المكتبة  ›"; gravity = Gravity.CENTER; textSize = 13f
            typeface = Typeface.DEFAULT_BOLD; setTextColor(bg); background = shape(gold, 14)
            setPadding(dp(17), dp(11), dp(17), dp(11)); setOnClickListener { search() }
        }
        box.addView(btn, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(17) })
        body.addView(box)
    }

    private fun home() {
        body.removeAllViews()
        hero()
        heading("أفلام مفتوحة الحقوق", "عرض الكل") { search(" ") }
        films.forEach { posterCard(it) }
        heading("مسلسلات عالمية", "كل المسلسلات") { search("") }
        shows.forEach { posterCard(it) }
        message("ملاحظة: تفاصيل الأعمال ظاهرة في الكتالوج، لكن تشغيل الحلقات يحتاج إلى مصادر مشاهدة مرخّصة.")
    }

    private fun search(initial: String = "") {
        body.removeAllViews()
        heading("ابحث واكتشف")
        val input = EditText(this).apply {
            hint = "اكتب اسم فيلم أو مسلسل"; setSingleLine(); textSize = 14f
            setTextColor(white); setHintTextColor(muted); setPadding(dp(15), 0, dp(15), 0)
            background = shape(surface2, 16)
        }
        body.addView(input, LinearLayout.LayoutParams(-1, dp(52)))
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(results)
        fun filter(q: String) {
            results.removeAllViews()
            val found = (films + shows).filter { it.name.contains(q, true) }
            if (found.isEmpty()) results.addView(label("لا توجد نتائج مطابقة.", 13f, muted).apply { setPadding(0, dp(20), 0, 0) })
            found.forEach { posterCard(it, results) }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { filter(s.toString()) }
            override fun afterTextChanged(s: Editable?) {}
        })
        input.setText(initial)
        input.setSelection(input.text.length)
        filter(initial)
    }

    private fun favoritesScreen() {
        body.removeAllViews()
        heading("قائمة المفضلة")
        val saved = (films + shows).filter { favorites.contains(it.name) }
        if (saved.isEmpty()) message("لم تحفظ أي عمل بعد. اضغط ☆ على العمل لإضافته إلى قائمتك.")
        saved.forEach { posterCard(it) }
    }

    private fun posterCard(item: CinemaTitle, parent: LinearLayout = body) {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(11), dp(11), dp(11), dp(11)); background = shape(surface, 19)
        }
        val art = FrameLayout(this).apply {
            background = gradient(
                if (item.seasons > 0) Color.rgb(76, 57, 43) else Color.rgb(34, 57, 76),
                Color.rgb(19, 23, 35), 14
            )
        }
        val initials = item.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString("")
        art.addView(label(initials.uppercase(), 23f, gold, true).apply { gravity = Gravity.CENTER })
        outer.addView(art, LinearLayout.LayoutParams(dp(82), dp(106)))
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(5), 0) }
        info.addView(label(item.name, 15f, white, true))
        info.addView(label(item.type + "  •  " + item.year, 10f, gold).apply { setPadding(0, dp(6), 0, dp(6)) })
        info.addView(label(item.description, 11f, muted))
        info.addView(label(if (item.seasons > 0) item.seasons.toString() + " مواسم" else "فيلم", 10f, muted).apply { setPadding(0, dp(7), 0, 0) })
        outer.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
        val actions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        actions.addView(TextView(this).apply {
            text = if (favorites.contains(item.name)) "★" else "☆"; textSize = 22f
            gravity = Gravity.CENTER; setTextColor(gold); setPadding(dp(5), dp(3), dp(5), dp(8))
            setOnClickListener {
                if (!favorites.add(item.name)) favorites.remove(item.name)
                text = if (favorites.contains(item.name)) "★" else "☆"
            }
        })
        actions.addView(TextView(this).apply {
            text = "›"; textSize = 23f; gravity = Gravity.CENTER; setTextColor(white)
            setOnClickListener { details(item) }
        })
        outer.addView(actions, LinearLayout.LayoutParams(dp(28), -2))
        val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        parent.addView(outer, lp)
        outer.setOnClickListener { details(item) }
    }

    private fun details(item: CinemaTitle) {
        body.removeAllViews()
        val back = label("‹  رجوع", 13f, gold, true).apply {
            setPadding(0, dp(8), 0, dp(16)); setOnClickListener { home() }
        }
        body.addView(back)
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(20), dp(34), dp(20), dp(34))
            background = gradient(Color.rgb(78, 52, 31), Color.rgb(24, 29, 43), 22)
        }
        banner.addView(label(item.name, 24f, white, true))
        banner.addView(label(item.type + "  •  " + item.year, 12f, gold).apply { setPadding(0, dp(9), 0, 0) })
        body.addView(banner)
        heading("عن العمل")
        message(item.description)
        if (item.name == "Vikings") {
            message("حدّث بيانات المواسم والحلقات من صفحة الكتالوج. تُقرأ العناوين والأرقام فقط، دون استخراج روابط المشاهدة.")
            body.addView(TextView(this).apply {
                text = "تحديث قائمة الحلقات من EgyBest"
                gravity = Gravity.CENTER; textSize = 13f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(bg); background = shape(gold, 15)
                setPadding(dp(16), dp(13), dp(16), dp(13))
                setOnClickListener { refreshEgyBestCatalog(item) }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        }
        if (item.seasons > 0) {
            heading("المواسم")
            val episodes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            for (s in 1..item.seasons) {
                val season = TextView(this).apply {
                    val count = egyBestEpisodes[s]?.size ?: item.episodeCounts.getOrNull(s - 1) ?: 10
                    text = "الموسم  $s  •  $count حلقة     +"; textSize = 14f; setTextColor(white)
                    setPadding(dp(15), dp(15), dp(15), dp(15)); background = shape(surface, 14)
                    setOnClickListener {
                        episodes.removeAllViews()
                        headingIn(episodes, "حلقات الموسم $s")
                        val episodeNumbers = egyBestEpisodes[s] ?: (1..(item.episodeCounts.getOrNull(s - 1) ?: 10)).toList()
                        val episodeTotal = episodeNumbers.size
                        episodeNumbers.forEach { e -> episodes.addView(TextView(this@MainActivity).apply {
                            text = "▶   الحلقة $e من $episodeTotal"; textSize = 13f; setTextColor(muted)
                            setPadding(dp(15), dp(13), dp(15), dp(13))
                            setOnClickListener { episodeSourcesDialog(item, s, e) }
                        }) }
                    }
                }
                body.addView(season, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
            }
            body.addView(episodes)
        } else {
            message("هذا العنوان مدرج في الكتالوج. لم تتم إضافة رابط مشاهدة مباشر مرخّص بعد.")
            body.addView(TextView(this).apply {
                text = "مشاهدة داخل التطبيق"; gravity = Gravity.CENTER; textSize = 14f
                typeface = Typeface.DEFAULT_BOLD; setTextColor(bg); background = shape(gold, 15)
                setPadding(dp(16), dp(14), dp(16), dp(14))
                setOnClickListener { Toast.makeText(this@MainActivity, "أضف مصدر فيديو مرخّص لتفعيل المشاهدة.", Toast.LENGTH_LONG).show() }
            })
        }
    }


    // Adapted metadata-only parsing patterns from ramailo1/arprov EgyBestProvider (MIT).
    // This method intentionally does not inspect server lists, iframes, player scripts or media URLs.
    private fun refreshEgyBestCatalog(item: CinemaTitle) {
        val progress = AlertDialog.Builder(this)
            .setTitle("تحديث الكتالوج")
            .setMessage("جارٍ قراءة بيانات المواسم والحلقات فقط...")
            .setNegativeButton("إخفاء", null).create()
        progress.show()
        Thread {
            try {
                val baseUrl = "https://www.egybest.co.in/titles/1351/hd-mtrjm-vikings-2013-mslsl"
                val client = org.jsoup.Jsoup.newSession()
                    .userAgent("Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
                    .timeout(15000)
                val doc = client.newRequest(baseUrl).get()
                val seasonLinks = linkedMapOf<Int, String>()
                val seasonSelector = "a:contains(الموسم), a:contains(Season), .season-tab a, [href*=season], [href*=الموسم], [href*=mawsim]"
                for (a in doc.select(seasonSelector)) {
                    val href = a.absUrl("href")
                    if (href.isBlank() || !isEgyBestPage(href)) continue
                    val decoded = try { java.net.URLDecoder.decode(href, "UTF-8") } catch (_: Exception) { href }
                    if (decoded.contains("الحلقة") || decoded.contains("episode", true)) continue
                    val seasonNumber = Regex("(?:الموسم|season)[ ._-]*(\\d+)", RegexOption.IGNORE_CASE)
                        .find(a.text() + " " + decoded)?.groupValues?.get(1)?.toIntOrNull()
                        ?: Regex("(?:season|mawsim)[-_]?(\\d+)", RegexOption.IGNORE_CASE)
                            .find(decoded)?.groupValues?.get(1)?.toIntOrNull()
                    if (seasonNumber != null && seasonNumber in 1..20) seasonLinks[seasonNumber] = href
                }

                val targets = if (seasonLinks.isEmpty()) mapOf(1 to baseUrl) else seasonLinks.toSortedMap()
                val episodesBySeason = linkedMapOf<Int, List<Int>>()
                val episodePageUrls = linkedMapOf<String, String>()
                val episodePattern = Regex("(?:الحلقة|episode|ep)[\\s._-]*(\\d+)", RegexOption.IGNORE_CASE)
                for ((seasonNumber, seasonUrl) in targets) {
                    val seasonDoc = if (seasonUrl == baseUrl) doc else client.newRequest(seasonUrl).get()
                    val episodeLinks = seasonDoc.select(".all-episodes a").ifEmpty {
                        val titleWords = seasonDoc.selectFirst(".postTitle h1, h1.title, h1")
                            ?.text()?.lowercase()?.split(Regex("\\W+"))?.filter { it.length >= 3 }.orEmpty()
                        seasonDoc.select(".movies_small .postBlock a, .episodes a, .season-episodes a, m a")
                            .filter { a ->
                                val href = a.attr("href").lowercase()
                                val label = a.text().lowercase()
                                (label.contains("الحلقة") || label.contains("episode") || href.contains("الحلقة") || href.contains("episode") || href.contains("ep-")) &&
                                    (titleWords.isEmpty() || titleWords.any { it in href || it in label })
                            }
                    }
                    val numberedEpisodeLinks = episodeLinks.mapNotNull { a ->
                        val href = try { java.net.URLDecoder.decode(a.attr("href"), "UTF-8") } catch (_: Exception) { a.attr("href") }
                        val number = episodePattern.find(a.text() + " " + href)?.groupValues?.get(1)?.toIntOrNull()
                            ?: Regex("-(\\d+)-").findAll(href).lastOrNull()?.groupValues?.get(1)?.toIntOrNull()
                        val pageUrl = a.absUrl("href")
                        if (number in 1..100 && isEgyBestPage(pageUrl)) number!! to pageUrl else null
                    }.distinctBy { it.first }
                    val episodeNumbers = numberedEpisodeLinks.map { it.first }.distinct().sorted()
                    numberedEpisodeLinks.forEach { (number, pageUrl) -> episodePageUrls["$seasonNumber:$number"] = pageUrl }
                    if (episodeNumbers.isNotEmpty()) episodesBySeason[seasonNumber] = episodeNumbers
                }

                runOnUiThread {
                    progress.dismiss()
                    if (episodesBySeason.isEmpty()) {
                        AlertDialog.Builder(this).setTitle("لم تُعثر على بيانات حلقات")
                            .setMessage("لم تعرض الصفحة روابط مواسم وحلقات قابلة للقراءة وفق بنية المزوّد. لم يتم استخراج أي رابط تشغيل.")
                            .setPositiveButton("حسنًا", null).show()
                    } else {
                        egyBestEpisodes = episodesBySeason
                        saveEpisodePageUrls(episodePageUrls)
                        val summary = episodesBySeason.toSortedMap().entries.joinToString("\n") { "الموسم " + it.key + ": " + it.value.size + " حلقة (الأرقام: " + it.value.joinToString(", ") + ")" }
                        AlertDialog.Builder(this).setTitle("تم تحديث بيانات الكتالوج")
                            .setMessage(summary + "\n\nتم استخدام منطق قراءة الكتالوج من arprov بعد تكييفه. التشغيل يحتاج مصدراً مباشراً مصرحاً به.")
                            .setPositiveButton("عرض المواسم") { _, _ -> details(item) }.show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progress.dismiss()
                    AlertDialog.Builder(this).setTitle("تعذر تحديث الكتالوج")
                        .setMessage("تعذر الاتصال أو تغيّرت بنية الموقع/نطاقه. " + (e.message ?: "خطأ اتصال"))
                        .setPositiveButton("حسنًا", null).show()
                }
            }
        }.start()
    }

    private fun sourceKey(item: CinemaTitle, season: Int, episode: Int): String =
        item.name + "_s" + season + "_e" + episode

    private fun episodeSourcesDialog(item: CinemaTitle, season: Int, episode: Int) {
        val prefs = getSharedPreferences("cinema_sources", MODE_PRIVATE)
        val key = sourceKey(item, season, episode)
        val array = try { JSONArray(prefs.getString(key, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        if (array.length() == 0) {
            content.addView(label("لا توجد سيرفرات مضافة لهذه الحلقة بعد.", 13f, muted))
        } else {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val serverName = obj.optString("name", "سيرفر " + (i + 1))
                val link = obj.optString("url", "")
                content.addView(TextView(this).apply {
                    text = "▶  " + serverName
                    textSize = 14f
                    setTextColor(gold)
                    setPadding(dp(12), dp(13), dp(12), dp(13))
                    setOnClickListener {
                        startActivity(Intent(this@MainActivity, PlayerActivity::class.java)
                            .putExtra("url", link)
                            .putExtra("title", item.name + " - الموسم " + season + " - الحلقة " + episode))
                    }
                })
            }
        }
        AlertDialog.Builder(this)
            .setTitle("الموسم " + season + " • الحلقة " + episode)
            .setView(content)
            .setPositiveButton("إضافة سيرفر") { _, _ ->
                authenticateAdmin { addEpisodeServer(item, season, episode) }
            }
            .setNeutralButton("فحص المصادر المباشرة") { _, _ ->
                val episodePage = egyBestEpisodePageUrls["$season:$episode"]
                if (episodePage.isNullOrBlank()) {
                    AlertDialog.Builder(this)
                        .setTitle("يلزم تحديث روابط الحلقات")
                        .setMessage("قائمة الحلقات المعروضة قد تكون أرقاماً افتراضية. سنحدّث الكتالوج الآن للحصول على رابط صفحة الحلقة، ثم اختر الحلقة وافحصها مجدداً.")
                        .setPositiveButton("تحديث الكتالوج") { _, _ -> refreshEgyBestCatalog(item) }
                        .setNegativeButton("إلغاء", null).show()
                } else {
                    discoverPublishedDirectSources(item, season, episode, episodePage)
                }
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    // Only accepts directly published media URLs found in ordinary page links.
    // It does not inspect iframes, scripts, player configs, tokens, or protected hosts.
    private fun discoverPublishedDirectSources(item: CinemaTitle, season: Int, episode: Int, episodePage: String) {
        val progress = AlertDialog.Builder(this).setTitle("فحص المصادر")
            .setMessage("جارٍ البحث عن روابط فيديو مباشرة منشورة في صفحة الحلقة...")
            .setNegativeButton("إخفاء", null).create()
        progress.show()
        Thread {
            try {
                val doc = org.jsoup.Jsoup.connect(episodePage)
                    .userAgent("Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
                    .timeout(15000).get()
                val directLinks = doc.select("a[href]").mapNotNull { a ->
                    val link = a.absUrl("href")
                    val uri = Uri.parse(link)
                    val path = (uri.path ?: "").lowercase()
                    val directMedia = path.endsWith(".m3u8") || path.endsWith(".mp4") || path.endsWith(".mpd")
                    if (directMedia && (uri.scheme == "https" || uri.scheme == "http") && !uri.host.isNullOrBlank()) link else null
                }.distinct()
                runOnUiThread {
                    progress.dismiss()
                    if (directLinks.isEmpty()) {
                        AlertDialog.Builder(this).setTitle("لم يتم العثور على رابط مباشر")
                            .setMessage("لم تعرض صفحة الحلقة روابط MP4 أو HLS أو DASH مباشرة داخل روابط الصفحة العادية. لم يتم فحص المشغلات المضمنة أو تجاوز أي حماية. يمكنك إضافة مصدر مباشر تملك حق استخدامه.")
                            .setPositiveButton("حسنًا", null).show()
                    } else {
                        val prefs = getSharedPreferences("cinema_sources", MODE_PRIVATE)
                        val key = sourceKey(item, season, episode)
                        val array = try { JSONArray(prefs.getString(key, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
                        directLinks.forEachIndexed { index, link ->
                            if ((0 until array.length()).none { i -> array.optJSONObject(i)?.optString("url") == link }) {
                                array.put(JSONObject().put("name", "مصدر مباشر " + (index + 1)).put("url", link))
                            }
                        }
                        prefs.edit().putString(key, array.toString()).apply()
                        AlertDialog.Builder(this).setTitle("تم العثور على مصادر مباشرة")
                            .setMessage("أضيفت " + directLinks.size + " روابط مباشرة إلى قائمة الحلقة.")
                            .setPositiveButton("عرض المصادر") { _, _ -> episodeSourcesDialog(item, season, episode) }.show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progress.dismiss()
                    AlertDialog.Builder(this).setTitle("تعذر فحص صفحة الحلقة")
                        .setMessage(e.message ?: "خطأ اتصال")
                        .setPositiveButton("حسنًا", null).show()
                }
            }
        }.start()
    }

    private fun authenticateAdmin(onAuthorized: () -> Unit) {
        val prefs = getSharedPreferences("cinema_sources", MODE_PRIVATE)
        val storedPin = prefs.getString("admin_pin", null)
        val field = EditText(this).apply {
            hint = if (storedPin == null) "أنشئ رمز إدارة من 4 أرقام أو أكثر" else "أدخل رمز الإدارة"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle(if (storedPin == null) "إعداد لوحة الإدارة" else "دخول الإدارة")
            .setMessage(if (storedPin == null) "الرمز يُحفظ على هذا الهاتف فقط." else "أدخل رمزك السري للمتابعة.")
            .setView(field)
            .setPositiveButton(if (storedPin == null) "حفظ الرمز" else "دخول") { _, _ ->
                val pin = field.text.toString()
                if (pin.length < 4) {
                    Toast.makeText(this, "الرمز يجب أن يتكون من 4 أرقام على الأقل.", Toast.LENGTH_LONG).show()
                } else if (storedPin == null) {
                    prefs.edit().putString("admin_pin", pin).apply()
                    onAuthorized()
                } else if (pin == storedPin) {
                    onAuthorized()
                } else {
                    Toast.makeText(this, "رمز الإدارة غير صحيح.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun addEpisodeServer(item: CinemaTitle, season: Int, episode: Int) {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val name = EditText(this).apply { hint = "اسم السيرفر (مثلاً Server 1)" }
        val url = EditText(this).apply {
            hint = "رابط الفيديو المباشر (https://...)"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_URI
        }
        fields.addView(name)
        fields.addView(url)
        AlertDialog.Builder(this)
            .setTitle("إضافة مصدر للحلقة")
            .setView(fields)
            .setPositiveButton("حفظ") { _, _ ->
                val link = url.text.toString().trim()
                val parsed = Uri.parse(link)
                if ((parsed.scheme != "https" && parsed.scheme != "http") || parsed.host.isNullOrBlank()) {
                    Toast.makeText(this, "أدخل رابط HTTP أو HTTPS صالحًا.", Toast.LENGTH_LONG).show()
                } else {
                    val prefs = getSharedPreferences("cinema_sources", MODE_PRIVATE)
                    val key = sourceKey(item, season, episode)
                    val array = try { JSONArray(prefs.getString(key, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
                    val serverName = name.text.toString().ifBlank { "سيرفر " + (array.length() + 1) }
                    array.put(JSONObject().put("name", serverName).put("url", link))
                    prefs.edit().putString(key, array.toString()).apply()
                    Toast.makeText(this, "تم حفظ السيرفر على هذا الهاتف.", Toast.LENGTH_LONG).show()
                    episodeSourcesDialog(item, season, episode)
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun headingIn(parent: LinearLayout, text: String) {
        parent.addView(label(text, 16f, gold, true).apply { setPadding(0, dp(12), 0, dp(8)) })
    }

    private fun message(text: String) {
        body.addView(label(text, 12f, muted).apply { setPadding(0, dp(8), 0, dp(15)) })
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
