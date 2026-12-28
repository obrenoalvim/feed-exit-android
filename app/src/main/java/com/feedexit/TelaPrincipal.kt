package com.feedexit

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val LIMITES = listOf(0, 5, 10, 15, 30)

class TelaPrincipal : ComponentActivity() {
    private var conversas by mutableStateOf(true)
    private var apenasConversas by mutableStateOf(false)
    private var limite by mutableStateOf(0)
    private var minutosUsados by mutableStateOf(0)
    private var escolhidos by mutableStateOf(emptySet<String>())
    private var escolhendo by mutableStateOf(false)
    private var pausado by mutableStateOf(false)
    private val pedirAviso = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        conversas = liberarConversas
        apenasConversas = soConversas
        limite = limiteMinutos
        escolhidos = bancos
        setContent {
            val cores = if (isSystemInDarkTheme()) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
            MaterialTheme(colorScheme = cores) {
                if (escolhendo) TelaDeBancos(escolhidos, ::mudarBancos) { escolhendo = false } else Inicio()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        pausado = pausadoParaBanco
        minutosUsados = (uso.em(LocalDate.now().toEpochDay()).ms / 60_000).toInt()
    }

    private fun mudarBancos(novos: Set<String>) {
        escolhidos = novos
        bancos = novos
        servico?.observarBancos()
        if (!podeAvisar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) pedirAviso.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun abrirAcessibilidade() = startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    private fun pausarEAbrir(pacote: String) {
        servico?.pausarParaBanco()
        pausado = pausadoParaBanco
        lifecycleScope.launch {
            withTimeoutOrNull(2_000) { while (servicoNaLista()) delay(100) }
            packageManager.getLaunchIntentForPackage(pacote)?.let(::startActivity)
        }
    }

    private fun servicoNaLista() = getSystemService(AccessibilityManager::class.java)
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { it.resolveInfo.serviceInfo.packageName == packageName }

    @Composable
    private fun Inicio() {
        val ligado = servico != null
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).safeDrawingPadding().padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Estado(ligado)
                Opcao(R.string.so_conversas, R.string.explica_so_conversas, apenasConversas) {
                    apenasConversas = it
                    soConversas = it
                }
                Opcao(R.string.conversas, R.string.explica_conversas, conversas) {
                    conversas = it
                    liberarConversas = it
                }
                Limite()
                Bancos()
            }
        }
    }

    @Composable
    private fun Estado(ligado: Boolean) {
        val (titulo, explicacao) = when {
            ligado -> R.string.ligado to R.string.explica_ligado
            pausado -> R.string.pausado to R.string.explica_pausado
            else -> R.string.desligado to R.string.explica_desligado
        }
        Text(stringResource(titulo), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(explicacao), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (!ligado && podeReligar) {
            Button(onClick = ::religar) { Text(stringResource(R.string.religar)) }
        } else {
            Button(onClick = ::abrirAcessibilidade) { Text(stringResource(R.string.abrir)) }
        }
    }

    @Composable
    private fun Limite() {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Titulo(R.string.limite, stringResource(R.string.explica_limite))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LIMITES.forEach { minutos ->
                    FilterChip(
                        selected = limite == minutos,
                        onClick = {
                            limite = minutos
                            limiteMinutos = minutos
                        },
                        label = { Text(if (minutos == 0) stringResource(R.string.sem_limite) else stringResource(R.string.minutos, minutos)) },
                    )
                }
            }
            if (limite > 0) Text(stringResource(R.string.usado_hoje, minutosUsados, limite), style = MaterialTheme.typography.bodyMedium)
        }
    }

    @Composable
    private fun Bancos() {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Titulo(R.string.bancos, stringResource(R.string.explica_bancos))
            escolhidos.forEach { pacote ->
                val nome = nomeDoApp(pacote) ?: return@forEach
                Button(onClick = { pausarEAbrir(pacote) }) { Text(stringResource(R.string.pausar_e_abrir, nome)) }
            }
            OutlinedButton(onClick = { escolhendo = true }) { Text(stringResource(R.string.escolher)) }
        }
    }
}

@Composable
private fun Titulo(@StringRes titulo: Int, explicacao: String) {
    Text(stringResource(titulo), style = MaterialTheme.typography.titleMedium)
    Text(explicacao, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun Opcao(@StringRes titulo: Int, @StringRes explicacao: Int, ligada: Boolean, mudar: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(ligada, role = Role.Switch, onValueChange = mudar)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) { Titulo(titulo, stringResource(explicacao)) }
        Switch(checked = ligada, onCheckedChange = null)
    }
}
