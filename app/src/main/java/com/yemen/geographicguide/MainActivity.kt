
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
import org.json.JSONArray
import org.json.JSONObject

data class GeoItem(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val children: List<GeoItem>
)

class MainActivity : Activity() {

    private val green = Color.rgb(17, 55, 43)
    private val gold = Color.rgb(207, 169, 91)
    private val cream = Color.rgb(248, 247, 241)
    private val dark = Color.rgb(35, 47, 40)

    private lateinit var governorates: List<GeoItem>
    private lateinit var listLayout: LinearLayout
    private lateinit var searchBox: EditText
    private lateinit var screenTitle: TextView
    private lateinit var backButton: TextView
    private lateinit var countView: TextView

    private val navigation =
        mutableListOf<Pair<String, List<GeoItem>>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = green
        window.navigationBarColor = green
        window.decorView.layoutDirection =
            View.LAYOUT_DIRECTION_RTL

        try {
            governorates = loadDatabase()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "تعذر قراءة قاعدة البيانات: ${e.message}",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        navigation.add(
            Pair("محافظات الجمهورية اليمنية", governorates)
        )

        createInterface()
        showItems("")
    }

    private fun loadDatabase(): List<GeoItem> {

        val jsonText = assets.open("yemen-info.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val array = root.getJSONArray("governorates")

        return parseItems(array, "districts")
    }

    // قراءة المحافظات والمديريات والعُزَل والقرى
    private fun parseItems(
        array: JSONArray,
        childKey: String
    ): List<GeoItem> {

        val result = mutableListOf<GeoItem>()

        for (i in 0 until array.length()) {

            val obj = array.getJSONObject(i)

            val id = obj.optInt("id", i + 1)
            val nameAr = obj.optString("name_ar", "")
            val nameEn = obj.optString("name_en", "")

            val children = when (childKey) {

                "districts" -> {
                    parseItems(
                        obj.optJSONArray("districts")
                            ?: JSONArray(),
                        "uzaal"
                    )
                }

                "uzaal" -> {
                    parseItems(
                        obj.optJSONArray("uzaal")
                            ?: JSONArray(),
                        "villages"
                    )
                }

                "villages" -> {
                    parseItems(
                        obj.optJSONArray("villages")
                            ?: JSONArray(),
                        "none"
                    )
                }

                else -> emptyList()
            }

            result.add(
                GeoItem(
                    id = id,
                    nameAr = nameAr,
                    nameEn = nameEn,
                    children = children
                )
            )
        }

        return result
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(22),
                dp(24),
                dp(22),
                dp(22)
            )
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
            setPadding(0, dp(8), 0, 0)
        }

        header.addView(title)
        header.addView(subtitle)

        val stats = TextView(this).apply {
            text = "${governorates.size} محافظة  •  مديريات  •  عُزَل  •  قرى"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(
                dp(10),
                dp(12),
                dp(10),
                dp(12)
            )
            background = rounded(gold, 12)
        }

        header.addView(
            stats,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(18)
            }
        )

        root.addView(header)

        val navigationBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(17),
                dp(12),
                dp(17),
                dp(5)
            )
        }

        backButton = TextView(this).apply {
            text = "→ رجوع"
            textSize = 15f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
            visibility = View.GONE
            setPadding(
                dp(10),
                dp(8),
                dp(10),
                dp(8)
            )

            setOnClickListener {
                goBack()
            }
        }

        navigationBar.addView(backButton)

        screenTitle = TextView(this).apply {
            text = "محافظات الجمهورية اليمنية"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            gravity = Gravity.RIGHT or
                Gravity.CENTER_VERTICAL
        }

        navigationBar.addView(
            screenTitle,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        root.addView(navigationBar)

        countView = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.RIGHT
            setPadding(
                dp(18),
                0,
                dp(18),
                dp(10)
            )
        }

        root.addView(countView)

        searchBox = EditText(this).apply {
            hint = "ابحث في القائمة الحالية..."
            textSize = 15f
            setSingleLine(true)
            setTextColor(dark)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.RIGHT or
                Gravity.CENTER_VERTICAL
            setPadding(
                dp(15),
                0,
                dp(15),
                0
            )
            background = rounded(Color.WHITE, 14)
        }

        root.addView(
            searchBox,
            LinearLayout.LayoutParams(-1, dp(52)).apply {
                setMargins(
                    dp(16),
                    dp(5),
                    dp(16),
                    dp(12)
                )
            }
        )

        val scroll = ScrollView(this)

        listLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(15),
                dp(5),
                dp(15),
                dp(20)
            )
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

        searchBox.addTextChangedListener(
            object : TextWatcher {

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
                    showItems(s.toString())
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )
    }

    private fun showItems(query: String) {

        listLayout.removeAllViews()

        val current = navigation.last()
        val items = current.second

        screenTitle.text = current.first

        backButton.visibility =
            if (navigation.size > 1)
                View.VISIBLE
            else
                View.GONE

        countView.text = "عدد العناصر: ${items.size}"

        val filtered = items.filter {
            it.nameAr.contains(
                query.trim(),
                ignoreCase = true
            ) ||
            it.nameEn.contains(
                query.trim(),
                ignoreCase = true
            )
        }

        if (filtered.isEmpty()) {

            val empty = TextView(this).apply {
                text = "لا توجد نتائج مطابقة للبحث"
                textSize = 15f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(
                    dp(10),
                    dp(35),
                    dp(10),
                    dp(35)
                )
            }

            listLayout.addView(empty)
            return
        }

        filtered.forEachIndexed { index, item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(Color.WHITE, 16)
                setPadding(
                    dp(15),
                    dp(16),
                    dp(15),
                    dp(16)
                )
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
                LinearLayout.LayoutParams(
                    dp(43),
                    dp(43)
                )
            )

            val name = TextView(this).apply {
                text = item.nameAr
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(dark)
                gravity = Gravity.RIGHT or
                    Gravity.CENTER_VERTICAL
                setPadding(
                    dp(12),
                    0,
                    dp(8),
                    0
                )
            }

            row.addView(
                name,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            val arrow = TextView(this).apply {
                text = if (item.children.isNotEmpty())
                    "⌄"
                else
                    "•"

                textSize = 23f
                setTextColor(gold)
            }

            row.addView(arrow)
            card.addView(row)

            if (item.children.isNotEmpty()) {

                val details = TextView(this).apply {
                    text = "عدد العناصر التابعة: ${item.children.size}"
                    textSize = 12f
                    setTextColor(Color.GRAY)
                    gravity = Gravity.RIGHT
                    setPadding(0, dp(9), 0, 0)
                }

                card.addView(details)
            }

            card.setOnClickListener {

                if (item.children.isNotEmpty()) {

                    val nextTitle = when (navigation.size) {
                        1 -> "مديريات ${item.nameAr}"
                        2 -> "عُزَل ${item.nameAr}"
                        3 -> "قرى ${item.nameAr}"
                        else -> item.nameAr
                    }

                    navigation.add(
                        Pair(nextTitle, item.children)
                    )

                    searchBox.setText("")
                    showItems("")

                } else {

                    Toast.makeText(
                        this,
                        item.nameAr,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            listLayout.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(10)
                }
            )
        }
    }

    private fun goBack() {

        if (navigation.size > 1) {
            navigation.removeAt(navigation.lastIndex)
            searchBox.setText("")
            showItems("")
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        if (navigation.size > 1) {
            goBack()
        } else {
            super.onBackPressed()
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
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
