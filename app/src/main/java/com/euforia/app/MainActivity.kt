package com.euforia.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.euforia.app.data.firebase.EuforiaFirebaseManager
import com.euforia.app.data.model.EventInquiry
import com.euforia.app.data.model.SavedStudioPlan
import com.euforia.app.notifications.EuforiaNotificationHelper
import com.euforia.app.ui.components.EuforiaWordmark
import com.euforia.app.ui.components.StudioInitialLoader
import com.euforia.app.ui.components.StudioOfflineScreen
import com.euforia.app.ui.sheets.FirebaseWorkspaceSheet
import com.euforia.app.ui.sheets.NotificationsSheet
import com.euforia.app.ui.theme.EuforiaAccent
import com.euforia.app.ui.theme.EuforiaBg
import com.euforia.app.ui.theme.EuforiaBrand
import com.euforia.app.ui.theme.EuforiaBrandStrong
import com.euforia.app.ui.theme.EuforiaCard
import com.euforia.app.ui.theme.EuforiaFaint
import com.euforia.app.ui.theme.EuforiaLine
import com.euforia.app.ui.theme.EuforiaMuted
import com.euforia.app.ui.theme.EuforiaSurface
import com.euforia.app.ui.theme.EuforiaText
import com.euforia.app.ui.theme.EuforiaTheme
import org.json.JSONObject

private const val SITE_HOST = "euforia-website-mocha.vercel.app"
private val SITE_URL = BuildConfig.START_URL.trimEnd('/')

private data class NavTab(
    val label: String,
    val route: String,
    val icon: ImageVector
)

private val EUFORIA_TABS = listOf(
    NavTab("Home", "/", Icons.Rounded.Home),
    NavTab("Services", "/services", Icons.Rounded.DesignServices),
    NavTab("Works", "/portfolio", Icons.Rounded.WorkOutline),
    NavTab("Studio", "/studio", Icons.Rounded.AutoAwesome),
    NavTab("Contact", "/contact", Icons.Rounded.MailOutline)
)

class MainActivity : ComponentActivity() {
    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private lateinit var filePickerLauncher: ActivityResultLauncher<String>
    private lateinit var notificationPermissionLauncher: ActivityResultLauncher<String>
    private var activeWebView: WebView? = null
    private var pendingRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.rgb(7, 6, 12)
        window.navigationBarColor = android.graphics.Color.rgb(7, 6, 12)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        EuforiaNotificationHelper.ensureChannel(this)
        EuforiaFirebaseManager.initializeAndSync(this)
        pendingRoute = intent?.getStringExtra("route")

        filePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uploadCallback?.onReceiveValue(uri?.let { arrayOf(it) })
            uploadCallback = null
        }

        notificationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !EuforiaNotificationHelper.hasNotificationPermission(this)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            EuforiaTheme {
                EuforiaApp(
                    initialRoute = pendingRoute,
                    onConsumeInitialRoute = { pendingRoute = null },
                    onWebViewCreated = { activeWebView = it },
                    onFilePickerRequest = { callback ->
                        uploadCallback?.onReceiveValue(null)
                        uploadCallback = callback
                        filePickerLauncher.launch("*/*")
                    },
                    onDownload = ::downloadFile,
                    onToggleSystemFullScreen = ::setSystemFullScreen,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("route")?.let { route ->
            pendingRoute = route
        }
    }

    private fun setSystemFullScreen(enabled: Boolean) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun downloadFile(
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?
    ) {
        runCatching {
            val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("Mengunduh dari EUFORIA")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                mimeType?.let { setMimeType(it) }
                userAgent?.let { addRequestHeader("User-Agent", it) }
                CookieManager.getInstance().getCookie(url)?.let { addRequestHeader("Cookie", it) }
            }
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
        }
    }

    override fun onResume() {
        super.onResume()
        activeWebView?.onResume()
    }

    override fun onPause() {
        activeWebView?.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        uploadCallback?.onReceiveValue(null)
        uploadCallback = null
        activeWebView?.apply {
            stopLoading()
            loadUrl("about:blank")
            clearHistory()
            removeAllViews()
            destroy()
        }
        activeWebView = null
        super.onDestroy()
    }
}

private class EuforiaJsBridge(private val context: Context) {
    @JavascriptInterface
    fun saveInquiry(jsonPayload: String) {
        runCatching {
            val obj = JSONObject(jsonPayload)
            val inquiry = EventInquiry(
                name = obj.optString("name", "Website Inquiry"),
                email = obj.optString("email", ""),
                phone = obj.optString("phone", ""),
                eventType = obj.optString("eventType", "Event"),
                eventDate = obj.optString("eventDate", ""),
                budget = obj.optString("budget", ""),
                notes = obj.optString("notes", ""),
                sourceUrl = obj.optString("sourceUrl", SITE_URL)
            )
            EuforiaFirebaseManager.saveInquiry(context, inquiry)
        }
    }

    @JavascriptInterface
    fun saveStudioPlan(jsonPayload: String) {
        runCatching {
            val obj = JSONObject(jsonPayload)
            val plan = SavedStudioPlan(
                title = obj.optString("title", "EUFORIA Studio Plan"),
                eventType = obj.optString("eventType", "Event"),
                guestCount = obj.optString("guestCount", ""),
                venueType = obj.optString("venueType", ""),
                summary = obj.optString("summary", ""),
                route = obj.optString("route", "/studio")
            )
            EuforiaFirebaseManager.saveStudioPlan(context, plan)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EuforiaApp(
    initialRoute: String?,
    onConsumeInitialRoute: () -> Unit,
    onWebViewCreated: (WebView) -> Unit,
    onFilePickerRequest: (ValueCallback<Array<Uri>>) -> Unit,
    onDownload: (String, String?, String?, String?) -> Unit,
    onToggleSystemFullScreen: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var hasFinishedInitialLoad by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf("$SITE_URL/") }
    var isFullScreen by remember { mutableStateOf(false) }

    var webView by remember { mutableStateOf<WebView?>(null) }
    var swipeRefreshLayout by remember { mutableStateOf<SwipeRefreshLayout?>(null) }

    // HTML5 Video fullscreen state
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Sheets & Notification badge
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showFirebaseSheet by remember { mutableStateOf(false) }
    var unreadCount by remember { mutableIntStateOf(EuforiaFirebaseManager.unreadNotificationCount(context)) }

    fun navigateToRoute(route: String) {
        val clean = if (route.startsWith("http")) route else "$SITE_URL${if (route.startsWith("/")) route else "/$route"}"
        currentUrl = clean
        if (!isNetworkAvailable(context)) {
            hasError = true
            isLoading = false
            webView?.visibility = View.INVISIBLE
            swipeRefreshLayout?.isRefreshing = false
            return
        }
        hasError = false
        isLoading = true
        webView?.visibility = View.INVISIBLE
        webView?.loadUrl(clean)
    }

    LaunchedEffect(initialRoute, webView) {
        if (!initialRoute.isNullOrBlank() && webView != null) {
            navigateToRoute(initialRoute)
            onConsumeInitialRoute()
        }
    }

    DisposableEffect(isFullScreen) {
        onToggleSystemFullScreen(isFullScreen)
        onDispose { }
    }

    BackHandler(
        enabled = customVideoView != null || isFullScreen || showNotificationsSheet || showFirebaseSheet || canGoBack
    ) {
        when {
            customVideoView != null -> {
                customViewCallback?.onCustomViewHidden()
                customVideoView = null
                customViewCallback = null
            }
            showNotificationsSheet -> showNotificationsSheet = false
            showFirebaseSheet -> showFirebaseSheet = false
            isFullScreen -> isFullScreen = false
            canGoBack -> webView?.goBack()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EuforiaBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .let { if (isFullScreen) it else it.statusBarsPadding().navigationBarsPadding() }
        ) {
            // Top Navigation & Feature Bar (hidden in Full Screen mode)
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(180))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EuforiaSurface)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (canGoBack) {
                            IconButton(
                                onClick = { webView?.goBack() },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = EuforiaText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                        EuforiaWordmark(
                            iconSize = 22.dp,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable { navigateToRoute("/") }
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Paket Kontrak 1 Bulan (Corporate Media Retainer)
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(EuforiaBrandStrong.copy(alpha = 0.22f))
                                .border(1.dp, EuforiaBrand.copy(alpha = 0.5f), CircleShape)
                                .clickable {
                                    context.startActivity(Intent(context, SubscriptionActivity::class.java))
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Paket 1 Bulan",
                                tint = EuforiaAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Paket 1 Bln",
                                color = EuforiaText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        IconButton(
                            onClick = { showFirebaseSheet = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = "Data & Firebase",
                                tint = EuforiaAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showNotificationsSheet = true },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifikasi",
                                    tint = EuforiaText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = 4.dp)
                                        .size(7.dp)
                                        .background(EuforiaBrand, CircleShape)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val intent = Intent(context, AuthActivity::class.java).apply {
                                    putExtra(AuthActivity.EXTRA_FORCE_AUTH, true)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Akun / Login",
                                tint = EuforiaText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { isFullScreen = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "Layar Penuh",
                                tint = EuforiaText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Main WebView + Pull-to-Refresh + Loader
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        val refreshLayout = SwipeRefreshLayout(viewContext).apply {
                            setColorSchemeColors(0xFFA56BFF.toInt(), 0xFF7A2BF8.toInt())
                            setProgressBackgroundColorSchemeColor(0xFF15121F.toInt())
                        }
                        swipeRefreshLayout = refreshLayout

                        val wv = WebView(viewContext).apply {
                            webView = this
                            onWebViewCreated(this)
                            setBackgroundColor(android.graphics.Color.rgb(7, 6, 12))
                            overScrollMode = View.OVER_SCROLL_NEVER
                            scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
                            isVerticalScrollBarEnabled = false
                            isHorizontalScrollBarEnabled = false
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                loadsImagesAutomatically = true
                                javaScriptCanOpenWindowsAutomatically = true
                                setSupportMultipleWindows(true)
                                mediaPlaybackRequiresUserGesture = false
                                cacheMode = WebSettings.LOAD_DEFAULT
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = false
                                displayZoomControls = false
                                allowFileAccess = false
                                allowContentAccess = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                setGeolocationEnabled(false)
                            }

                            addJavascriptInterface(EuforiaJsBridge(viewContext), "EuforiaAndroid")

                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress < 100
                                    if (newProgress >= 100) {
                                        hasFinishedInitialLoad = true
                                        refreshLayout.isRefreshing = false
                                    }
                                }

                                override fun onShowFileChooser(
                                    webView: WebView?,
                                    filePathCallback: ValueCallback<Array<Uri>>?,
                                    fileChooserParams: FileChooserParams?
                                ): Boolean {
                                    if (filePathCallback == null) return false
                                    onFilePickerRequest(filePathCallback)
                                    return true
                                }

                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: Message?
                                ): Boolean {
                                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                                    val tempWebView = WebView(viewContext).apply {
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                v: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                val target = request?.url ?: return true
                                                val host = target.host?.lowercase().orEmpty()
                                                if (host == SITE_HOST || host.endsWith(".$SITE_HOST")) {
                                                    v?.destroy()
                                                    webView?.loadUrl(target.toString())
                                                } else {
                                                    openExternal(context, target.toString())
                                                    v?.destroy()
                                                }
                                                return true
                                            }
                                        }
                                    }
                                    transport.webView = tempWebView
                                    resultMsg.sendToTarget()
                                    return true
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (view == null) return
                                    customVideoView = view
                                    customViewCallback = callback
                                }

                                override fun onHideCustomView() {
                                    customVideoView = null
                                    customViewCallback?.onCustomViewHidden()
                                    customViewCallback = null
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url ?: return false
                                    val scheme = target.scheme?.lowercase().orEmpty()
                                    val host = target.host?.lowercase().orEmpty()

                                    if (scheme == "http" || scheme == "https") {
                                        if (host == SITE_HOST || host.endsWith(".$SITE_HOST")) {
                                            return false
                                        }
                                        openExternal(context, target.toString())
                                        return true
                                    }

                                    if (scheme == "about" || scheme == "data" || scheme == "blob") {
                                        return false
                                    }

                                    openExternal(context, target.toString())
                                    return true
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    hasError = false
                                    isLoading = true
                                    progress = 0
                                    if (!url.isNullOrBlank() && url != "about:blank") currentUrl = url
                                    canGoBack = view?.canGoBack() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    if (!url.isNullOrBlank() && url != "about:blank") currentUrl = url
                                    canGoBack = view?.canGoBack() == true
                                    isLoading = false
                                    hasFinishedInitialLoad = true
                                    progress = 100
                                    refreshLayout.isRefreshing = false
                                    view?.visibility = if (hasError) View.INVISIBLE else View.VISIBLE
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        hasError = true
                                        isLoading = false
                                        hasFinishedInitialLoad = true
                                        refreshLayout.isRefreshing = false
                                        view?.visibility = View.INVISIBLE
                                    }
                                }

                                override fun onReceivedHttpError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    errorResponse: WebResourceResponse?
                                ) {
                                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 500) {
                                        hasError = true
                                        isLoading = false
                                        hasFinishedInitialLoad = true
                                        refreshLayout.isRefreshing = false
                                        view?.visibility = View.INVISIBLE
                                    }
                                }
                            }

                            setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                                onDownload(url, userAgent, contentDisposition, mimeType)
                            })

                            val startUrl = if (!initialRoute.isNullOrBlank()) {
                                "$SITE_URL${if (initialRoute.startsWith("/")) initialRoute else "/$initialRoute"}"
                            } else {
                                "$SITE_URL/"
                            }
                            loadUrl(startUrl)
                        }

                        refreshLayout.setOnChildScrollUpCallback { _, _ -> wv.scrollY > 0 }
                        refreshLayout.setOnRefreshListener {
                            hasError = false
                            wv.reload()
                        }

                        refreshLayout.addView(
                            wv,
                            ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        refreshLayout
                    },
                    update = {
                        webView?.visibility = if (hasError) View.INVISIBLE else View.VISIBLE
                        if (webView?.url == null) webView?.loadUrl("$SITE_URL/")
                    }
                )

                // Top Loader Progress Bar
                if (isLoading && !hasError) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(EuforiaCard)
                            .align(Alignment.TopCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((progress.coerceIn(0, 100) / 100f).coerceAtLeast(0.08f))
                                .height(3.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(EuforiaBrandStrong, EuforiaBrand, EuforiaAccent)
                                    )
                                )
                        )
                    }
                }

                // Branded Animated Studio Initial Loader Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = isLoading && !hasFinishedInitialLoad && !hasError,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(280))
                ) {
                    StudioInitialLoader()
                }

                // Exit Full Screen floating pill
                if (isFullScreen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 16.dp, end = 14.dp)
                            .clip(CircleShape)
                            .background(EuforiaCard.copy(alpha = 0.85f))
                            .border(1.dp, EuforiaLine, CircleShape)
                            .clickable { isFullScreen = false }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FullscreenExit,
                                contentDescription = "Keluar Layar Penuh",
                                tint = EuforiaText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exit", color = EuforiaText, fontSize = 11.sp)
                        }
                    }
                }

                // Animated Studio Offline / No Connection Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = hasError,
                    enter = fadeIn(tween(240)),
                    exit = fadeOut(tween(200))
                ) {
                    val activeTabLabel = remember(currentUrl) {
                        val path = runCatching { Uri.parse(currentUrl).path.orEmpty() }.getOrDefault("/")
                        EUFORIA_TABS.firstOrNull {
                            if (it.route == "/") path.isEmpty() || path == "/" else path.startsWith(it.route)
                        }?.label ?: "STUDIO"
                    }
                    StudioOfflineScreen(
                        pageLabel = activeTabLabel,
                        onRetry = {
                            navigateToRoute(currentUrl)
                        },
                        onOpenBrowser = { openExternal(context, currentUrl) },
                        onOpenRetainer = {
                            context.startActivity(Intent(context, SubscriptionActivity::class.java))
                        }
                    )
                }

                // HTML5 Video Fullscreen Container
                customVideoView?.let { videoView ->
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                (videoView.parent as? ViewGroup)?.removeView(videoView)
                                addView(
                                    videoView,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                )
                            }
                        }
                    )
                }
            }

            // Bottom Navigation Bar (hidden in Full Screen mode)
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(180))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EuforiaSurface)
                        .border(1.dp, EuforiaLine)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val path = remember(currentUrl) {
                        runCatching { Uri.parse(currentUrl).path.orEmpty() }.getOrDefault("/")
                    }
                    EUFORIA_TABS.forEach { tab ->
                        val isSelected = when (tab.route) {
                            "/" -> path.isEmpty() || path == "/"
                            else -> path.startsWith(tab.route)
                        }
                        val tabColor by animateColorAsState(
                            targetValue = if (isSelected) EuforiaBrand else EuforiaFaint,
                            animationSpec = tween(220),
                            label = "tabColor"
                        )
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { navigateToRoute(tab.route) }
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tabColor,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = tabColor,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            onDismiss = { showNotificationsSheet = false },
            onNavigateRoute = { navigateToRoute(it) },
            onRequestPermission = onRequestNotificationPermission,
            onUpdated = {
                unreadCount = EuforiaFirebaseManager.unreadNotificationCount(context)
            }
        )
    }

    if (showFirebaseSheet) {
        FirebaseWorkspaceSheet(
            currentUrl = currentUrl,
            onDismiss = { showFirebaseSheet = false },
            onNavigateRoute = { navigateToRoute(it) }
        )
    }
}

private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun openExternal(context: Context, url: String) {
    runCatching {
        val intent = if (url.startsWith("intent://")) {
            Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("$SITE_URL/"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
