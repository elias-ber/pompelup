package com.example.pompelup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StationMarker(
    price: Double?,
    isCheap: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val backgroundColor = when {
        price == null -> Color(0xFF9298A0)
        isCheap -> Color(0xFF2457FF)
        else -> Color(0xFFFF5A1F)
    }

    if (price == null) {

        Surface(
            modifier = modifier
                .size(12.dp)
                .clickable { onClick() },
            shape = CircleShape,
            color = backgroundColor
        ) {}

    } else {

        Surface(
            modifier = modifier,
            onClick = onClick,
            shape = RoundedCornerShape(50),
            color = backgroundColor,
            shadowElevation = 4.dp
        ) {

            Text(
                text = stringResource(
                    R.string.fuel_price_format,
                    price
                ),
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),
                color = if (isCheap)
                    Color.White
                else
                    Color(0xFF171717),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}