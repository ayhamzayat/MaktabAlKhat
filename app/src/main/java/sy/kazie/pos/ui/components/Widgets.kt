package sy.kazie.pos.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sy.kazie.pos.ui.theme.KazieDeep
import sy.kazie.pos.ui.theme.KazieGold
import sy.kazie.pos.ui.theme.KazieGreen

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = MaterialTheme.colorScheme.primary,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container),
    ) {
        Text(text = text, fontSize = 20.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun BigOutline(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(text = text, fontSize = 18.sp)
    }
}

@Composable
fun SectionGap() {
    Spacer(Modifier.height(16.dp))
}

@Composable
fun ScreenTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.headlineMedium, color = KazieDeep)
}

@Composable
fun Hint(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = KazieGreen)
}

/** بطاقة عملية كبيرة للشبكة الرئيسية. */
@Composable
fun OperationCard(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    color: Color = KazieGreen,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.05f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = KazieDeep,
            )
        }
        // ripple handled by card clickable surface; wrap with clickable if needed
    }
}

/** شبكة عمليات من عمودين. */
@Composable
fun OperationGrid(
    items: List<OperationGridItem>,
    onItemClick: (OperationGridItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var colCount by remember { mutableIntStateOf(2) }
    Column(modifier = modifier) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BigButton(
                            text = item.label,
                            onClick = { onItemClick(item) },
                            container = item.color,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            SectionGap()
        }
    }
}

data class OperationGridItem(
    val label: String,
    val color: Color = KazieGreen,
    val onClick: () -> Unit = {},
)
