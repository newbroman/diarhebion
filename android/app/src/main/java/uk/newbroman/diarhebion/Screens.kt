package uk.newbroman.diarhebion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val SITE = "https://newbroman.github.io/diarhebion/"
private val gap = 10.dp
private val link = Regex("<a href=\"([^\"]+)\">(.*?)</a>")

/** Buttons side by side where they fit, below each other where they do not. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Buttons(modifier: Modifier = Modifier, content: @Composable () -> Unit) = FlowRow(
    modifier.fillMaxWidth(), Arrangement.spacedBy(gap), Arrangement.spacedBy(gap)
) { content() }

/** Two buttons of the same width, side by side; with very large text one below the other. */
@Composable
private fun Two(first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit, always: Boolean = false) {
    if (always || LocalDensity.current.fontScale < 1.5f) Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(gap)) {
        first(Modifier.weight(1f).fillMaxHeight()); second(Modifier.weight(1f).fillMaxHeight())
    } else Column(verticalArrangement = Arrangement.spacedBy(gap)) { first(Modifier.fillMaxWidth()); second(Modifier.fillMaxWidth()) }
}

@Composable
private fun Star(on: Boolean, change: () -> Unit) {
    val name = texts["favourite"]
    Box(
        Modifier.size(48.dp).toggleable(on, role = Role.Checkbox) { change() }.semantics { contentDescription = name },
        Alignment.Center
    ) { Icon(painterResource(if (on) R.drawable.ic_star else R.drawable.ic_star_outline), null, Modifier.size(28.dp), if (on) inks.brandText else inks.soft) }
}

@Composable
fun Learn(model: AppModel, phone: Phone) {
    val t = texts; val i = model.at; val p = model.proverbs[i]; val m = t.meanings[i]
    Play(model, phone, {
        Two({ Press(t["back"], { model.step(-1) }, it) }, { Press(t["next"], { model.step(1) }, it, Kind.GO) }, always = true)
    }) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Press(t["allProverbs"], { model.show(Page.LIST) }, Modifier.weight(1f, false))
            Say(t.outOf(i + 1, model.proverbs.size), Modifier.padding(start = 12.dp), color = inks.soft)
        }
        Spacer(Modifier.height(gap))
        Card {
            Row {
                Say(welsh(p.cy), Modifier.weight(1f).padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite; heading() }, Type.welsh)
                Star(i in model.favourites) { model.favourite(i) }
            }
            Say(buildAnnotatedString { append(t["sayIt"]); append(guide(p, t, i)) }, Modifier.padding(top = 6.dp, bottom = 12.dp), color = inks.brandText)
            Say(t.quote(m.t), style = Type.meaning)
            Aside(t["literally"] + m.lit, Modifier.padding(top = 6.dp))
            HorizontalDivider(Modifier.padding(vertical = 14.dp), color = inks.soft.copy(alpha = .5f))
            Say(t["means"] + m.mean)
            Buttons(Modifier.padding(top = 14.dp)) {
                Press(t["hear"], { model.hear(i) }, kind = Kind.SOUND)
                Press(t["slow"], { model.hear(i, true) })
            }
            Buttons(Modifier.padding(top = gap)) {
                when (model.voice) {
                    Voice.RECORDING -> Press("■  " + t["stopRec"], model::endRecording, kind = Kind.WRONG)
                    Voice.NONE -> Press(t["record"], phone::record)
                    Voice.READY -> {
                        Press(t["compare"], model::compare, kind = Kind.SOUND)
                        Press(t["playMine"], model::mine)
                        Press(t["recordAgain"], phone::record)
                    }
                }
            }
            if (model.voice != Voice.NONE) Say(
                t[if (model.voice == Voice.RECORDING) "recNow" else "recHint"],
                Modifier.padding(top = gap).semantics { liveRegion = LiveRegionMode.Polite }, Type.small, inks.soft
            )
        }
        Say(t["sounds"], Modifier.padding(top = 14.dp), Type.small, inks.soft)
        Say(t["spell"], Modifier.padding(top = 8.dp), Type.small, inks.soft)
    }
}

@Composable
fun ProverbList(model: AppModel) {
    val t = texts; val focus = LocalFocusManager.current
    val found = remember(model.search, model.onlyFavourites, model.favourites, t) { model.found() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 14.dp)) {
            item {
                Press(t["close"], { model.show(Page.PLAY) })
                Say(t["allProverbs"], Modifier.padding(top = 16.dp, bottom = 8.dp).semantics { heading() }, Type.heading, inks.brandText)
                OutlinedTextField(
                    model.search, { model.search = it }, Modifier.fillMaxWidth(), textStyle = Type.body, singleLine = true,
                    label = { Say(t["search"]) }, shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions { focus.clearFocus() },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = inks.brandText, unfocusedBorderColor = inks.line, focusedLabelColor = inks.brandText,
                        unfocusedLabelColor = inks.soft, cursorColor = inks.brandText, focusedContainerColor = inks.card, unfocusedContainerColor = inks.card
                    )
                )
                Spacer(Modifier.height(gap))
                Choice(t["everyOne"], t["favourites"], model.onlyFavourites) { model.onlyFavourites = it }
                Say(
                    if (found.isNotEmpty()) t.outOf(found.size, model.proverbs.size)
                    else t[if (model.onlyFavourites && model.favourites.isEmpty()) "noFavourites" else "noneFound"],
                    Modifier.padding(vertical = gap).semantics { liveRegion = LiveRegionMode.Polite }, Type.small, inks.soft
                )
            }
            items(found, key = { it }) { i ->
                HorizontalDivider(color = inks.soft.copy(alpha = .5f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).clickable(role = Role.Button) { model.open(i) }.padding(vertical = 8.dp), Arrangement.Center) {
                        Say(welsh(model.proverbs[i].cy), style = Type.welsh.copy(fontSize = Type.heading.fontSize, lineHeight = Type.heading.lineHeight))
                        Say(t.meanings[i].t, color = inks.soft)
                    }
                    Star(i in model.favourites) { model.favourite(i) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Cards(model: AppModel, phone: Phone) = Play(model, phone) {
    model.moves // drawn again after each move
    val t = texts; val i = model.pack.cards.firstOrNull(); val c = inks
    FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Arrangement.spacedBy(gap)) {
        Column(Modifier.padding(end = 12.dp)) {
            if (i != null) Say(t.fill("left", "n" to model.pack.cards.size), style = Type.button)
            Say(t.fill("known", "a" to model.pack.known, "b" to model.proverbs.size), style = Type.small, color = c.soft)
        }
        Press(t[if (model.welshFirst) "dirFrom" else "dirTo"], { model.welshFirst() })
    }
    Spacer(Modifier.height(gap))
    if (i == null) {
        Card { Say(t["done"], style = Type.meaning) }
        Press(t["shuffleAgain"], model::shuffle, Modifier.fillMaxWidth().padding(top = 14.dp), Kind.GO)
        return@Play
    }
    val inWelsh = model.turned != model.welshFirst; val m = t.meanings[i]
    Press(model::turn, Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 220.dp).padding(vertical = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
            Arrangement.spacedBy(8.dp, Alignment.CenterVertically), Alignment.CenterHorizontally
        ) {
            Say(if (inWelsh) welsh("Cymraeg") else AnnotatedString(t["front"]), style = Type.small, color = c.soft)
            if (inWelsh) {
                Say(welsh(model.proverbs[i].cy), style = Type.welsh, align = TextAlign.Center)
                Say(guide(model.proverbs[i], t, i), color = c.brandText, align = TextAlign.Center)
            } else Say(t.quote(m.t), style = Type.welsh, align = TextAlign.Center)
            if (model.turned) Aside(t["literally"] + m.lit, align = TextAlign.Center)
        }
    }
    Say(t["flipTip"], Modifier.padding(top = 12.dp), Type.small, c.soft)
    Spacer(Modifier.height(12.dp))
    Two({ Press(t["hear"], { model.hear(i) }, it, Kind.SOUND) }, { Press(t["slow"], { model.hear(i, true) }, it) })
    Spacer(Modifier.height(gap))
    Two({ Press(t["again"], { model.rate(false) }, it) }, { Press(t["knew"], { model.rate(true) }, it, Kind.GO) })
}

@Composable
fun QuizScreen(model: AppModel, phone: Phone) = Play(model, phone) {
    model.moves
    val t = texts; val q = model.quiz; val best = model.best
    Choice(t["modeRead"], t["modeHear"], model.hearing) { model.hearing(it) }
    Spacer(Modifier.height(14.dp))
    if (q.over) {
        Card(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            Say(t.outOf(q.right, Quiz.ROUND), Modifier.fillMaxWidth(), Type.big, inks.brandText, TextAlign.Center)
            Say(t.list("marks")[if (q.right >= 9) 2 else if (q.right >= 5) 1 else 0], Modifier.fillMaxWidth(), Type.meaning, align = TextAlign.Center)
            Say(t.fill("best", "n" to best), Modifier.fillMaxWidth().padding(top = 6.dp), color = inks.soft, align = TextAlign.Center)
        }
        Press(t["playAgain"], model::newQuiz, Modifier.fillMaxWidth().padding(top = 14.dp), Kind.GO)
        return@Play
    }
    val i = q.asked; val done = q.picked != null
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Say(t.outOf(q.n + 1, Quiz.ROUND), style = Type.button)
        Say(t.fill("score", "n" to q.right) + if (best > 0) " · " + t.fill("best", "n" to best) else "", style = Type.button, align = TextAlign.End)
    }
    Spacer(Modifier.height(gap))
    if (model.hearing) {
        Buttons {
            Press(t["hear"], { model.hear(i) }, kind = Kind.SOUND)
            Press(t["slow"], { model.hear(i, true) })
        }
        if (done) Say(welsh(model.proverbs[i].cy), Modifier.padding(top = gap), Type.welsh)
    } else Say(t.quote(t.meanings[i].t), Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite }, Type.meaning)
    Say(t[if (model.hearing) "whichMean" else "which"], Modifier.padding(vertical = gap), Type.small, inks.soft)
    for (o in q.options) {
        val right = done && o == i; val wrong = done && !right && o == q.picked
        Press(
            { model.pick(o) }, Modifier.fillMaxWidth().padding(vertical = 5.dp), if (right) Kind.RIGHT else if (wrong) Kind.WRONG else Kind.PLAIN,
            enabled = !done, dim = false, align = Alignment.CenterStart
        ) {
            val text = if (model.hearing) AnnotatedString(t.meanings[o].t) else welsh(model.proverbs[o].cy)
            Say(buildAnnotatedString { append(if (right) "✓ " else if (wrong) "✗ " else ""); append(text) }, Modifier.fillMaxWidth())
        }
    }
    Note(if (!done) "" else t[if (q.picked == i) "right" else "wrong"], Modifier.padding(vertical = gap))
    if (done) Press(t["next"], model::nextQuestion, Modifier.fillMaxWidth(), Kind.GO)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderScreen(model: AppModel, phone: Phone) = Play(model, phone) {
    model.moves
    val t = texts; val o = model.order; val c = inks; val shape = RoundedCornerShape(10.dp)
    Card {
        Say(t.quote(t.meanings[o.proverb].t), Modifier.semantics { heading() }, Type.meaning)
        Buttons(Modifier.padding(top = gap)) {
            Press(t["hear"], { model.hear(o.proverb) }, kind = Kind.SOUND)
            Press(t["slow"], { model.hear(o.proverb, true) })
        }
        if (o.solved) Say(welsh(model.proverbs[o.proverb].cy), Modifier.padding(vertical = 18.dp).semantics { liveRegion = LiveRegionMode.Polite }, Type.welsh)
        else {
            FlowRow(Modifier.fillMaxWidth().padding(vertical = 14.dp), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
                o.slots.forEachIndexed { n, k ->
                    if (k == null) Box(Modifier.size(48.dp).border(1.dp, c.soft, shape).semantics { contentDescription = t.outOf(n + 1, o.slots.size) })
                    else Press({ model.take(n) }, kind = if (o.fixed[n]) Kind.RIGHT else Kind.WORD, enabled = !o.fixed[n], dim = false, shape = shape, padding = PaddingValues(12.dp, 8.dp)) {
                        Say(buildAnnotatedString { if (o.fixed[n]) append("✓ "); append(welsh(o.words[k])) })
                    }
                }
            }
            HorizontalDivider(color = c.soft.copy(alpha = .5f))
            FlowRow(Modifier.fillMaxWidth().padding(top = 14.dp).defaultMinSize(minHeight = 48.dp), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
                for (k in o.left) Press({ model.put(k) }, shape = shape, padding = PaddingValues(12.dp, 8.dp)) { Say(welsh(o.words[k])) }
            }
        }
        Note(model.note?.let { t[it] } ?: "", Modifier.padding(top = gap))
    }
    Spacer(Modifier.height(14.dp))
    if (!o.solved) {
        Two({ Press(t["clear"], model::clear, it) }, { Press(t["check"], model::check, it, Kind.GO) })
        Spacer(Modifier.height(gap))
        if (o.tried) Press(t["showAnswer"], model::showOrder, Modifier.fillMaxWidth().padding(bottom = gap))
    }
    Press(t["another"], model::anotherOrder, Modifier.fillMaxWidth(), if (o.solved) Kind.GO else Kind.PLAIN)
    if (!o.solved) Say(t["orderTip"], Modifier.padding(top = 12.dp), Type.small, c.soft)
}

@Composable
fun Help(model: AppModel, phone: Phone) {
    val t = texts; val c = inks; val browser = LocalUriHandler.current
    LaunchedEffect(Unit) { if (phone.fromPlay) phone.refreshSupport() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp, 14.dp)) {
        Press(t["close"], { model.show(Page.PLAY) })
        Title(t["language"])
        Languages(t.code, model::language)
        // The help text is headings, paragraphs and a line of links, one to a line
        for (line in t.fill("help", "privacy" to SITE + "privacy.html", "terms" to SITE + "terms.html").split("\n")) {
            if (line.startsWith("<h2>")) Title(line.removeSurrounding("<h2>", "</h2>"))
            else if ("<a " in line) Buttons(Modifier.padding(vertical = 8.dp)) {
                for ((url, label) in link.findAll(line).map { it.destructured }) Press(label, {
                    try { browser.openUri(url) } catch (e: IllegalArgumentException) { /* no browser on this phone */ }
                })
            } else Say(AnnotatedString.fromHtml(line.removeSurrounding("<p>", "</p>")), Modifier.padding(vertical = 6.dp))
        }
        if (phone.canAddWidget) {
            Title(t["widget"])
            Press(t["widgetAdd"], phone::addWidget, Modifier.fillMaxWidth())
        }
        if (phone.fromPlay) Press(t["feedback"], phone::openStorePage, Modifier.fillMaxWidth().padding(top = 20.dp), Kind.GO)
        val support = model.support
        val said = when (support.said) { "thanks" -> t["supportThanks"]; "pending" -> t["supportPending"]; "failed" -> t["supportFailed"]; else -> "" }
        if (support.levels.isNotEmpty() || said.isNotEmpty()) {
            Title(t["supportTitle"])
            if (support.levels.isNotEmpty()) Say(t["supportText"])
            if (said.isNotEmpty()) Say(said, Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }, Type.body.copy(fontWeight = FontWeight.SemiBold))
            val names = t.list("levels")
            for (l in support.levels) Press("${names[Support.IDS.indexOf(l.id)]} · ${l.price}", { phone.buy(l.id) }, Modifier.fillMaxWidth().padding(top = gap))
        }
        Say(t["version"] + phone.version, Modifier.fillMaxWidth().padding(top = 32.dp), color = c.soft, align = TextAlign.Center)
    }
}

@Composable
private fun Title(text: String) = Say(text, Modifier.padding(top = 22.dp, bottom = 4.dp).semantics { heading() }, Type.heading, inks.brandText)

@Composable
private fun Languages(now: String, choose: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val name = texts["language"]
    Press({ open = !open }, Modifier.semantics {
        contentDescription = name + ": " + Texts.NAMES[now]
        if (open) collapse { open = false; true } else expand { open = true; true }
    }) { Say(Texts.NAMES.getValue(now) + if (open) "  ▴" else "  ▾", style = Type.button) }
    if (open) Column(Modifier.fillMaxWidth().padding(top = 8.dp).background(inks.card, RoundedCornerShape(12.dp)).border(2.dp, inks.line, RoundedCornerShape(12.dp)).selectableGroup()) {
        for ((code, own) in Texts.NAMES) Row(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).selectable(code == now, role = Role.RadioButton) { open = false; choose(code) }.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) { Say((if (code == now) "✓ " else "") + own, style = if (code == now) Type.button else Type.body) }
    }
}
