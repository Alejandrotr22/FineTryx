package es.ullr.finetryx.ui.sheetsList

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ullr.finetryx.domain.model.Sheet
import es.ullr.finetryx.domain.model.TransactionType
import finetryx.shared.generated.resources.Res
import finetryx.shared.generated.resources.trendingdown
import finetryx.shared.generated.resources.trendingup
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.androidx.compose.koinViewModel

@Composable
fun SheetListScreen() {
    val viewModel = koinViewModel<SheetListViewModel>()
    val state = viewModel.state.collectAsState()



    Column(Modifier.fillMaxSize()) {
        SheetsList(state.value.sheets)
    }

}


@Composable
fun SheetsList(sheets: List<Sheet>) {
    LazyColumn(Modifier.fillMaxSize().padding(10.dp, 5.dp)) {
        items(sheets) { sheet ->
            SheetItem(sheet = sheet)
        }
    }
}

@Composable
fun SheetItem(modifier: Modifier = Modifier, sheet: Sheet) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {

            }
            .padding(top = 8.dp, bottom = 8.dp)
            .background(Color.LightGray, RoundedCornerShape(10.dp))
            .padding(10.dp)
        ,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(fontSize = 20.sp, fontWeight = FontWeight.Medium, text = sheet.name)
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TransactionCard(
                    "Incomes",
                    sheet.incomes,
                    TransactionType.INCOME,
                    Res.drawable.trendingup,
                    Modifier.weight(1f)
                )
                TransactionCard(
                    "Expenses",
                    sheet.expenses,
                    TransactionType.EXPENSE,
                    Res.drawable.trendingdown,
                    Modifier.weight(1f)
                )
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                text = "${sheet.extraBalance.toInt()}"
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(fontWeight = FontWeight.SemiBold, text = getDecimals(sheet.extraBalance))
        }


    }

}

@Composable
private fun TransactionCard(
    text: String,
    value: Float,
    type: TransactionType,
    icon: DrawableResource,
    modifier: Modifier
) {
    Column(
        modifier
            .padding(5.dp)
            .background(Color.Gray, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                modifier = Modifier.padding(end = 5.dp),
                painter = painterResource(icon),
                contentDescription = "$text icon",
                tint = if (type == TransactionType.EXPENSE) Color(0xFFC95C5C) else Color(0xFF4F9D69)
            )
            Text(text)
        }
        Text(
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            text = "${roundIfDecimalZero(value)} €"
        )
    }
}

private fun getDecimals(value: Float): String {
    val decimalPart = value.toString().split(".").getOrNull(1) ?: ""
    return if (decimalPart.length >= 2) {
        decimalPart.substring(0, 2)
    } else {
        decimalPart.padEnd(2, '0')
    }
}

private fun roundIfDecimalZero(value: Float): String {
    return if (value % 1 == 0f) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}

@Preview
@Composable

fun SheetsScreenPreview() {
    SheetsList(
        listOf(
            Sheet(LocalDate(2026, 8, 28), 100.0F, extraBalance = 50.9F, expenses = 50.12F),
            Sheet(LocalDate(2026, 7, 29), 200.0F, extraBalance = 100.0F, expenses = 100.0F),
            Sheet(LocalDate(2026, 6, 30), 300.0F, extraBalance = 150.0F, expenses = 150.0F)
        )
    )
}