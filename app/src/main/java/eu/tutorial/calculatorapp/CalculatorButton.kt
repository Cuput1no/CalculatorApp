package eu.tutorial.calculatorapp

import android.graphics.drawable.shapes.RectShape
import android.graphics.drawable.shapes.Shape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.sp
import eu.tutorial.calculatorapp.ui.theme.Red
import org.w3c.dom.Text


@Composable
fun CalculatorButton(
    symbol:String,
    modifier: Modifier,
    onClick: () -> Unit,
    symbolColor: Color = Color.White

){
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RectangleShape)
            .clickable { onClick ( ) }
            .then(modifier)
    ) {
        Text(
            text = symbol,
            fontSize = 36.sp,
            color = symbolColor
        )
    }

}

@Composable
fun ClearButton(
    symbol:String,
    modifier: Modifier,
    onClick: () -> Unit
){
    CalculatorButton(
        symbol = symbol,
        modifier = modifier,
        onClick = onClick,
        symbolColor = Red
    )

}


