package com.feedexit

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class App(val pacote: String, val nome: String)

fun Context.nomeDoApp(pacote: String) = runCatching {
    packageManager.getApplicationInfo(pacote, 0).loadLabel(packageManager).toString()
}.getOrNull()

private fun Context.appsParaEscolher(): List<App> {
    val inicio = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val fora = FeedExitService.APPS_DE_VIDEO + packageName + "com.android.settings"
    return packageManager.queryIntentActivities(inicio, 0)
        .filter { it.activityInfo.packageName !in fora }
        .distinctBy { it.activityInfo.packageName }
        .map { App(it.activityInfo.packageName, it.loadLabel(packageManager).toString()) }
        .sortedBy { it.nome.lowercase() }
}

@Composable
fun TelaDeBancos(escolhidos: Set<String>, mudar: (Set<String>) -> Unit, voltar: () -> Unit) {
    BackHandler(onBack = voltar)
    val contexto = LocalContext.current
    val apps by produceState(emptyList<App>()) {
        value = withContext(Dispatchers.IO) { contexto.appsParaEscolher() }
    }
    val primeiros = remember { escolhidos }
    Surface(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.abaixoDoRelogio(), contentPadding = WindowInsets.navigationBars.asPaddingValues()) {
            item {
                IconButton(onClick = voltar, Modifier.padding(start = 4.dp, top = 8.dp)) {
                    Icon(painterResource(R.drawable.voltar), stringResource(R.string.voltar))
                }
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.bancos), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    TextoDeApoio(stringResource(R.string.escolha_bancos))
                }
            }
            items(apps.sortedBy { it.pacote !in primeiros }, key = { it.pacote }) { app ->
                val marcado = app.pacote in escolhidos
                Linha(
                    app.nome,
                    null,
                    Modifier.toggleable(marcado, role = Role.Checkbox) { mudar(if (it) escolhidos + app.pacote else escolhidos - app.pacote) },
                    inicio = { IconeDoApp(app.pacote) },
                ) { Checkbox(checked = marcado, onCheckedChange = null) }
            }
        }
    }
}
