package mg.aptm.tononkira

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class MainActivity : AppCompatActivity() {

    private lateinit var store: SongStore
    private lateinit var list: LinearLayout
    private lateinit var search: EditText

    private val navy = Color.rgb(15, 31, 52)
    private val navyLight = Color.rgb(27, 49, 75)
    private val gold = Color.rgb(218, 179, 105)
    private val paper = Color.rgb(246, 247, 250)
    private val ink = Color.rgb(32, 43, 57)
    private val muted = Color.rgb(112, 123, 137)

    private val pickImage = 101
    private val pickDoc = 102
    private val pickAudio = 103

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SongStore(this)
        buildUi()
        refresh()
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun button(
        value: String,
        background: Int,
        foreground: Int = Color.WHITE,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(foreground)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 13, 12, 13)
            background = rounded(background, 18f)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(paper)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 24)
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(18, 24, 18, 24)
            background = rounded(navy, 24f)
        }

        header.addView(text("♫", 38f, gold, true))
        header.addView(
            text("TONONKIRA A.P.T.M.", 25f, Color.WHITE, true)
        )
        header.addView(
            text(
                "FIDERANA • HIRA • FIRAISANKINA",
                11f,
                gold,
                true
            ).apply { setPadding(0, 8, 0, 0) }
        )
        header.addView(
            text(
                "Boky tononkira nomerika",
                13f,
                Color.LTGRAY
            ).apply { setPadding(0, 10, 0, 0) }
        )

        content.addView(
            header,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 18
            }
        )

        // WELCOME
        content.addView(
            text("Tongasoa!", 22f, navy, true)
        )
        content.addView(
            text(
                "Tadiavo, vakio ary asehoy ny tononkira.",
                14f,
                muted
            ).apply {
                setPadding(0, 5, 0, 18)
            }
        )

        // ACTION BUTTONS
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val row1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        row1.addView(
            button("＋ Hira vaovao", navy, Color.WHITE) {
                editSong(null)
            },
            actionWeight()
        )

        row1.addView(
            button("▧ Sary / OCR", gold, navy) {
                pick(pickImage, "image/*")
            },
            actionWeight()
        )

        actions.addView(row1)

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        row2.addView(
            button("Importer Word / PDF", navyLight) {
                pick(
                    pickDoc,
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                )
            },
            actionWeight()
        )

        row2.addView(
            button("♫ Audio", navyLight) {
                Toast.makeText(
                    this@MainActivity,
                    "Ny fampifandraisana sy famerenana audio dia mbola mila fanamboarana.",
                    Toast.LENGTH_LONG
                ).show()
            },
            actionWeight()
        )

        actions.addView(row2)

        content.addView(
            actions,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 24
            }
        )

        // SEARCH
        content.addView(
            text("BOKY TONONKIRA", 19f, navy, true)
        )

        search = EditText(this).apply {
            hint = "⌕  Mitady hira..."
            textSize = 15f
            singleLine = true
            setTextColor(ink)
            setHintTextColor(muted)
            setPadding(16, 12, 16, 12)
            background = rounded(Color.WHITE, 16f)
        }

        content.addView(
            search,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = 12
                bottomMargin = 14
            }
        )

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(list)

        content.addView(
            text(
                "TONONKIRA A.P.T.M.  •  Mode hors connexion",
                11f,
                muted
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, 24, 0, 8)
            }
        )

        scroll.addView(content)
        root.addView(scroll)

        setContentView(root)

        search.addTextChangedListener(
            object : android.text.TextWatcher {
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
                    refresh()
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )
    }

    private fun actionWeight() =
        LinearLayout.LayoutParams(0, -2, 1f).apply {
            setMargins(4, 4, 4, 4)
        }

    private fun pick(code: Int, type: String) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = type
        }

        startActivityForResult(intent, code)
    }

    private fun refresh() {
        list.removeAllViews()

        val query = search.text.toString().trim()

        val songs = store.all()
            .filter {
                it.title.contains(query, ignoreCase = true) ||
                it.lyrics.contains(query, ignoreCase = true)
            }
            .sortedBy { it.title.lowercase() }

        if (songs.isEmpty()) {
            val message = if (query.isNotEmpty()) {
                "Tsy nahitana hira mifanaraka amin'ny fikarohana."
            } else {
                "Mbola tsy misy hira.\nAmpidiro hira vaovao na importeo ny tononkira."
            }

            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(20, 30, 20, 30)
                background = rounded(Color.WHITE, 20f)
            }

            empty.addView(text("♫", 34f, gold, true))
            empty.addView(
                text(message, 14f, muted).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, 12, 0, 0)
                }
            )

            list.addView(empty)
            return
        }

        list.addView(
            text("${songs.size} hira", 12f, muted, true).apply {
                setPadding(2, 0, 0, 10)
            }
        )

        songs.forEach { song ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(15, 15, 15, 15)
                background = rounded(Color.WHITE, 20f)
                elevation = 2f
            }

            val heading = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val icon = TextView(this).apply {
                text = "♫"
                textSize = 24f
                setTextColor(gold)
                gravity = Gravity.CENTER
                background = rounded(navy, 14f)
                setPadding(12, 8, 12, 8)
            }

            heading.addView(icon)

            heading.addView(
                text(song.title, 17f, navy, true).apply {
                    setPadding(12, 0, 0, 0)
                },
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            card.addView(heading)

            val preview = song.lyrics
                .replace("\n", " ")
                .trim()
                .take(105)

            card.addView(
                text(
                    if (preview.isEmpty()) "Tsy mbola misy tononkira." else preview,
                    12f,
                    muted
                ).apply {
                    setPadding(0, 12, 0, 12)
                }
            )

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            row.addView(
                button("Vakio", navy, Color.WHITE) {
                    editSong(song)
                },
                actionWeight()
            )

            row.addView(
                button("Projection", gold, navy) {
                    startActivity(
                        Intent(
                            this@MainActivity,
                            ProjectionActivity::class.java
                        )
                            .putExtra("title", song.title)
                            .putExtra("lyrics", song.lyrics)
                    )
                },
                actionWeight()
            )

            row.addView(
                button("Fafao", Color.rgb(245, 235, 235), Color.RED) {
                    android.app.AlertDialog.Builder(this@MainActivity)
                        .setTitle("Hamafa hira?")
                        .setMessage("Hofafana ve ny hira « ${song.title} »?")
                        .setNegativeButton("Tsia", null)
                        .setPositiveButton("Eny") { _, _ ->
                            store.delete(song.id)
                            refresh()
                        }
                        .show()
                },
                actionWeight()
            )

            card.addView(row)

            list.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = 12
                }
            )
        }
    }

    private fun editSong(existing: Song?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 10, 20, 0)
        }

        val title = EditText(this).apply {
            hint = "Lohatenin'ny hira"
            setText(existing?.title ?: "")
        }

        val lyrics = EditText(this).apply {
            hint = "Tononkira"
            minLines = 8
            gravity = Gravity.TOP
            setText(existing?.lyrics ?: "")
        }

        box.addView(title)
        box.addView(lyrics)

        android.app.AlertDialog.Builder(this)
            .setTitle("Tononkira")
            .setView(box)
            .setPositiveButton("Tehirizo") { _, _ ->
                val name = title.text.toString().trim()

                if (name.isNotEmpty()) {
                    store.save(
                        Song(
                            existing?.id ?: System.currentTimeMillis(),
                            name,
                            lyrics.text.toString(),
                            existing?.audioUri
                        )
                    )
                    refresh()
                } else {
                    Toast.makeText(
                        this,
                        "Ampidiro aloha ny lohatenin'ny hira.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Ajanona", null)
            .show()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        val uri = data?.data ?: return

        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {}

        when (requestCode) {
            pickImage -> runOcr(uri)
            pickDoc -> importDocument(uri)
            pickAudio -> Toast.makeText(
                this,
                "Audio voafidy.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun runOcr(uri: Uri) {
        Toast.makeText(
            this,
            "Mamaky ny soratra amin'ny sary...",
            Toast.LENGTH_SHORT
        ).show()

        try {
            val image = InputImage.fromFilePath(this, uri)

            TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
            ).process(image)
                .addOnSuccessListener { result ->

                    val extracted = result.text.trim()

                    if (extracted.isBlank()) {
                        Toast.makeText(
                            this,
                            "Tsy nahita soratra ilay OCR.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnSuccessListener
                    }

                    val box = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(18, 0, 18, 0)
                    }

                    val title = EditText(this).apply {
                        hint = "Lohatenin'ny hira"
                    }

                    val lyrics = EditText(this).apply {
                        setText(extracted)
                        minLines = 10
                        gravity = Gravity.TOP
                    }

                    box.addView(title)
                    box.addView(lyrics)

                    android.app.AlertDialog.Builder(this)
                        .setTitle("Vokatry ny OCR — ahitsio")
                        .setView(box)
                        .setPositiveButton("Tehirizo") { _, _ ->
                            val name = title.text.toString()
                                .trim()
                                .ifBlank {
                                    "Hira ${store.all().size + 1}"
                                }

                            store.save(
                                Song(
                                    System.currentTimeMillis(),
                                    name,
                                    lyrics.text.toString()
                                )
                            )

                            refresh()
                        }
                        .setNegativeButton("Ajanona", null)
                        .show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Tsy nahomby ny OCR: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Tsy azo vakina ilay sary: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun importDocument(uri: Uri) {
        val name = (uri.lastPathSegment ?: "").lowercase()

        try {
            val mime = contentResolver.getType(uri) ?: ""

            when {
                mime.contains("pdf") || name.endsWith(".pdf") -> {
                    val view = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    try {
                        startActivity(view)
                    } catch (_: Exception) {
                        Toast.makeText(
                            this,
                            "Tsy misy PDF reader napetraka.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                mime.contains("wordprocessingml") ||
                name.endsWith(".docx") -> {

                    val documentText =
                        contentResolver.openInputStream(uri)?.use { input ->

                            val zip = ZipInputStream(input)
                            var entry = zip.nextEntry
                            val output = StringBuilder()

                            while (entry != null) {
                                if (entry.name == "word/document.xml") {
                                    val bytes = zip.readBytes()

                                    val factory =
                                        DocumentBuilderFactory.newInstance()

                                    factory.setFeature(
                                        "http://apache.org/xml/features/disallow-doctype-decl",
                                        true
                                    )

                                    val doc = factory
                                        .newDocumentBuilder()
                                        .parse(bytes.inputStream())

                                    val nodes =
                                        doc.getElementsByTagName("w:p")

                                    for (i in 0 until nodes.length) {
                                        val paragraph = nodes.item(i)
                                        val line = StringBuilder()

                                        fun walk(node: org.w3c.dom.Node) {
                                            if (
                                                node.nodeName.endsWith(":t") ||
                                                node.nodeName == "w:t"
                                            ) {
                                                line.append(node.text
