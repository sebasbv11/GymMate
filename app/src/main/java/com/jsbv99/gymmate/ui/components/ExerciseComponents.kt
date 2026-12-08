package com.jsbv99.gymmate.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage

@Composable
fun ExerciseCard(name: String, muscle: String, equipment: String, onClick: () -> Unit, modifier: Modifier = Modifier, imageUrl: String? = null) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumbnail(imageUrl)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(muscle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(name, style = MaterialTheme.typography.titleLarge)
                if (equipment != "Consulta la fuente") Text(equipment, style = MaterialTheme.typography.bodyMedium)
                Text("Ver ejercicio →", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ExerciseThumbnail(imageUrl: String?) {
    Surface(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)), color = androidx.compose.ui.graphics.Color(0xFF01172A)) {
        if (imageUrl != null) SubcomposeAsyncImage(model = imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
            loading = { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) } },
            error = { Box(contentAlignment = Alignment.Center) { Text("Sin imagen", style = MaterialTheme.typography.labelSmall) } })
        else Box(contentAlignment = Alignment.Center) { Text("Sin imagen", style = MaterialTheme.typography.labelSmall) }
    }
}

@Composable
fun ScreenHeading(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
