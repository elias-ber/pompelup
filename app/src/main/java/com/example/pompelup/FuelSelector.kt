package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.pompelup.model.Fuel
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.TextPrimary

@Composable
fun FuelSelector(
    selectedFuel: Fuel,
    onFuelSelected: (Fuel) -> Unit,
    modifier: Modifier = Modifier
) {

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 6.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(Fuel.entries) { fuel ->

            val selected = fuel == selectedFuel

            Surface(
                onClick = {
                    onFuelSelected(fuel)
                },
                shape = RoundedCornerShape(50),
                color = if (selected)
                    PrimaryBlue
                else
                    Color.White,
                shadowElevation = 4.dp
            ) {

                Text(
                    text = stringResource(fuel.labelRes),
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),
                    color = if (selected)
                        Color.White
                    else
                        TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}