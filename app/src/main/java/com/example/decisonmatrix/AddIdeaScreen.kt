package com.example.decisonmatrix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ScreenTopBar() {

}


@Composable
fun AddIdea(modifier: Modifier = Modifier) {

    Column(
        modifier.padding(8.dp)
    ) {
        var ideaName by remember {
            mutableStateOf("")
        }

        TextField(
            value = ideaName,
            onValueChange = { ideaName = it },
            label = { Text("project name") },
            maxLines = 2,
            textStyle = TextStyle(color =  Color.Blue,
                        fontWeight =  FontWeight.Bold),
            modifier = Modifier.fillMaxWidth()
        )
        IdeaSlider(R.string.Profitability.toString())
        IdeaSlider(R.string.Effort.toString())
        IdeaSlider(R.string.Impact.toString())

        Row(
        ){
            Button(onClick = { /*TODO*/ }) {
                Text(text = "Save")
            }
            Spacer(modifier = modifier.width(25.dp))
            Button(onClick = { /*TODO*/ }) {
                Text(text = "Cancel")
            }
        }
    }
}

//todo: Save the record to the  which DB service to select
fun saveProject(){
}

@Composable
fun IdeaSlider(
    title: String,
    modifier: Modifier = Modifier
) {
    Column {
        val sliderPosition by remember { mutableFloatStateOf(0f) }
        Text(text = R.string.Profitability.toString())
        Slider(
            value = sliderPosition,
            onValueChange = { saveProject() },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
                inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
            steps = 3,
            valueRange = 1f..5f
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddIdeaScreenPreview() {
    AddIdea()
}