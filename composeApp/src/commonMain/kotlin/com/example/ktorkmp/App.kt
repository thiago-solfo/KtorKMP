package com.example.ktorkmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            PostListScreen()
        }
    }
}

@Composable
fun PostListScreen(viewModel: PostViewModel = viewModel { PostViewModel() }) {
    val postagens by viewModel.posts.collectAsStateWithLifecycle()
    var textoFiltroUsuarioId by remember { mutableStateOf("") }
    
    val estadoDaLista = rememberLazyListState()

    val deveCarregarMais = remember {
        derivedStateOf {
            val ultimoItemVisivel = estadoDaLista.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalDeItens = estadoDaLista.layoutInfo.totalItemsCount
            ultimoItemVisivel >= totalDeItens - 2 && totalDeItens > 0
        }
    }

    LaunchedEffect(deveCarregarMais.value) {
        if (deveCarregarMais.value) {
            viewModel.loadMore()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = textoFiltroUsuarioId,
            onValueChange = { novoTexto ->
                textoFiltroUsuarioId = novoTexto
                viewModel.onUserIdFilterChanged(novoTexto)
            },
            label = { Text("Filtrar por User ID") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        LazyColumn(
            state = estadoDaLista,
            modifier = Modifier.fillMaxSize().weight(1f)
        ) {
            items(postagens) { postagem ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "User ID: ${postagem.userId}")
                        Text(text = postagem.title)
                        Text(text = postagem.body)
                    }
                }
            }
        }
    }
}
