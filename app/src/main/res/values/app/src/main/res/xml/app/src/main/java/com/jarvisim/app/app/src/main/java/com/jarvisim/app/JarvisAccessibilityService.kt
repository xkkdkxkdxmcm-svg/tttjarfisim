
package com.jarvisim.app

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject

class JarvisAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: JarvisAccessibilityService? = null
    }

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var stopped = true

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Android ekran olaylarını burada yönetir.
    }

    override fun onInterrupt() {
        stopExecution()
    }

    override fun onDestroy() {
        stopExecution()

        if (instance === this) {
            instance = null
        }

        super.onDestroy()
    }

    fun stopExecution() {
        stopped = true
        handler.removeCallbacksAndMessages(null)
    }

    fun readScreen(): String {
        val root = rootInActiveWindow
            ?: return "Aktif ekran bulunamadı."

        val result = StringBuilder()
        var count = 0

        fun collect(
            node: AccessibilityNodeInfo?,
            depth: Int
        ) {
            if (node == null || depth > 30 || count >= 150) {
                return
            }

            count++

            val text = node.text?.toString()?.trim()
            val description =
                node.contentDescription?.toString()?.trim()

            if (!text.isNullOrEmpty()) {
                result.append(text).append("\n")
            }

            if (
                !description.isNullOrEmpty() &&
                description != text
            ) {
                result.append(description).append("\n")
            }

            for (i in 0 until node.childCount) {
                collect(node.getChild(i), depth + 1)
            }
        }

        collect(root, 0)

        return result.toString().take(10000)
    }

    fun executeActions(actions: JSONArray) {
        stopExecution()
        stopped = false

        fun runNext(index: Int) {
            if (stopped || index >= actions.length()) {
                return
            }

            handler.postDelayed({
                if (stopped) return@postDelayed

                try {
                    val action = actions.getJSONObject(index)
                    executeAction(action)
                } catch (e: Exception) {
                    android.util.Log.e(
                        "Jarvisim",
                        "İşlem hatası",
                        e
                    )
                }

                runNext(index + 1)

            }, if (index == 0) 300 else 1000)
        }

        runNext(0)
    }

    private fun executeAction(action: JSONObject) {
        when (action.optString("type")) {

            "launch" -> {
                val packageName =
                    action.optString("package")

                if (packageName.isBlank()) return

                val intent =
                    packageManager.getLaunchIntentForPackage(
                        packageName
                    )

                if (intent != null) {
                    intent.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                    )
                    startActivity(intent)
                } else {
                    android.util.Log.e(
                        "Jarvisim",
                        "Uygulama bulunamadı: $packageName"
                    )
                }
            }

            "click_text" -> {
                clickText(action.optString("text"))
            }

            "type_text" -> {
                typeText(action.optString("text"))
            }

            "scroll" -> {
                scroll(
                    action.optString("direction", "down")
                )
            }

            "back" -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
            }

            "home" -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
    }

    private fun findNode(
        node: AccessibilityNodeInfo?,
        target: String,
        depth: Int = 0
    ): AccessibilityNodeInfo? {

        if (node == null || depth > 30) return null

        val text = node.text?.toString() ?: ""
        val description =
            node.contentDescription?.toString() ?: ""

        if (
            text.contains(target, ignoreCase = true) ||
            description.contains(target, ignoreCase = true)
        ) {
            return node
        }

        for (i in 0 until node.childCount) {
            val found = findNode(
                node.getChild(i),
                target,
                depth + 1
            )

            if (found != null) return found
        }

        return null
    }

    private fun clickText(target: String) {
        if (target.isBlank()) return

        val root = rootInActiveWindow ?: return
        val node = findNode(root, target) ?: return

        var current: AccessibilityNodeInfo? = node
        var depth = 0

        while (current != null && depth < 10) {
            if (current.isClickable && current.isEnabled) {
                current.performAction(
                    AccessibilityNodeInfo.ACTION_CLICK
                )
                return
            }

            current = current.parent
            depth++
        }
    }

    private fun typeText(text: String) {
        val root = rootInActiveWindow ?: return

        val node = root.findFocus(
            AccessibilityNodeInfo.FOCUS_INPUT
        ) ?: return

        if (!node.isEditable || !node.isEnabled) return

        val arguments = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                text
            )
        }

        node.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            arguments
        )
    }

    private fun scroll(direction: String) {
        val root = rootInActiveWindow ?: return

        fun findScrollable(
            node: AccessibilityNodeInfo?,
            depth: Int = 0
        ): AccessibilityNodeInfo? {

            if (node == null || depth > 25) return null

            if (node.isScrollable) return node

            for (i in 0 until node.childCount) {
                val found = findScrollable(
                    node.getChild(i),
                    depth + 1
                )

                if (found != null) return found
            }

            return null
        }

        val node = findScrollable(root) ?: return

        val action =
            if (direction == "up") {
                AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            } else {
                AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
            }

        node.performAction(action)
    }
}
