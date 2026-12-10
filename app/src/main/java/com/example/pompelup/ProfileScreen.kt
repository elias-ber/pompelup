package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pompelup.viewmodel.BackendViewModel

@Composable
fun ProfileScreen(
    backendViewModel: BackendViewModel
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = stringResource(R.string.profile_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
    }
}