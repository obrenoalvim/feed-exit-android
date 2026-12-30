package com.feedexit

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.LocaleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val MINUTOS = listOf(0, 5, 10, 15, 30, 45, 60, 120)
private val IDIOMAS = listOf("en" to "English", "pt" to "Português")

class TelaPrincipal : ComponentActivity() {
    private var conversas by mutableStateOf(true)
    private var apenasConversas by mutableStateOf(false)
    private var limites by mutableStateOf(emptyList<LimiteDoApp>())
    private var escolhidos by mutableStateOf(emptySet<String>())
    private var escolhendo by mutableStateOf(false)
    private var pausado by mutableStateOf(false)
    private var caiu by mutableStateOf(false)
    private var faltando by mutableStateOf(emptyList<Pendencia>())
    private val pedirAviso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { lerPendencias() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        conversas = liberarConversas
        apenasConversas = soConversas
        escolhidos = bancos
        setContent {
            Tema { if (escolhendo) TelaDeBancos(escolhidos, ::mudarBancos) { escolhendo = false } else Inicio() }
        }
    }

    override fun onResume() {
        super.onResume()
        if (pausadoParaBanco && !(podeVerApps && bancoAberto())) sairDaPausa()
        pausado = pausadoParaBanco
        caiu = servicoCaiu
        lerPendencias()
        lerLimites()
    }

    private fun mudarBancos(novos: Set<String>) {
        escolhidos = novos
        bancos = novos
        servico?.observarBancos()
        if (!podeAvisar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) pedirAviso.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun abrirAcessibilidade() = startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    private fun pausarEAbrir(pacote: String) {
        pausarParaBanco()
        pausado = pausadoParaBanco
        lifecycleScope.launch {
            withTimeoutOrNull(2_000) { while (servicoNaLista()) delay(100) }
            packageManager.getLaunchIntentForPackage(pacote)?.let(::startActivity)
        }
    }

    private fun servicoNaLista() = getSystemService(AccessibilityManager::class.java)
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { it.resolveInfo.serviceInfo.packageName == packageName }

    private fun mudarSoConversas(ligado: Boolean) {
        apenasConversas = ligado
        soConversas = ligado
    }

    private fun mudarLiberarConversas(ligado: Boolean) {
        conversas = ligado
        liberarConversas = ligado
    }

    private fun lerPendencias() {
        faltando = buildList {
            if (inicioAutomaticoDesligado) add(Pendencia(R.string.inicio_automatico, R.string.explica_inicio_automatico) { startActivity(telaDeInicioAutomatico) })
            if (!semRestricaoDeBateria) add(Pendencia(R.string.bateria, R.string.explica_bateria) { startActivity(pedidoDeBateria) })
            if (!podeAvisar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Pendencia(R.string.avisos, R.string.explica_avisos) { pedirAviso.launch(Manifest.permission.POST_NOTIFICATIONS) })
            }
        }
    }

    private fun lerLimites() {
        limites = FeedExitService.APPS_COM_LIMITE.mapNotNull { pacote ->
            nomeDoApp(pacote)?.let { LimiteDoApp(pacote, it, limiteDe(pacote), usoDeHoje(pacote)) }
        }
    }

    @Composable
    private fun Inicio() {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.abaixoDoRelogio().verticalScroll(rememberScrollState()).safeDrawingPadding().padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Estado(servico != null)
                if (faltando.isNotEmpty()) Pendencias()
                Limites()
                Secao("Instagram") {
                    Opcao(R.string.so_conversas, R.string.explica_so_conversas, apenasConversas, ::mudarSoConversas)
                    Divisor()
                    Opcao(R.string.conversas, R.string.explica_conversas, conversas, ::mudarLiberarConversas)
                }
                Bancos()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Idioma()
            }
        }
    }

    @Composable
    private fun Estado(ligado: Boolean) {
        val (titulo, explicacao) = when {
            ligado -> R.string.ligado to R.string.explica_ligado
            pausado -> R.string.pausado to R.string.explica_pausado
            caiu -> R.string.parado to R.string.explica_parado
            else -> R.string.desligado to R.string.explica_desligado
        }
        Surface(Modifier.fillMaxWidth(), RoundedCornerShape(28.dp), Marinho, Color.White) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Simbolo(ligado)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(titulo), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(explicacao), style = MaterialTheme.typography.bodyMedium, color = TextoNoMarinho)
                    }
                }
                if (!ligado) {
                    Button(
                        onClick = { if (podeReligar) religar() else abrirAcessibilidade() },
                        Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(Coral, Color(0xFF2B0C04)),
                    ) { Text(stringResource(if (podeReligar) R.string.religar else R.string.abrir)) }
                }
            }
        }
    }

    @Composable
    private fun Pendencias() = Secao(stringResource(R.string.manter_ligado), stringResource(R.string.explica_manter_ligado)) {
        faltando.forEachIndexed { posicao, (titulo, explicacao, abrir) ->
            if (posicao > 0) Divisor()
            Linha(stringResource(titulo), stringResource(explicacao), Modifier.clickable(role = Role.Button, onClick = abrir))
        }
    }

    @Composable
    private fun Limites() {
        var aberto by remember { mutableStateOf<LimiteDoApp?>(null) }
        Secao(stringResource(R.string.limites), stringResource(R.string.explica_limites)) {
            limites.forEachIndexed { posicao, app ->
                if (posicao > 0) Divisor(recuo = true)
                val semEfeito = app.pacote == INSTAGRAM && apenasConversas
                Linha(
                    app.nome,
                    when {
                        semEfeito -> stringResource(R.string.limite_so_conversas)
                        app.limite == 0 -> stringResource(R.string.sem_limite)
                        else -> stringResource(R.string.usado_hoje, app.minutosUsados, app.limite)
                    },
                    Modifier.clickable(enabled = !semEfeito, role = Role.Button) { aberto = app },
                    inicio = { IconeDoApp(app.pacote) },
                    embaixo = { if (app.limite > 0 && !semEfeito) Uso(app) },
                    fim = { if (!semEfeito) Seta() },
                )
            }
        }
        aberto?.let { app ->
            Escolha(
                stringResource(R.string.limite_do_app, app.nome),
                stringResource(if (app.pacote == INSTAGRAM) R.string.limite_instagram else R.string.limite_outros),
                MINUTOS.map { it to duracao(it) },
                app.limite,
                {
                    mudarLimite(app.pacote, it)
                    lerLimites()
                },
            ) { aberto = null }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @Composable
    private fun Idioma() {
        val idiomas = getSystemService(LocaleManager::class.java)
        val atual = idiomas.applicationLocales.takeUnless { it.isEmpty }?.get(0)?.language.orEmpty()
        val opcoes = listOf("" to stringResource(R.string.idioma_do_celular)) + IDIOMAS
        var aberto by remember { mutableStateOf(false) }
        Surface(Modifier.fillMaxWidth(), RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer) {
            Linha(stringResource(R.string.idioma), opcoes.toMap()[atual], Modifier.clickable(role = Role.Button) { aberto = true })
        }
        if (aberto) {
            Escolha(stringResource(R.string.idioma), null, opcoes, atual, { idiomas.applicationLocales = LocaleList.forLanguageTags(it) }) { aberto = false }
        }
    }

    @Composable
    private fun Bancos() {
        Secao(stringResource(R.string.bancos), stringResource(R.string.explica_bancos)) {
            escolhidos.mapNotNull { pacote -> nomeDoApp(pacote)?.let { App(pacote, it) } }.sortedBy { it.nome.lowercase() }.forEach { (pacote, nome) ->
                val abrir = stringResource(R.string.pausar_e_abrir, nome)
                Linha(nome, null, inicio = { IconeDoApp(pacote) }) {
                    TextButton(onClick = { pausarEAbrir(pacote) }, Modifier.semantics { contentDescription = abrir }) {
                        Text(stringResource(R.string.pausar))
                    }
                }
                Divisor(recuo = true)
            }
            Linha(stringResource(R.string.escolher), null, Modifier.clickable(role = Role.Button) { escolhendo = true })
        }
    }
}

private data class Pendencia(@StringRes val titulo: Int, @StringRes val explicacao: Int, val abrir: () -> Unit)

private data class LimiteDoApp(val pacote: String, val nome: String, val limite: Int, val uso: Uso) {
    val minutosUsados get() = (uso.ms / 60_000).toInt()
    val parte get() = (uso.ms / (limite * 60_000f)).coerceAtMost(1f)
}

@Composable
private fun duracao(minutos: Int) =
    if (minutos == 0) stringResource(R.string.sem_limite) else stringResource(R.string.minutos, minutos)

@Composable
private fun Uso(app: LimiteDoApp) = LinearProgressIndicator(
    progress = { app.parte },
    Modifier.fillMaxWidth().padding(top = 6.dp),
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    drawStopIndicator = {},
)

@Composable
private fun Simbolo(ligado: Boolean) {
    val risco by animateFloatAsState(if (ligado) 1f else 0f, tween(500), label = "risco")
    Canvas(Modifier.size(width = 48.dp, height = 64.dp)) {
        val traco = 3.dp.toPx()
        drawRoundRect(
            if (ligado) Color.White else TextoNoMarinho,
            Offset(size.width * .15f, traco),
            Size(size.width * .7f, size.height - 2 * traco),
            CornerRadius(8.dp.toPx()),
            style = Stroke(traco),
        )
        if (risco == 0f) return@Canvas
        val inicio = Offset(2.dp.toPx(), size.height * .84f)
        val fim = Offset(size.width - 2.dp.toPx(), size.height * .16f)
        drawLine(Marinho, inicio, lerp(inicio, fim, risco), 4 * traco)
        drawLine(Coral, inicio, lerp(inicio, fim, risco), 1.4f * traco, StrokeCap.Round)
    }
}

@Composable
private fun Opcao(@StringRes titulo: Int, @StringRes explicacao: Int, ligada: Boolean, mudar: (Boolean) -> Unit) = Linha(
    stringResource(titulo),
    stringResource(explicacao),
    Modifier.toggleable(ligada, role = Role.Switch, onValueChange = mudar),
) { Switch(checked = ligada, onCheckedChange = null) }
