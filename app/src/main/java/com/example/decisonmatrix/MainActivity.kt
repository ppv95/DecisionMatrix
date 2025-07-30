package com.example.decisonmatrix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.domain.model.Idea
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DecisonMatrixTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MatrixApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MatrixApp(modifier: Modifier = Modifier){
    IdeasCard()
}

@Composable
fun IdeasCard(
              modifier: Modifier = Modifier){
    Card(
        Modifier.fillMaxWidth()
      ) {
        Column {
            Text(text = "Idea # 1")
            Text(text = "Idea Name")
            Row {
                // todo: variables in here with model data
                Text(text = "Effort: 5" + "/5")
                Spacer(modifier = Modifier.width(80.dp))
                Text(text = "Effort: 5" + "/5")

            }
            Row {
                // todo: variables in here with model data
                Text(text = "Impact: 5" + "/5")
                Spacer(modifier = Modifier.width(60.dp))
                Text(text = "Vision: 5" + "/5")

            }

            Divider(thickness = 3.dp)
            Row {
                // todo: variables in here with model data
                Text(text = "Total:" + " ")
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DecisonMatrixTheme {
        MatrixApp()
    }
}