package com.example.ktorkmp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    val servico = PostService()
    val posts = MutableStateFlow<List<Post>>(emptyList())

    var paginaCorrente = 1
    var limite = 10
    var idFiltro: Int? = null
    var podeCarregarMais = true

    init {
        carregarPosts()
    }

    fun onUserIdFilterChanged(texto: String) {
        val idDigitado = texto.toIntOrNull()
        if (idDigitado != idFiltro) {
            idFiltro = idDigitado
            paginaCorrente = 1
            posts.value = emptyList()
            podeCarregarMais = true
            carregarPosts()
        }
    }

    fun loadMore() {
        if (podeCarregarMais) {
            paginaCorrente++
            carregarPosts()
        }
    }

    fun carregarPosts() {
        viewModelScope.launch {
            try {
                val novos = servico.pegarPosts(paginaCorrente, limite, idFiltro)
                if (novos.isEmpty()) {
                    podeCarregarMais = false
                } else {
                    posts.value = posts.value + novos
                }
            } catch (e: Exception) {
                // deu erro
            }
        }
    }
}
