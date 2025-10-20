package eu.tutorial.calcapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.tutorial.calcapplication.ui.theme.CalcApplicationTheme
import kotlin.math.roundToInt



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalcApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}


fun calculateResult(expression: String): String {
    fun eval(expr: String): Double {
        var exprStr = expr.replace(" ", "")
        // Унарний мінус на початку або після "("
        exprStr = exprStr.replace(Regex("(?<=\\()-(?=\\d)"), "0-")
        if (exprStr.startsWith("-")) exprStr = "0$exprStr"

        // Спочатку обробляємо дужки рекурсивно
        val bracketRegex = Regex("\\(([^()]+)\\)")
        var match = bracketRegex.find(exprStr)
        while (match != null) {
            val inner = match.groupValues[1]
            val innerValue = eval(inner)
            exprStr = exprStr.replaceRange(match.range, innerValue.toString())
            match = bracketRegex.find(exprStr)
        }

        // Тепер обчислюємо множення і ділення
        val mulDivRegex = Regex("(-?\\d+(?:\\.\\d+)?)([*/])(-?\\d+(?:\\.\\d+)?)")
        var mulDivMatch = mulDivRegex.find(exprStr)
        while (mulDivMatch != null) {
            val a = mulDivMatch.groupValues[1].toDouble()
            val op = mulDivMatch.groupValues[2]
            val b = mulDivMatch.groupValues[3].toDouble()
            val value = when (op) {
                "*" -> a * b
                "/" -> a / b
                else -> 0.0
            }
            exprStr = exprStr.replaceRange(mulDivMatch.range, value.toString())
            mulDivMatch = mulDivRegex.find(exprStr)
        }

        // Потім обчислюємо додавання і віднімання
        val addSubRegex = Regex("(-?\\d+(?:\\.\\d+)?)([+-])(-?\\d+(?:\\.\\d+)?)")
        var addSubMatch = addSubRegex.find(exprStr)
        while (addSubMatch != null) {
            val a = addSubMatch.groupValues[1].toDouble()
            val op = addSubMatch.groupValues[2]
            val b = addSubMatch.groupValues[3].toDouble()
            val value = when (op) {
                "+" -> a + b
                "-" -> a - b
                else -> 0.0
            }
            exprStr = exprStr.replaceRange(addSubMatch.range, value.toString())
            addSubMatch = addSubRegex.find(exprStr)
        }

        return exprStr.toDouble()
    }

    return try {
        val result = eval(expression)
        if (result == result.roundToInt().toDouble()) {
            result.roundToInt().toString()
        } else {
            result.toString()
        }
    } catch (e: Exception) {
        "Error"
    }
}

@Composable
fun CalculatorScreen() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    val scrollState = rememberScrollState()
    val buttonFontSize = if (isLandscape) 20.sp else 28.sp
    val textFontSize = if (isLandscape) 36.sp else 48.sp

    if (!isLandscape) {
        // 📱 Портретний режим
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1EDEE))
                .padding(12.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            DisplaySection(input, result)
            CalculatorKeypad(
                onButtonClick = { value ->
                    handleButtonClick(value, { input = it }, { result = it }, input)
                },
                fontSize = buttonFontSize
            )
        }
    } else {
        // 💻 Альбомний режим з окремою сіткою
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1EDEE))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Дисплей ліворуч
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                DisplaySection(input, result)
            }

            // Сітка кнопок праворуч
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CalculatorGrid(
                    onButtonClick = { value ->
                        handleButtonClick(value, { input = it }, { result = it }, input)
                    },
                    fontSize = buttonFontSize
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorGrid(
    onButtonClick: (String) -> Unit,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    val buttons = listOf(
        "C", "(", ")", "/",
        "7", "8", "9", "*",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "+/-", "0", ".", "="
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxHeight(),
    ) {
        items(buttons.size) { index ->
            val label = buttons[index]
            CalculatorButton(
                label = label,
                onClick = onButtonClick,
                fontSize = fontSize
            )
        }
    }
}

@Composable
fun DisplaySection(input: String, result: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(8.dp)
            .background(Color(0xFFF1EDEE)), // фон дисплея з палітри
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        var fontSizeInput by remember { mutableStateOf(48.sp) }
        var fontSizeResult by remember { mutableStateOf(36.sp) }

        // Вхідний вираз
        Text(
            text = input,
            fontSize = fontSizeInput,
            color = Color(0xFF3D5467), // світлий бежевий для цифр
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            maxLines = 5,
            overflow = TextOverflow.Clip
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Результат
        Text(
            text = result,
            fontSize = fontSizeResult,
            color = Color(0xFFF4B860), // жовтий для результату
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            maxLines = 3,
            overflow = TextOverflow.Clip
        )

        // Авто-зменшення шрифту
        LaunchedEffect(input) {
            fontSizeInput = when {
                input.length > 20 -> 24.sp
                input.length > 15 -> 32.sp
                input.length > 10 -> 40.sp
                else -> 48.sp
            }
        }

        LaunchedEffect(result) {
            fontSizeResult = when {
                result.length > 15 -> 24.sp
                result.length > 10 -> 28.sp
                else -> 36.sp
            }
        }
    }
}



@Composable
fun CalculatorKeypad(
    onButtonClick: (String) -> Unit,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    val buttons = listOf(
        listOf("C", "(", ")", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("+/-", "0", ".", "=")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { label ->
                    CalculatorButton(label, onButtonClick, fontSize)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorButton(
    label: String,
    onClick: (String) -> Unit,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    val bgColor = when (label) {
        "C" -> Color(0xFFDB5461)       // червона кнопка очистки
        "=" -> Color(0xFF3D5467)       // жовта кнопка рівності
        "+", "-", "*", "/" -> Color(0xFF8AA29E)  // операції світлі
        else -> Color(0xFF686963)      // цифри та інші кнопки
    }

    Card(
        onClick = { onClick(label) },
        modifier = Modifier
            .size(80.dp)
            .padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = fontSize,
                color = Color.White
            )
        }
    }
}



fun handleButtonClick(
    label: String,
    setInput: (String) -> Unit,
    setResult: (String) -> Unit,
    currentInput: String
) {
    // Останній операнд
    val parts = currentInput.split(Regex("[-+*/]"))
    val lastOperand = parts.lastOrNull() ?: ""
    val digitCount = lastOperand.count { it.isDigit() }

    when (label) {
        "C" -> {
            setInput("")
            setResult("")
        }

        "=" -> setResult(calculateResult(currentInput))

        "." -> {
            if (lastOperand.contains(".")) return
            if (lastOperand.isEmpty()) {
                setInput(currentInput + "0.")
            } else {
                setInput(currentInput + ".")
            }
        }

        "0" -> {
            if (digitCount >= 15) return // обмеження для останнього числа
            if (lastOperand.isEmpty()) return
            setInput(currentInput + "0")
        }

        "+", "*", "/", "-" -> {
            if (currentInput.isEmpty()) {
                if (label == "-") setInput("-")
                return
            }

            val lastChar = currentInput.last()
            if (lastChar in listOf('+', '-', '*', '/')) {
                if (label == "-" && lastChar != '-') {
                    setInput(currentInput + "-")
                }
                return
            }

            setInput(currentInput + label)
        }

        "+/-" -> {
            if (lastOperand.isEmpty()) return
            val newOperand = if (lastOperand.startsWith("-")) lastOperand.drop(1) else "-$lastOperand"
            setInput(currentInput.dropLast(lastOperand.length) + newOperand)
        }

        "" -> {}

        else -> { // числа 1-9
            if (digitCount >= 15) return
            if (lastOperand == "0" && label.matches(Regex("[1-9]"))) {
                setInput(currentInput.dropLast(1) + label)
            } else {
                setInput(currentInput + label)
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun PreviewCalculator() {
    CalcApplicationTheme {
        CalculatorScreen()
    }
}
