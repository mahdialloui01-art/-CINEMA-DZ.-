package dz.cinemadz.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.view.Gravity

class WebViewActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private val allowedHost = "egybest.co.in"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "EgyBest • CINEMA DZ"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 10, 16))
        }
        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 10, 18, 10)
        }
        val back = TextView(this).apply {
            text = "‹  رجوع"
            textSize = 15f
            setTextColor(Color.rgb(239, 185, 91))
            setOnClickListener { if (webView.canGoBack()) webView.goBack() else finish() }
        }
        top.addView(back, LinearLayout.LayoutParams(0, -2, 1f))
        val reload = TextView(this).apply {
            text = "إعادة تحميل"
            textSize = 13f
            setTextColor(Color.WHITE)
            setOnClickListener { webView.reload() }
        }
        top.addView(reload)
        root.addView(top)
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progress.max = 100
        root.addView(progress, LinearLayout.LayoutParams(-1, 3))
        webView = WebView(this)
        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = false
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) android.view.View.GONE else android.view.View.VISIBLE
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return true
                val host = uri.host?.lowercase() ?: return true
                val sameSite = host == allowedHost || host.endsWith(".$allowedHost")
                val safeScheme = uri.scheme == "https" || uri.scheme == "http"
                if (sameSite && safeScheme) return false
                Toast.makeText(this@WebViewActivity, "تم حظر الانتقال إلى نطاق خارجي.", Toast.LENGTH_SHORT).show()
                return true
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    Toast.makeText(this@WebViewActivity, "تعذر تحميل الصفحة. تحقق من الاتصال وحاول مجدداً.", Toast.LENGTH_LONG).show()
                }
            }
        }
        val startUrl = intent.getStringExtra("url")
            ?: "https://www.egybest.co.in/titles/1351/hd-mtrjm-vikings-2013-mslsl"
        webView.loadUrl(startUrl)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
        super.onDestroy()
    }
}
