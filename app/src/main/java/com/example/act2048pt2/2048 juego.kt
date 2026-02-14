package com.example.act2048pt2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameScreen() {
    var board by remember { mutableStateOf(List(4) { List(4) { 0 } }) }
    var score by remember { mutableStateOf(0) }
    var best by remember { mutableStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("") }

    fun resetGame() {
        board = List(4) { List(4) { 0 } }
        score = 0
        isGameOver = false
    }

    fun updateScores() {
        score = board.flatten().sum()
        best = board.flatten().maxOfOrNull { it } ?: 0
        if (best >= 2048) {
            isGameOver = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* TODO: Navigate to previous screen */ }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(text = "2048", fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { resetGame() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Score: $score", fontSize = 20.sp)
                    Text(text = "Best: $best", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                GameBoard(board = board, onTileClick = { row, col ->
                    if (!isGameOver) {
                        val newBoard = board.map { it.toMutableList() }.toMutableList()
                        val currentValue = newBoard[row][col]
                        if (currentValue == 0) {
                            newBoard[row][col] = 2
                        } else {
                            newBoard[row][col] = currentValue * 2
                        }
                        board = newBoard
                        updateScores()
                    }
                })
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Enter your name") }
                )
            }
            if (isGameOver) {
                GameOverScreen(userName = userName, onPlayAgain = { resetGame() })
            }
        }
    }
}

@Composable
fun GameBoard(board: List<List<Int>>, onTileClick: (Int, Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Color(0xFFBBADA0), RoundedCornerShape(8.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            board.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEachIndexed { colIndex, value ->
                        GameTile(value = value, onClick = { onTileClick(rowIndex, colIndex) })
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.GameTile(value: Int, onClick: () -> Unit) {
    val tileColor = when (value) {
        0 -> Color(0xFFCDC1B4)
        2 -> Color(0xFFEEE4DA)
        4 -> Color(0xFFEDE0C8)
        8 -> Color(0xFFF2B179)
        16 -> Color(0xFFF59563)
        32 -> Color(0xFFF67C5F)
        64 -> Color(0xFFF65E3B)
        128 -> Color(0xFFEDCF72)
        256 -> Color(0xFFEDCC61)
        512 -> Color(0xFFEDC850)
        1024 -> Color(0xFFEDC53F)
        2048 -> Color(0xFFEDC22E)
        else -> Color.Black
    }

    val textColor = if (value <= 4) Color(0xFF776E65) else Color.White

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .background(tileColor, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (value > 0) {
            Text(
                text = value.toString(),
                fontSize = 24.sp,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GameOverScreen(userName: String, onPlayAgain: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Text(text = "Game Over", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            if (userName.isNotBlank()) {
                Text(text = "$userName sigue participando", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(16.dp))
            }
            Button(onClick = onPlayAgain) {
                Text(text = "Play Again")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    GameScreen()
}
