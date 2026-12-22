package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pompelup.model.Fuel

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
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {

                Text(
                    text = stringResource(fuel.labelRes),
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}