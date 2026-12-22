package com.hograna.liga.domain.usecase

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.hograna.liga.core.settings.SettingsDataStore
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.repository.TournamentRepository
import com.hograna.liga.domain.model.MatchPosterBackground
import com.hograna.liga.ui.matches.MatchShareUiModel
import com.hograna.liga.ui.matches.StatEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class ShareMatchGraphicUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: TournamentRepository,
    private val settingsDataStore: SettingsDataStore
) {

    suspend fun share(
        matchId: Long,
        backgroundUri: String? = null,
        background: MatchPosterBackground? = null
    ) {
        val (shareFile, captionText) = withContext(Dispatchers.IO) {
            val match = repository.getMatchById(matchId)
                ?: throw IllegalArgumentException("No se encontró el partido")
            check(match.status == "COMPLETED") { "Solo se pueden compartir partidos completados" }

            val awayTeamId = match.awayTeamId
                ?: throw IllegalStateException("El partido no tiene un equipo visitante")
            val teams = repository.getAllTeamsSuspend().associateBy { it.id }
            val homeTeam = teams[match.homeTeamId]
                ?: throw IllegalStateException("No se encontró el equipo local")
            val awayTeam = teams[awayTeamId]
                ?: throw IllegalStateException("No se encontró el equipo visitante")
            val events = repository.getPlayerEventsForMatchSuspend(matchId)

            val model = MatchShareUiModel(
                tournamentName = TOURNAMENT_NAME,
                homeTeamName = homeTeam.name,
                homeBadge = homeTeam.crestUri,
                awayTeamName = awayTeam.name,
                awayBadge = awayTeam.crestUri,
                homeScore = match.homeGoals,
                awayScore = match.awayGoals,
                homeScorers = events.statEntries(homeTeam.id, "GOAL"),
                awayScorers = events.statEntries(awayTeam.id, "GOAL"),
                homeAssists = events.statEntries(homeTeam.id, "ASSIST"),
                awayAssists = events.statEntries(awayTeam.id, "ASSIST"),
                homeSaves = events.statEntries(homeTeam.id, "SAVE"),
                awaySaves = events.statEntries(awayTeam.id, "SAVE"),
                mvpName = match.mvpPlayerName ?: "—",
                mvpRating = match.mvpRating ?: 0.0
            )

            val settings = settingsDataStore.settingsFlow.first()
            val savedMatchBg = match.customPosterBgUri
            val resolvedPreset = background ?: when {
                savedMatchBg == "preset:CHAMPIONS" -> MatchPosterBackground.CHAMPIONS
                savedMatchBg == "preset:STADIUM" -> MatchPosterBackground.STADIUM
                else -> MatchPosterBackground.entries.firstOrNull {
                    it.name == settings.matchPosterPreset
                } ?: MatchPosterBackground.STADIUM
            }
            val resolvedCustomUri = backgroundUri ?: when {
                !savedMatchBg.isNullOrBlank() && !savedMatchBg.startsWith("preset:") -> savedMatchBg
                savedMatchBg == null -> settings.matchPosterBackgroundUri
                else -> null
            }

            val backgroundBitmap = resolvedCustomUri
                ?.let { runCatching { loadBitmap(it, 1080, 1080) }.getOrNull() }
            val homeCrest = loadBitmap(model.homeBadge, 200, 200)
            val awayCrest = loadBitmap(model.awayBadge, 200, 200)

            val bitmap = try {
                renderMatchGraphic(model, match.matchdayOrRound, homeCrest, awayCrest, backgroundBitmap, resolvedPreset)
            } finally {
                backgroundBitmap?.recycle()
                homeCrest?.recycle()
                awayCrest?.recycle()
            }

            val file = File(context.cacheDir, "shares/match_${matchId}.png").apply {
                parentFile?.mkdirs()
            }
            try {
                FileOutputStream(file).use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                        "No se pudo codificar la imagen del partido"
                    }
                }
            } finally {
                bitmap.recycle()
            }
            file to buildCaption(model, match.matchdayOrRound)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", shareFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, captionText)
            clipData = ClipData.newUri(context.contentResolver, "Resumen del partido", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, "Compartir partido")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun List<MatchPlayerEventEntity>.statEntries(teamId: Long, type: String): List<StatEntry> =
        filter { it.eventType == type && it.teamId == teamId }
            .map { StatEntry(it.playerName, it.count) }

    private suspend fun loadBitmap(data: String?, width: Int, height: Int): Bitmap? {
        if (data.isNullOrBlank()) return null
        val result = runCatching {
            context.imageLoader.execute(
                ImageRequest.Builder(context)
                    .data(data)
                    .size(width, height)
                    .allowHardware(false)
                    .build()
            )
        }.getOrNull()
        val success = result as? SuccessResult ?: return null
        return runCatching {
            success.drawable.toBitmap(width, height, Bitmap.Config.ARGB_8888)
        }.getOrNull()
    }

    private fun buildCaption(model: MatchShareUiModel, round: Int): String {
        fun block(title: String, icon: String, home: List<StatEntry>, away: List<StatEntry>): String {
            val homeLine = home.takeIf { it.isNotEmpty() }
                ?.joinToString(", ") { "${it.playerName} (${it.count})" } ?: "—"
            val awayLine = away.takeIf { it.isNotEmpty() }
                ?.joinToString(", ") { "${it.playerName} (${it.count})" } ?: "—"
            return "$icon $title\n• ${model.homeTeamName}: $homeLine\n• ${model.awayTeamName}: $awayLine"
        }

        return buildString {
            appendLine("🏆 ${model.tournamentName} — Jornada $round")
            appendLine()
            appendLine("${model.homeTeamName} ${model.homeScore} - ${model.awayScore} ${model.awayTeamName}")
            appendLine()
            appendLine(block("GOLEADORES", "⚽", model.homeScorers, model.awayScorers))
            appendLine()
            appendLine(block("ASISTIDORES", "👟", model.homeAssists, model.awayAssists))
            appendLine()
            appendLine(block("PARADAS", "🧤", model.homeSaves, model.awaySaves))
            appendLine()
            append("⭐ MVP: ${model.mvpName} — ${"%.1f".format(model.mvpRating)}")
        }
    }

    private fun renderMatchGraphic(
        model: MatchShareUiModel,
        round: Int,
        homeCrest: Bitmap?,
        awayCrest: Bitmap?,
        backgroundBitmap: Bitmap?,
        background: MatchPosterBackground
    ): Bitmap {
        val width = 1080
        val margin = 56f
        val gap = 40f
        val boxWidth = (width - margin * 2 - gap) / 2f
        val boxPadding = 18f
        val entryPaint = textPaint(24f, Color.WHITE, Typeface.DEFAULT)
        val lineHeight = 32f

        val categories = listOf(
            Category("GOLEADORES", "⚽", model.homeScorers, model.awayScorers),
            Category("ASISTIDORES", "👟", model.homeAssists, model.awayAssists),
            Category("PARADAS", "🧤", model.homeSaves, model.awaySaves)
        )

        // ---- Measure pass ----
        var cursor = 392f
        val layouts = categories.map { category ->
            val labelY = cursor
            val boxTop = labelY + 18f
            val leftHeight = measureBox(category.home, category.icon, entryPaint, boxWidth - boxPadding * 2, lineHeight, boxPadding)
            val rightHeight = measureBox(category.away, category.icon, entryPaint, boxWidth - boxPadding * 2, lineHeight, boxPadding)
            val boxHeight = maxOf(leftHeight, rightHeight)
            val layout = CategoryLayout(labelY, boxTop, boxHeight, boxTop + boxHeight + 34f)
            cursor = layout.nextY
            layout
        }

        val footerTop = cursor + 26f
        val footerHeight = 150f
        val height = 1350
        val contentBottom = footerTop + footerHeight + margin
        val contentScale = ((height - margin * 2) / contentBottom).coerceAtMost(1f)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBackground(canvas, width, height, backgroundBitmap, background)
        drawFrame(canvas, width, height)
        canvas.save()
        canvas.scale(contentScale, contentScale)

        // ---- Header ----
        val titlePaint = textPaint(26f, Color.WHITE, Typeface.DEFAULT_BOLD)
        titlePaint.textAlign = Paint.Align.CENTER
        canvas.drawText(model.tournamentName.uppercase(), width / 2f, 74f, titlePaint)

        val roundPaint = textPaint(20f, CYAN, Typeface.DEFAULT)
        roundPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("JORNADA $round", width / 2f, 106f, roundPaint)

        drawCrest(canvas, homeCrest, RectF(150f, 130f, 330f, 310f))
        drawCrest(canvas, awayCrest, RectF(750f, 130f, 930f, 310f))

        val teamPaint = textPaint(30f, Color.WHITE, Typeface.DEFAULT_BOLD)
        teamPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(fitText(model.homeTeamName.uppercase(), teamPaint, 320f), 240f, 350f, teamPaint)
        canvas.drawText(fitText(model.awayTeamName.uppercase(), teamPaint, 320f), 840f, 350f, teamPaint)

        val scorePaint = textPaint(96f, Color.WHITE, Typeface.DEFAULT_BOLD)
        scorePaint.textAlign = Paint.Align.CENTER
        scorePaint.setShadowLayer(18f, 0f, 0f, CYAN)
        canvas.drawText("${model.homeScore} - ${model.awayScore}", width / 2f, 260f, scorePaint)
        scorePaint.clearShadowLayer()

        // ---- Body ----
        categories.forEachIndexed { index, category ->
            val layout = layouts[index]
            val labelPaint = textPaint(22f, CYAN, Typeface.DEFAULT_BOLD)
            labelPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(category.label, width / 2f, layout.labelY, labelPaint)

            drawStatBox(
                canvas = canvas,
                entries = category.home,
                icon = category.icon,
                rect = RectF(margin, layout.boxTop, margin + boxWidth, layout.boxTop + layout.boxHeight),
                entryPaint = entryPaint,
                lineHeight = lineHeight,
                padding = boxPadding
            )
            drawStatBox(
                canvas = canvas,
                entries = category.away,
                icon = category.icon,
                rect = RectF(
                    width - margin - boxWidth,
                    layout.boxTop,
                    width - margin,
                    layout.boxTop + layout.boxHeight
                ),
                entryPaint = entryPaint,
                lineHeight = lineHeight,
                padding = boxPadding
            )
        }

        // ---- Footer (MVP) ----
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 110f, footerTop, width / 2f + 110f, footerTop, dividerPaint)

        val mvpTitlePaint = textPaint(30f, GOLD, Typeface.DEFAULT_BOLD)
        mvpTitlePaint.textAlign = Paint.Align.CENTER
        canvas.drawText("MVP", width / 2f, footerTop + 44f, mvpTitlePaint)

        val mvpPaint = textPaint(40f, Color.WHITE, Typeface.DEFAULT_BOLD)
        mvpPaint.textAlign = Paint.Align.CENTER
        val mvpLine = "${model.mvpName}  ${"%.1f".format(model.mvpRating)} ⭐"
        canvas.drawText(fitText(mvpLine, mvpPaint, width - margin * 2), width / 2f, footerTop + 100f, mvpPaint)
        canvas.restore()

        return bitmap
    }

    private fun measureBox(
        entries: List<StatEntry>,
        icon: String,
        paint: Paint,
        maxWidth: Float,
        lineHeight: Float,
        padding: Float
    ): Float {
        if (entries.isEmpty()) return 76f
        val lines = entries.sumOf { entry ->
            wrapText(entryLabel(entry, icon), paint, maxWidth).size
        }
        return (lines * lineHeight + padding * 2).coerceAtLeast(76f)
    }

    private fun drawStatBox(
        canvas: Canvas,
        entries: List<StatEntry>,
        icon: String,
        rect: RectF,
        entryPaint: Paint,
        lineHeight: Float,
        padding: Float
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 10, 24, 40)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 0, 180, 216)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val radius = 14f
        canvas.drawRoundRect(rect, radius, radius, fillPaint)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        if (entries.isEmpty()) {
            val emptyPaint = textPaint(24f, Color.GRAY, Typeface.DEFAULT)
            emptyPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("—", rect.centerX(), rect.centerY() + 8f, emptyPaint)
            return
        }

        var baseline = rect.top + padding + 24f
        entries.forEach { entry ->
            val lines = wrapText(entryLabel(entry, icon), entryPaint, rect.width() - padding * 2)
            lines.forEach { line ->
                canvas.drawText(line, rect.left + padding, baseline, entryPaint)
                baseline += lineHeight
            }
        }
    }

    private fun entryLabel(entry: StatEntry, icon: String): String =
        entry.playerName + iconSuffix(entry.count, icon)

    private fun iconSuffix(count: Int, icon: String): String {
        val safeCount = count.coerceAtLeast(1)
        val icons = icon.repeat(safeCount.coerceAtMost(MAX_ICONS))
        return if (safeCount > 1) " $icons ($safeCount)" else " $icons"
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (maxWidth <= 0f) return listOf(text)
        val lines = mutableListOf<String>()
        var remaining = text.trim()
        while (remaining.isNotEmpty() && lines.size < MAX_LINES_PER_ENTRY) {
            val count = paint.breakText(remaining, true, maxWidth, null).coerceAtLeast(1)
            lines += remaining.substring(0, count).trimEnd()
            remaining = remaining.substring(count).trimStart()
        }
        return lines.ifEmpty { listOf("—") }
    }

    private fun fitText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun drawCrest(canvas: Canvas, bitmap: Bitmap?, bounds: RectF) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (bitmap == null) {
            paint.color = Color.argb(90, 255, 255, 255)
            canvas.drawCircle(bounds.centerX(), bounds.centerY(), bounds.width() / 2f, paint)
            return
        }
        val circle = Path().apply {
            addCircle(bounds.centerX(), bounds.centerY(), bounds.width() / 2f, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(circle)
        canvas.drawBitmap(bitmap, null, bounds, paint)
        canvas.restore()
    }

    private fun drawBackground(
        canvas: Canvas,
        width: Int,
        height: Int,
        image: Bitmap?,
        background: MatchPosterBackground
    ) {
        if (image != null) {
            canvas.drawBitmap(
                image,
                null,
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                Paint(Paint.ANTI_ALIAS_FLAG)
            )
            canvas.drawRect(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                Paint().apply { color = Color.argb(150, 0, 0, 0) }
            )
            return
        }

        val colors = when (background) {
            MatchPosterBackground.STADIUM -> intArrayOf(
                Color.parseColor("#0B1020"),
                Color.parseColor("#1E293B"),
                Color.parseColor("#070B14")
            )
            MatchPosterBackground.CHAMPIONS -> intArrayOf(
                Color.parseColor("#081B4B"),
                Color.parseColor("#173B75"),
                Color.parseColor("#101631")
            )
        }
        canvas.drawRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(), colors, null, Shader.TileMode.CLAMP
                )
            }
        )

        // Geometric glints
        val glint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(28, 0, 180, 216)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(width * 0.12f, height * 0.16f, width * 0.28f, glint)
        canvas.drawCircle(width * 0.92f, height * 0.82f, width * 0.22f, glint)
        canvas.drawLine(0f, height * 0.34f, width.toFloat(), height * 0.2f, glint)
    }

    private fun drawFrame(canvas: Canvas, width: Int, height: Int) {
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 0, 180, 216)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val inset = 22f
        canvas.drawRoundRect(
            RectF(inset, inset, width - inset, height - inset),
            18f,
            18f,
            framePaint
        )
    }

    private fun textPaint(size: Float, color: Int, typeface: Typeface): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            this.typeface = typeface
        }

    private data class Category(
        val label: String,
        val icon: String,
        val home: List<StatEntry>,
        val away: List<StatEntry>
    )

    private data class CategoryLayout(
        val labelY: Float,
        val boxTop: Float,
        val boxHeight: Float,
        val nextY: Float
    )

    private companion object {
        const val TOURNAMENT_NAME = "Liga Hog Rana"
        const val MAX_ICONS = 3
        const val MAX_LINES_PER_ENTRY = 3
        val CYAN = Color.parseColor("#00B4D8")
        val GOLD = Color.parseColor("#FFD700")
    }
}
