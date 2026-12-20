package mg.aptm.tononkira

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class MainActivity : AppCompatActivity() {

    private lateinit var store: SongStore
    private lateinit var list: LinearLayout
    private lateinit var search: EditText
    private lateinit var countText: TextView

    private val navy = Color.rgb(15, 31, 52)
    private val gold = Color.rgb(218, 179, 105)
    private val paper = Color.rgb(246, 247, 250)
    private val ink = Color.rgb(32, 43, 57)
    private val muted = Color.rgb(112, 123, 137)
    private val blue = Color.rgb(45, 105, 155)
    private val green = Color.rgb(70, 125, 95)
    private val red = Color.rgb(170, 65, 65)
    private val purple = Color.rgb(105, 91, 145)

    private var selectedSongId: Long? = null

    companion object {
        private const val PICK_IMAGE = 101
        private const val PICK_DOCX = 102
        private const val PICK_AUDIO = 103
        private const val PICK_PDF = 104
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SongStore(this)
        buildUi()
        refresh()
    }

    private fun rounded(
        color: Int,
        radius: Float = 16f,
        strokeColor: Int? = null
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            if (strokeColor != null) setStroke(1, strokeColor)
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = ink,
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
        label: String,
        backgroundColor: Int,
        textColor: Int = Color.WHITE,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(textColor)
            gravity = Gravity.CENTER
            setPadding(10, 13, 10, 13)
            setTypeface(null, Typeface.BOLD)
            setBackground(rounded(backgroundColor, 13f))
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

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(23, 30, 23, 25)
            setBackground(rounded(navy, 0f))
        }

        header.addView(text("A.P.T.M.", 13f, gold, true))
        header.addView(
            text("TONONKIRA", 29f, Color.WHITE, true).apply {
                setPadding(0, 5, 0, 3)
            }
        )
        header.addView(text("Tranombokin-kira", 16f, gold, true))
        header.addView(
            text("Mitahiry • Mamaky • Mampiseho", 13f, Color.LTGRAY)
                .apply { setPadding(0, 12, 0, 0) }
        )

        content.addView(header, matchParams())

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 19, 18, 25)
        }

        val countCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 15, 17, 15)
            setBackground(rounded(Color.WHITE, 16f))
            elevation = 2f
        }

        countCard.addView(text("TRANOMBOKIN-KIRA", 11f, muted, true))

        countText = text("0 hira voatahiry", 20f, navy, true).apply {
            setPadding(0, 5, 0, 0)
        }

        countCard.addView(countText)
        main.addView(countCard, matchParams())

        main.addView(
            text("Fikarohana", 15f, navy, true).apply {
                setPadding(2, 20, 0, 8)
            }
        )

        search = EditText(this).apply {
            hint = "⌕  Mitady hira na teny..."
            textSize = 15f
            isSingleLine = true
            setPadding(16, 13, 16, 13)
            setTextColor(ink)
            setHintTextColor(muted)
            setBackground(
                rounded(Color.WHITE, 14f, Color.rgb(225, 229, 235))
            )
        }

        main.addView(search, matchParams())

        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                refresh()
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        main.addView(
            button("＋   HANAMPY HIRA VAOVAO", navy) {
                editSong(null)
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15
            }
        )

        // HIRA IOMBONANA
        main.addView(
            button("♫   HIRA IOMBONANA", green) {
                showSharedSongs()
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 9
            }
        )

        main.addView(
            text("FAMPIDIRANA TONONKIRA", 13f, navy, true).apply {
                setPadding(2, 24, 0, 10)
            }
        )

        val importRow1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        importRow1.addView(
            button("▤  Word", blue) { pick(PICK_DOCX) },
            weightedParams()
        )
        importRow1.addView(space(8))
        importRow1.addView(
            button("▤  PDF", blue) { pick(PICK_PDF) },
            weightedParams()
        )

        main.addView(importRow1, matchParams())

        val importRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 0)
        }

        importRow2.addView(
            button("▧  OCR SARY", green) { pick(PICK_IMAGE) },
            matchParams()
        )

        main.addView(importRow2, matchParams())

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(2, 27, 2, 12)
        }

        section.addView(
            text("LISITRY NY HIRA", 17f, navy, true),
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        section.addView(text("A.P.T.M.", 11f, muted, true))
        main.addView(section, matchParams())

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        main.addView(list, matchParams())
        content.addView(main, matchParams())
        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun matchParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun weightedParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )
    }

    private fun space(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, 1)
        }
    }

    // Maka ireo hira neken'ny administrateur ao Supabase
    private fun showSharedSongs() {
        val loading = AlertDialog.Builder(this)
            .setTitle("HIRA IOMBONANA")
            .setMessage("Mitady ireo hira neken'ny administrateur...")
            .setCancelable(false)
            .create()

        loading.show()

        SupabaseApi.getApprovedSongs { songs, error ->
            if (isFinishing || isDestroyed) {
                if (loading.isShowing) loading.dismiss()
                return@getApprovedSongs
            }

            if (loading.isShowing) loading.dismiss()

            if (error != null) {
                Toast.makeText(
                    this@MainActivity,
                    "Tsy afaka naka hira iombonana: $error",
                    Toast.LENGTH_LONG
                ).show()
                return@getApprovedSongs
            }

            if (songs.isNullOrEmpty()) {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("HIRA IOMBONANA")
                    .setMessage("Mbola tsy misy hira neken'ny administrateur.")
                    .setPositiveButton("Akatona", null)
                    .show()
                return@getApprovedSongs
            }

            val titles = songs.map { it.title }.toTypedArray()

            AlertDialog.Builder(this@MainActivity)
                .setTitle("HIRA IOMBONANA")
                .setItems(titles) { _, position ->
                    val selected = songs[position]
                    val song = Song(
                        id = 0L,
                        title = selected.title,
                        lyrics = selected.lyrics
                    )
                    showLyrics(song)
                }
                .setNegativeButton("Akatona", null)
                .show()
        }
    }

    private fun refresh() {
        if (!::list.isInitialized) return

        list.removeAllViews()

        val query = if (::search.isInitialized) {
            search.text.toString().trim()
        } else ""

        val allSongs = store.all()

        if (::countText.isInitialized) {
            countText.text = "${allSongs.size} hira voatahiry"
        }

        val songs = allSongs.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.lyrics.contains(query, ignoreCase = true)
        }.sortedBy { it.title.lowercase() }

        if (songs.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(20, 35, 20, 35)
                setBackground(rounded(Color.WHITE, 16f))
            }

            empty.addView(text("♫", 34f, gold, true))

            empty.addView(
                text(
                    if (query.isEmpty())
                        "Mbola tsy misy hira voatahiry."
                    else
                        "Tsy nahitana hira mifanaraka amin'ny fikarohana.",
                    14f,
                    muted
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, 10, 0, 0)
                }
            )

            list.addView(empty)
            return
        }

        songs.forEachIndexed { index, song ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                setBackground(rounded(Color.WHITE, 17f))
                elevation = 2f
            }

            card.addView(text("HIRA ${index + 1}", 10f, gold, true))

            card.addView(
                text(song.title, 18f, navy, true).apply {
                    setPadding(0, 5, 0, 0)
                }
            )

            val preview = song.lyrics
                .replace("\n", " ")
                .trim()
                .take(110)

            card.addView(
                text(
                    if (preview.isEmpty())
                        "Tsy mbola misy tononkira."
                    else
                        preview + if (song.lyrics.length > 110) "..." else "",
                    13f,
                    muted
                ).apply {
                    setPadding(0, 8, 0, 10)
                }
            )

            if (!song.audioUri.isNullOrBlank()) {
                card.addView(
                    text("♪  Misy rakitra audio mifandray", 12f, green)
                        .apply { setPadding(0, 0, 0, 9) }
                )
            }

            val row1 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            row1.addView(
                button("Vakio", navy) { showLyrics(song) },
                weightedParams()
            )
            row1.addView(space(7))
            row1.addView(
                button("Projection", blue) { project(song) },
                weightedParams()
            )

            card.addView(row1, matchParams())

            val row2 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 0)
            }

            row2.addView(
                button("Hanova", green) { editSong(song) },
                weightedParams()
            )
            row2.addView(space(6))
            row2.addView(
                button("Audio", purple) { chooseAudio(song) },
                weightedParams()
            )
            row2.addView(space(6))
            row2.addView(
                button("Fafao", red) { confirmDelete(song) },
                weightedParams()
            )

            card.addView(row2, matchParams())

            val params = matchParams().apply {
                bottomMargin = 13
            }

            list.addView(card, params)
        }
    }

    private fun showLyrics(song: Song) {
        val content = TextView(this).apply {
            text = song.lyrics.ifBlank {
                "Tsy mbola misy tononkira."
            }
            textSize = 20f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
            setPadding(22, 22, 22, 22)
            setLineSpacing(10f, 1.15f)
            gravity = Gravity.START
            setTextIsSelectable(true)
        }

        val body = ScrollView(this).apply {
            setBackgroundColor(Color.WHITE)
            isFillViewport = true
            addView(
                content,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        AlertDialog.Builder(this)
            .setTitle(song.title)
            .setView(body)
            .setPositiveButton("Akatona", null)
            .setNeutralButton("Projection") { _, _ ->
                project(song)
            }
            .show()
    }

    private fun project(song: Song) {
        val intent = Intent(this, ProjectionActivity::class.java)
        intent.putExtra("title", song.title)
        intent.putExtra("lyrics", song.lyrics)
        startActivity(intent)
    }

    private fun editSong(song: Song?) {
        val titleInput = EditText(this).apply {
            hint = "Lohatenin'ny hira"
            textSize = 16f
            setSingleLine(true)
            setText(song?.title ?: "")
        }

        val lyricsInput = EditText(this).apply {
            hint = "Soraty eto ny tononkira..."
            textSize = 16f
            gravity = Gravity.TOP
            minLines = 8
            setText(song?.lyrics ?: "")
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 8, 20, 8)
            addView(titleInput, matchParams())
            addView(
                lyricsInput,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    280
                ).apply { topMargin = 12 }
            )
        }

        AlertDialog.Builder(this)
            .setTitle(if (song == null) "Hanampy hira" else "Hanova hira")
            .setView(container)
            .setNegativeButton("Hiverina", null)
            .setPositiveButton("Tehirizo", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {
                            val title = titleInput.text.toString().trim()
                            val lyrics = lyricsInput.text.toString().trim()

                            if (title.isBlank()) {
                                titleInput.error = "Ilaina ny lohateny"
                                return@setOnClickListener
                            }

                            val newSong = Song(
                                id = song?.id ?: System.currentTimeMillis(),
                                title = title,
                                lyrics = lyrics,
                                audioUri = song?.audioUri
                            )

                            store.save(newSong)
                            selectedSongId = newSong.id
                            dismiss()
                            refresh()

                            Toast.makeText(
                                this@MainActivity,
                                "Voatahiry ny hira.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
                show()
            }
    }

    private fun confirmDelete(song: Song) {
        AlertDialog.Builder(this)
            .setTitle("Hamafa hira?")
            .setMessage("Ho fafana ny hira « ${song.title} ».")
            .setNegativeButton("Tsia", null)
            .setPositiveButton("Eny, fafao") { _, _ ->
                store.delete(song.id)
                refresh()
                Toast.makeText(
                    this,
                    "Voafafa ny hira.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun pick(type: Int) {
        val mime = when (type) {
            PICK_IMAGE -> "image/*"
            PICK_DOCX -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            PICK_AUDIO -> "audio/*"
            PICK_PDF -> "application/pdf"
            else -> "*/*"
        }

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            setType(mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }

        startActivityForResult(intent, type)
    }

    private fun chooseAudio(song: Song) {
        selectedSongId = song.id
        pick(PICK_AUDIO)
    }

    @Deprecated("Deprecated in Android API, kept for compatibility")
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
            PICK_IMAGE -> runOcr(uri)
            PICK_DOCX -> importDocx(uri)
            PICK_AUDIO -> attachAudio(uri)
            PICK_PDF -> openPdf(uri)
        }
    }

    private fun attachAudio(uri: Uri) {
        val id = selectedSongId

        if (id == null) {
            Toast.makeText(
                this,
                "Safidio aloha ny hira hampifandraisana audio.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val song = store.all().firstOrNull { it.id == id } ?: return

        store.save(
            Song(song.id, song.title, song.lyrics, uri.toString())
        )

        refresh()

        AlertDialog.Builder(this)
            .setTitle("Audio nampidirina")
            .setMessage("Tafiditra amin'ny hira ${song.title} ny rakitra audio.")
            .setPositiveButton("Hihaino") { _, _ -> playAudio(uri) }
            .setNegativeButton("Akatona", null)
            .show()
    }

    private fun playAudio(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "audio/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Tsy nahita application afaka mamaky audio.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openPdf(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Tsy nahita application afaka mamaky PDF.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun runOcr(uri: Uri) {
        try {
            val image = InputImage.fromFilePath(this, uri)
            val recognizer = TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
            )

            recognizer.process(image)
                .addOnSuccessListener { result ->
                    val lyrics = result.text.trim()

                    if (lyrics.isBlank()) {
                        Toast.makeText(
                            this,
                            "Tsy nahitana soratra tamin'ilay sary.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        editSong(
                            Song(
                                id = System.currentTimeMillis(),
                                title = "Hira vaovao",
                                lyrics = lyrics
                            )
                        )
                    }

                    recognizer.close()
                }
                .addOnFailureListener {
                    recognizer.close()
                    Toast.makeText(
                        this,
                        "Tsy nahomby ny famakiana ilay sary.",
                        Toast.LENGTH_LONG
                    ).show()
                }
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Tsy afaka manokatra ilay sary.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun importDocx(uri: Uri) {
        try {
            val input = contentResolver.openInputStream(uri)
                ?: throw Exception("Tsy afaka mamaky ilay fichier.")

            val bytes = input.use { it.readBytes() }
            val zip = ZipInputStream(ByteArrayInputStream(bytes))

            var documentXml: String? = null

            zip.use { stream ->
                var entry = stream.nextEntry

                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        documentXml = stream.readBytes().toString(Charsets.UTF_8)
                        break
                    }

                    stream.closeEntry()
                    entry = stream.nextEntry
                }
            }

            if (documentXml == null) {
                throw Exception("Tsy nahitana tononkira tao amin'ilay Word.")
            }

            val factory = DocumentBuilderFactory.newInstance()
            factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
            )
            factory.setFeature(
                "http://xml.org/sax/features/external-general-entities",
                false
            )
            factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false
            )

            val builder = factory.newDocumentBuilder()
            val document = builder.parse(
                ByteArrayInputStream(
                    documentXml!!.toByteArray(Charsets.UTF_8)
                )
            )

            val paragraphs = document.getElementsByTagName("w:p")
            val lines = mutableListOf<String>()

            for (i in 0 until paragraphs.length) {
                val paragraph = paragraphs.item(i)
                val children = paragraph.childNodes
                val line = StringBuilder()

                fun collectText(node: org.w3c.dom.Node) {
                    if (
                        node.nodeType == org.w3c.dom.Node.ELEMENT_NODE &&
                        (node.localName == "t" || node.nodeName == "w:t")
                    ) {
                        line.append(node.textContent)
                    } else {
                        val childNodes = node.childNodes
                        for (j in 0 until childNodes.length) {
                            collectText(childNodes.item(j))
                        }
                    }
                }

                for (j in 0 until children.length) {
                    collectText(children.item(j))
                }

                lines.add(line.toString())
            }

            val lyrics = lines.joinToString("\n").trim()

            if (lyrics.isBlank()) {
                throw Exception("Tsy misy tononkira azo alaina tao amin'ilay Word.")
            }

            editSong(
                Song(
                    id = System.currentTimeMillis(),
                    title = "Hira vaovao",
                    lyrics = lyrics
                )
            )

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Tsy nahomby ny fampidirana Word: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
