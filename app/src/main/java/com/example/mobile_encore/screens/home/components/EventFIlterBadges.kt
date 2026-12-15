package com.example.mobile_encore.screens.home.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_encore.screens.home.EventFilter
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreOutline
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun EventFilterBadges(
    selectedFilter: EventFilter,
    onFilterSelected: (EventFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(EventFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selectedFilter

            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) EncoreSecondary else EncoreBackground,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = if (isSelected) EncoreSecondary else EncoreOutline.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = filter.label,
                    fontFamily = JakartaSans,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White else EncoreTextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun EventFilterBadgesPreview() {
    EventFilterBadges(
        selectedFilter = EventFilter.ALL,
        onFilterSelected = {}
    )
}