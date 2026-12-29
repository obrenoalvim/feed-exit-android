package com.feedexit

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val TAMANHO_DO_ICONE = 40.dp

@Composable
fun Modifier.abaixoDoRelogio() = windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))

@Composable
fun Secao(titulo: String, explicacao: String? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                titulo,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (explicacao != null) TextoDeApoio(explicacao)
        }
        Surface(Modifier.fillMaxWidth(), RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer) {
            Column(content = conteudo)
        }
    }
}

@Composable
fun Linha(
    titulo: String,
    apoio: String?,
    modifier: Modifier = Modifier,
    inicio: (@Composable () -> Unit)? = null,
    embaixo: (@Composable () -> Unit)? = null,
    fim: @Composable () -> Unit = { Seta() },
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        inicio?.invoke()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (apoio != null) TextoDeApoio(apoio)
            embaixo?.invoke()
        }
        fim()
    }
}

@Composable
fun Divisor(recuo: Boolean = false) = HorizontalDivider(
    Modifier.padding(start = if (recuo) TAMANHO_DO_ICONE + 32.dp else 16.dp, end = 16.dp),
    color = MaterialTheme.colorScheme.outlineVariant,
)

@Composable
fun TextoDeApoio(texto: String) =
    Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
fun Seta() = Icon(painterResource(R.drawable.seta), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
fun IconeDoApp(pacote: String) {
    val contexto = LocalContext.current
    val pixels = with(LocalDensity.current) { TAMANHO_DO_ICONE.roundToPx() }
    val icone by produceState<ImageBitmap?>(null, pacote) {
        value = withContext(Dispatchers.IO) { contexto.packageManager.getApplicationIcon(pacote).toBitmap(pixels, pixels).asImageBitmap() }
    }
    Box(Modifier.size(TAMANHO_DO_ICONE)) { icone?.let { Image(it, null) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Escolha(titulo: String, explicacao: String?, opcoes: List<Pair<T, String>>, atual: T, escolher: (T) -> Unit, fechar: () -> Unit) {
    ModalBottomSheet(onDismissRequest = fechar, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                if (explicacao != null) TextoDeApoio(explicacao)
            }
            Column(Modifier.selectableGroup()) {
                opcoes.forEach { (valor, nome) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(valor == atual, role = Role.RadioButton) {
                                escolher(valor)
                                fechar()
                            }
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = valor == atual, onClick = null)
                        Text(nome, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
