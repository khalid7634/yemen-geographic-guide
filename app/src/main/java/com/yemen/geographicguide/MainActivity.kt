package com.yemen.geographicguide

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private val green = Color.rgb(17, 55, 43)
    private val gold = Color.rgb(207, 169, 91)
    private val cream = Color.rgb(248, 247, 241)
    private val dark = Color.rgb(35, 47, 40)

    private val governorates = listOf(
        "أمانة العاصمة",
        "صنعاء",
        "عدن",
        "تعز",
        "الحديدة",
        "إب",
        "ذمار",
        "حضرموت",
        "شبوة",
        "مأرب",
        "البيضاء",
        "الضالع",
        "لحج",
        "أبين",
        "المحويت",
        "حجة",
        "صعدة",
        "عمران",
        "ريمة",
        "الجوف",
        "سقطرى",
        "المهرة"
    )

    private lateinit var listLayout: LinearLayout
    private lateinit var searchBox: EditText
    private var expandedGovernorate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = green
        window.navigationBarColor = green
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(25), dp(22), dp(25))
            setBackgroundColor(green)
        }

        val title = TextView(this).apply {
            text = "دليل اليمن الجغرافي"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.RIGHT
        }

        val subtitle = TextView(this).apply {
            text = "الموسوعة الإدارية والجغرافية للجمهورية اليمنية"
            textSize = 13f
            setTextColor(gold)
            gravity = Gravity.RIGHT
            setPadding(0, dp(9), 0, 0)
        }

        header.addView(title)
        header.addView(subtitle)

        val stats = TextView(this).apply {
            text = "  22 محافظة  •  مديريات  •  عُزَل  •  قرى  "
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(12))
            background = rounded(gold, 12)
        }

        header.addView(
            stats,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(20)
            }
        )

        root.addView(header)

        val sectionTitle = TextView(this).apply {
            text = "استكشف محافظات الجمهورية اليمنية"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            gravity = Gravity.RIGHT
            setPadding(dp(18), dp(20), dp(18), dp(10))
        }

        root.addView(sectionTitle)

        searchBox = EditText(this).apply {
            hint = "ابحث عن محافظة..."
            textSize = 15f
            setSingleLine(true)
            setTextColor(dark)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            setPadding(dp(15), 0, dp(15), 0)
            background = rounded(Color.WHITE, 14)
        }

        root.addView(
            searchBox,
            LinearLayout.LayoutParams(-1, dp(52)).apply {
                setMargins(dp(16), dp(5), dp(16), dp(12))
            }
        )

        val scroll = ScrollView(this)

        listLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(5), dp(15), dp(20))
        }

        scroll.addView(listLayout)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val footer = TextView(this).apply {
            text = "الجمهورية اليمنية"
            textSize = 12f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(0, dp(13), 0, dp(13))
            setBackgroundColor(green)
        }

        root.addView(footer)

        setContentView(root)

        searchBox.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                showGovernorates(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        showGovernorates("")
    }

    private fun showGovernorates(query: String) {

        listLayout.removeAllViews()

        governorates.filter {
            it.contains(query.trim(), ignoreCase = true)
        }.forEachIndexed { index, name ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(Color.WHITE, 15)
                setPadding(dp(15), dp(16), dp(15), dp(16))
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val number = TextView(this).apply {
                text = "%02d".format(index + 1)
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(gold)
                gravity = Gravity.CENTER
                background = rounded(green, 10)
            }

            row.addView(
                number,
                LinearLayout.LayoutParams(dp(43), dp(43))
            )

            val nameView = TextView(this).apply {
                text = name
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(dark)
                gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
            }

            row.addView(
                nameView,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            val arrow = TextView(this).apply {
                text = if (expandedGovernorate == name) "⌃" else "⌄"
                textSize = 24f
                setTextColor(gold)
            }

            row.addView(arrow)
            card.addView(row)

            if (expandedGovernorate == name) {

                val info = TextView(this).apply {
                    text = "سيتم عرض المديريات والعُزَل والقرى التابعة لهذه المحافظة بعد استكمال قاعدة البيانات الموثقة."
                    textSize = 13f
                    setTextColor(Color.DKGRAY)
                    gravity = Gravity.RIGHT
                    setPadding(0, dp(15), 0, dp(5))
                }

                card.addView(info)
            }

            card.setOnClickListener {
                expandedGovernorate =
                    if (expandedGovernorate == name) null else name

                showGovernorates(searchBox.text.toString())
            }

            listLayout.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(10)
                }
            )
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
