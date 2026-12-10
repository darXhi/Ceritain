package com.ceritain.app.presentation.common

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.presentation.profile.ProfilePhoto
import android.widget.ImageView

/** Reusable Android views for the Stage 2 screen-specific XML layouts. */
abstract class Stage2PageFragment(@param:LayoutRes private val layoutId: Int) : Fragment() {
    protected lateinit var content: LinearLayout
    protected var footer: LinearLayout? = null
    protected fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    protected fun color(id: Int) = ContextCompat.getColor(requireContext(), id)
    protected fun rounded(fill: Int, stroke: Int? = R.color.input_stroke, cornerRadiusDp: Int = 18) = GradientDrawable().apply {
        setColor(color(fill))
        cornerRadius = dp(cornerRadiusDp).toFloat()
        if (stroke != null) setStroke(dp(1), color(stroke))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        val root = inflater.inflate(layoutId, container, false)
        content = root.findViewById(R.id.screen_content)
        footer = root.findViewById(R.id.screen_footer)
        root.findViewById<View>(R.id.screen_back)?.apply {
            if (findNavController().currentDestination?.id in setOf(
                    R.id.consultationFragment, R.id.communityFragment, R.id.scheduleFragment
                )) visibility = View.GONE
            setOnClickListener { findNavController().navigateUp() }
        }
        root.findViewById<View>(R.id.main_notification)?.setOnClickListener { go(R.id.notificationFragment) }
        root.findViewById<View>(R.id.main_profile)?.setOnClickListener { go(R.id.profileFragment) }
        root.findViewById<ImageView>(R.id.main_profile)?.let(ProfilePhoto::show)
        return root
    }

    protected fun text(value: String, size: Float = 14f, bold: Boolean = false, tint: Int = R.color.text_primary): TextView =
        TextView(requireContext()).apply {
            this.text = value
            textSize = size
            setTextColor(color(tint))
            if (bold) setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
            setLineSpacing(dp(3).toFloat(), 1f)
        }
    protected fun line(value: String, size: Float = 14f, bold: Boolean = false, tint: Int = R.color.text_primary): TextView =
        text(value, size, bold, tint).also { content.addView(it) }
    protected fun space(height: Int = 14) {
        content.addView(View(requireContext()), LinearLayout.LayoutParams(1, dp(height)))
    }
    protected fun card(vararg lines: String, onClick: (() -> Unit)? = null): LinearLayout {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(R.color.surface, R.color.input_stroke, 18)
            elevation = dp(2).toFloat()
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        lines.forEachIndexed { i, value ->
            box.addView(text(value, if (i == 0) 16f else 13f, i == 0,
                if (i == 0) R.color.text_heading else R.color.text_secondary))
            if (i < lines.lastIndex) box.addView(View(requireContext()), LinearLayout.LayoutParams(1, dp(6)))
        }
        if (onClick != null) box.setOnClickListener { onClick() }
        content.addView(box, LinearLayout.LayoutParams(-1, -2))
        space()
        return box
    }
    protected fun button(value: String, target: LinearLayout = content, onClick: () -> Unit): TextView {
        val view = actionView(value, onClick)
        target.addView(view, LinearLayout.LayoutParams(-1, -2))
        if (target === content) space()
        return view
    }
    protected fun actionView(value: String, onClick: () -> Unit, filled: Boolean = true): TextView =
        text(value, 14f, true, if (filled) R.color.on_action else R.color.primary).apply {
            gravity = Gravity.CENTER
            minHeight = dp(48)
            background = rounded(if (filled) R.color.primary else R.color.secondary, if (filled) null else R.color.input_stroke, 14)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setOnClickListener { onClick() }
        }
    protected fun input(hint: String, multiline: Boolean = false, target: LinearLayout = content): EditText {
        val view = AppCompatEditText(requireContext()).apply {
            this.hint = hint
            textSize = 14f
            minHeight = dp(if (multiline) 130 else 50)
            if (multiline) { minLines = 4; gravity = Gravity.TOP }
            setTextColor(color(R.color.text_primary))
            setHintTextColor(color(R.color.text_secondary))
            background = rounded(R.color.surface, R.color.input_stroke, 14)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        target.addView(view, LinearLayout.LayoutParams(-1, -2))
        if (target === content) space()
        return view
    }
    protected fun choices(values: List<String>, selected: String = values.first(), onSelect: (String) -> Unit): LinearLayout {
        val row = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
        values.forEach { value ->
            val chip = text(value, 12f, true).apply {
                gravity = Gravity.CENTER
                minHeight = dp(40)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener {
                    onSelect(value)
                    row.children().forEach { child ->
                        val active = child === this
                        child.background = rounded(if (active) R.color.primary else R.color.surface, if (active) null else R.color.input_stroke, 20)
                        (child as TextView).setTextColor(color(if (active) R.color.on_action else R.color.text_primary))
                    }
                }
            }
            row.addView(chip, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(8) })
            val active = value == selected
            chip.background = rounded(if (active) R.color.primary else R.color.surface, if (active) null else R.color.input_stroke, 20)
            chip.setTextColor(color(if (active) R.color.on_action else R.color.text_primary))
        }
        val scroll = HorizontalScrollView(requireContext()).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            addView(row)
        }
        content.addView(scroll, LinearLayout.LayoutParams(-1, -2))
        space()
        return row
    }
    private fun LinearLayout.children(): List<View> = (0 until childCount).map { getChildAt(it) }
    protected fun go(id: Int, key: String? = null, value: String? = null) {
        findNavController().navigate(id, if (key != null && value != null) Bundle().apply { putString(key, value) } else null)
    }
    protected fun notice(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}
