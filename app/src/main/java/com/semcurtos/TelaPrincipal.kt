package com.semcurtos

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

class TelaPrincipal : ComponentActivity() {
    private var conversas by mutableStateOf(true)
    private var apenasConversas by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        conversas = liberarConversas
        apenasConversas = soConversas
        setContent {
            val cores = if (isSystemInDarkTheme()) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
            MaterialTheme(colorScheme = cores) {
                Estado(
                    ligado = servicoLigado,
                    conversas = conversas,
                    mudarConversas = {
                        conversas = it
                        liberarConversas = it
                    },
                    apenasConversas = apenasConversas,
                    mudarApenasConversas = {
                        apenasConversas = it
                        soConversas = it
                    },
                    abrirAcessibilidade = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                )
            }
        }
    }
}

@Composable
private fun Estado(
    ligado: Boolean,
    conversas: Boolean,
    mudarConversas: (Boolean) -> Unit,
    apenasConversas: Boolean,
    mudarApenasConversas: (Boolean) -> Unit,
    abrirAcessibilidade: () -> Unit,
) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(if (ligado) R.string.ligado else R.string.desligado),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                stringResource(if (ligado) R.string.explica_ligado else R.string.explica_desligado),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Button(onClick = abrirAcessibilidade) { Text(stringResource(R.string.abrir)) }
            Opcao(R.string.so_conversas, R.string.explica_so_conversas, apenasConversas, mudarApenasConversas)
            Opcao(R.string.conversas, R.string.explica_conversas, conversas, mudarConversas)
        }
    }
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
        Column(Modifier.weight(1f)) {
            Text(stringResource(titulo), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(explicacao), style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = ligada, onCheckedChange = null)
    }
}
