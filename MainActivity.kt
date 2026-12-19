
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

    private val navy = Color.rgb(15, 31, 52)
    private val gold = Color.rgb(218, 179, 105)
    private val paper = Color.rgb(246, 247, 250)
    private val ink = Color.rgb(32, 43, 57)
    private val muted = Color.rgb(112, 123, 137)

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
            if (strokeColor != null) {
                setStroke(1, strokeColor)
            }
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
            textSize = 14f
            setTextColor(textColor)
            gravity = Gravity.CENTER
            setPadding(16, 13, 16, 13)
            setTypeface(null, Typeface.BOLD)
            setBackground(rounded(backgroundColor, 14f))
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

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 22)
            setBackground(rounded(navy, 0f))
        }

        header.addView(
            text("TONONKIRA", 27f, Color.WHITE, true)
        )

        header.addView(
            text("A.P.T.M.  •  Tranombokin-kira", 14f, gold)
        )

        header.addView(
            text(
                "Mitahiry sy mampiseho ny tononkira",
                13f,
                Color.LTGRAY
            ).apply {
                setPadding(0, 8, 0, 0)
            }
        )

        root.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 20)
        }

        search = EditText(this).apply {
            hint = "Mitady hira..."
            textSize = 15f
            isSingleLine = true
            setPadding(15, 12, 15, 12)
            setBackground(rounded(Color.WHITE, 14f, Color.LTGRAY))
        }

        content.addView(
            search,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        search.addTextChangedListener(object :
            android.text.TextWatcher {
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
        })

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 14, 0, 12)
        }

        actions.addView(
            button("＋  Hanampy hira", navy) {
                editSong(null)
            },
            matchParams()
        )

        val row1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 9, 0, 0)
        }

        row1.addView(
            button("Import Word", Color.rgb(45, 105, 155)) {
                pick(PICK_DOCX)
            },
            weightedParams()
        )

        row1.addView(space(8))

        row1.addView(
            button("Import PDF", Color.rgb(45, 105, 155)) {
                pick(PICK_PDF)
            },
            weightedParams()
        )

        actions.addView(row1, matchParams())

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 9, 0, 0)
        }

        row2.addView(
            button("OCR sary", Color.rgb(70, 125, 95)) {
                pick(PICK_IMAGE)
            },
            weightedParams()
        )

        actions.addView(row2, matchParams())

        content.addView(actions)

        content.addView(
            text("LISITRY NY HIRA", 17f, navy, true).apply {
                setPadding(0, 12, 0, 12)
            }
        )

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(list)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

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

    private fun refresh() {
        if (!::list.isInitialized) return

        list.removeAllViews()

        val query = if (::search.isInitialized) {
            search.text.toString().trim()
        } else {
            ""
        }

        val songs = store.all().filter {
            it.title.contains(query, ignoreCase = true) ||
                it.lyrics.contains(query, ignoreCase = true)
        }.sortedBy { it.title.lowercase() }

        if (songs.isEmpty()) {
            list.addView(
                text(
                    if (query.isEmpty())
                        "Mbola tsy misy hira voatahiry."
                    else
                        "Tsy nahitana hira mifanaraka amin'ny fikarohana.",
                    14f,
                    muted
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(12, 30, 12, 30)
                }
            )
            return
        }

        songs.forEach { song ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 15, 16, 15)
                setBackground(rounded(Color.WHITE, 16f))
                elevation = 2f
            }

            card.addView(
                text(song.title, 18f, navy, true)
            )

            val preview = song.lyrics
                .replace("\n", " ")
                .trim()
                .take(120)

            card.addView(
                text(
                    if (preview.isEmpty()) "Tsy mbola misy tononkira."
                    else preview,
                    13f,
                    muted
                ).apply {
                    setPadding(0, 7, 0, 10)
                }
            )

            if (!song.audioUri.isNullOrBlank()) {
                card.addView(
                    text("♪ Misy rakitra audio", 12f, muted)
                        .apply {
                            setPadding(0, 0, 0, 8)
                        }
                )
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                button("Vakio", navy) {
                    showLyrics(song)
                },
                weightedParams()
            )

            row.addView(space(6))

            row.addView(
                button("Projection", Color.rgb(45, 105, 155)) {
                    project(song)
                },
                weightedParams()
            )

            card.addView(row, matchParams())

            val row2 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 0)
            }

            row2.addView(
                button("Hanova", Color.rgb(70, 125, 95)) {
                    editSong(song)
                },
                weightedParams()
            )

            row2.addView(space(6))

            row2.addView(
                button("Audio", Color.rgb(105, 91, 145)) {
                    chooseAudio(song)
                },
                weightedParams()
            )

            row2.addView(space(6))

            row2.addView(
                button("Fafao", Color.rgb(170, 65, 65)) {
                    confirmDelete(song)
                },
                weightedParams()
            )

            card.addView(row2, matchParams())

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 12

            list.addView(card, params)
        }
    }

    private fun showLyrics(song: Song) {
        val body = ScrollView(this)
        val content = TextView(this).apply {
            text = song.lyrics.ifBlank { "Tsy mbola misy tononkira." }
            textSize = 18f
            setTextColor(ink)
            setPadding(20, 15, 20, 15)
            setLineSpacing(8f, 1f)
        }

        body.addView(content)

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
                ).apply {
                    topMargin = 12
                }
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
        } catch (_: Exception) {
            // Tsy ny mpamatsy rakitra rehetra no manohana izany.
        }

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

        val song = store.all().firstOrNull { it.id == id }

        if (song == null) return

        store.save(
            Song(
                song.id,
                song.title,
                song.lyrics,
                uri.toString()
            )
        )

        refresh()

        AlertDialog.Builder(this)
            .setTitle("Audio nampidirina")
            .setMessage("Tafiditra amin'ny hira ${song.title} ny rakitra audio.")
            .setPositiveButton("Hihaino") { _, _ ->
                playAudio(uri)
            }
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
                "Tsy misy application afaka manokatra PDF.",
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

            Toast.makeText(
                this,
                "Mamaky ny soratra amin'ny sary...",
                Toast.LENGTH_SHORT
            ).show()

            recognizer.process(image)
                .addOnSuccessListener { result ->
                    recognizer.close()

                    val extracted = result.text.trim()

                    if (extracted.isBlank()) {
                        Toast.makeText(
                            this,
                            "Tsy nahitana soratra tamin'ilay sary.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        editSong(
                            Song(
                                System.currentTimeMillis(),
                                "",
                                extracted
                            )
                        )
                    }
                }
                .addOnFailureListener {
                    recognizer.close()
                    Toast.makeText(
                        this,
                        "Tsy nahomby ny famakiana sary.",
                        Toast.LENGTH_LONG
                    ).show()
                }
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Tsy afaka mamaky io sary io.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun importDocx(uri: Uri) {
        try {
            val input = contentResolver.openInputStream(uri)
                ?: throw Exception("Tsy afaka mamaky ilay rakitra.")

            val zip = ZipInputStream(input)
            var documentText = ""

            while (true) {
                val entry = zip.nextEntry ?: break

                if (entry.name == "word/document.xml") {
                    val bytes = zip.readBytes()
                    documentText = extractDocxText(bytes)
                    break
                }

                zip.closeEntry()
            }

            zip.close()

            if (documentText.isBlank()) {
                Toast.makeText(
                    this,
                    "Tsy nahitana tononkira tao amin'ilay Word.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            val filename = getFileName(uri)
            val title = filename
                .substringBeforeLast(".")
                .ifBlank { "Hira vaovao" }

            editSong(
                Song(
                    System.currentTimeMillis(),
                    title,
                    documentText
                )
            )

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Tsy nahomby ny import Word: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun extractDocxText(bytes: ByteArray): String {
        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = false

        val builder = factory.newDocumentBuilder()
        val document = builder.parse(ByteArrayInputStream(bytes))

        val paragraphs = document.getElementsByTagName("w:p")
        val output = StringBuilder()

        for (i in 0 until paragraphs.length) {
            val paragraph = paragraphs.item(i)
            val line = StringBuilder()

            fun walk(node: org.w3c.dom.Node) {
                if (
                    node.nodeName.endsWith(":t") ||
                    node.nodeName == "w:t"
                ) {
                    line.append(node.textContent ?: "")
                }

                for (j in 0 until node.childNodes.length) {
                    walk(node.childNodes.item(j))
                }
            }

            walk(paragraph)

            if (line.isNotEmpty()) {
                output.append(line).append('\n')
            }
        }

        return output.toString().trim()
    }

    private fun getFileName(uri: Uri): String {
        var name = "Hira vaovao"

        val cursor = contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    name = it.getString(index) ?: name
                }
            }
        }

        return name
    }
}
