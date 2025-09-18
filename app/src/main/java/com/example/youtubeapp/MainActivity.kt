package com.example.youtubeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

import androidx.media3.ui.PlayerView


data class Mensagem(val autor: String, val conteudo: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TelaYouTubeComComentarios()
            }
        }
    }
}

@Composable
fun TelaYouTubeComComentarios() {

    val mensagens = remember {
        mutableStateListOf(
            Mensagem("João", "Muito bom esse vídeo!"),
            Mensagem("Maria", "Alguém mais está gostando?"),
            Mensagem("Pedro", "Top demais 🔥"),
            Mensagem("Ana", "Estou aprendendo muito aqui!"),
            Mensagem("Lucas", "O apresentador manda bem!")
        )
    }

    var novaMensagem by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color(0xFFCC0000)),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                "YouTube",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        val context = LocalContext.current
        val player = remember {
            ExoPlayer.Builder(context).build().apply {
                val mediaItem = MediaItem.fromUri("https://www.html5rocks.com/en/tutorials/video/basics/devstories.webm")
                setMediaItem(mediaItem)
                prepare()
                playWhenReady = true
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                player.release()
            }
        }

        AndroidView(
            factory = {
                PlayerView(context).apply {
                    this.player = player
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )

        Divider()


        Text(
            "Comentários",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(8.dp)
        )


        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .background(Color(0xFFF1F1F1)),
            reverseLayout = true
        ) {
            items(mensagens.reversed()) { msg ->
                Text(
                    text = "${msg.autor}: ${msg.conteudo}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .background(Color(0xFFEFEFEF))
                        .padding(8.dp)
                )
            }
        }


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = novaMensagem,
                onValueChange = { novaMensagem = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escreva um comentário...") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (novaMensagem.isNotBlank()) {
                    mensagens.add(Mensagem("Você", novaMensagem))
                    novaMensagem = ""
                }
            }) {
                Text("Enviar")
            }
        }
    }
}
