package com.droidrooter.virtualnet.ui

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.droidrooter.virtualnet.R
import com.droidrooter.virtualnet.config.Store

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var enabledSub: TextView
    private lateinit var banner: LinearLayout
    private lateinit var master: Segmented

    private val changed: () -> Unit = { runOnUiThread { refresh() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        applyInsets(root)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        root.addView(content)

        val title = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        title.addView(label("网络伪装", 22f, medium = true), lp(0, weight = 1f))
        status = pill("", R.color.vn_ok, R.color.vn_ok_bg)
        title.addView(status)
        content.addView(title)

        banner = card().apply {
            background = shape(color(R.color.vn_warn_bg), 14)
            addView(label("模块未激活", 14f, R.color.vn_warn, true))
            addView(label("请在 LSPosed / Vector 中启用本模块并勾选系统框架，然后重启。", 13f, R.color.vn_warn), lp(top = 4))
        }
        content.addView(banner, lp(top = 12))

        val masterCard = card().apply {
            addView(label("全局 Wi-Fi 伪装", 16f, medium = true))
            enabledSub = label("", 13f, R.color.vn_muted)
            addView(enabledSub, lp(top = 6))
            master = Segmented(context, listOf("开", "关")) { i -> Store.setGlobalEnabled(i == 0) }
            addView(master, lp(top = 12))
            addView(label("开启后，所有应用都会以为当前连接的是 Wi-Fi，且不计流量。只改连接类型，不碰 IP、网关和 DNS，不影响正常上网。", 13f, R.color.vn_muted), lp(top = 12))
        }
        content.addView(masterCard, lp(top = 16))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        Store.onChange(changed)
        refresh()
    }

    override fun onPause() {
        Store.removeOnChange(changed)
        super.onPause()
    }

    private fun refresh() {
        val on = Store.globalEnabled()
        val live = Store.service != null
        status.text = if (live) "已激活" else "未激活"
        status.setTextColor(color(if (live) R.color.vn_ok else R.color.vn_warn))
        status.background = shape(color(if (live) R.color.vn_ok_bg else R.color.vn_warn_bg), 99)
        banner.visibility = if (live) View.GONE else View.VISIBLE
        master.selected = if (on) 0 else 1
        enabledSub.text = if (on) "当前状态：已开启（伪装为 Wi-Fi）" else "当前状态：关闭"
    }
}
