package top.webb_l.notificationfilter.offline.ui.component

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.ui.theme.Typography

data class PackageSimpleData(
    val id: Int,
    val icon: Drawable,
    val name: String,
    val packageName: String,
)

@Composable
fun PackageSimple(packageSimple: PackageSimpleData) {
    val context = LocalContext.current
    Box(Modifier.clickable {
        context.startActivity(Intent(context, PackageInfoActivity::class.java).apply {
            putExtra("id", packageSimple.id)
        })
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalImage(
                packageSimple.icon,
                contentDescription = stringResource(id = R.string.icon),
                Modifier.size(24.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                packageSimple.name,
                style = Typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


data class PackageNotificationCountData(
    val packageSimple: PackageSimpleData,
    val notificationCount: Int,
    val unFilterCount: Int,
    val filterCount: Int
)

@Composable
fun PackageNotificationCount(
    notificationCount: PackageNotificationCountData
) {
    Column(Modifier.fillMaxWidth()) {
        PackageSimple(notificationCount.packageSimple)

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Text(stringResource(id = R.string.notification_text), style = Typography.bodyMedium)
            Text("${notificationCount.notificationCount}")
        }
        Row {
            Row(Modifier.weight(1F)) {
                Text(stringResource(id = R.string.filtered_text))
                Text("${notificationCount.unFilterCount}", style = Typography.bodyMedium)
            }
            Row {
                Text(stringResource(id = R.string.unfiltered_text))
                Text("${notificationCount.filterCount}", style = Typography.bodyMedium)
            }
        }
    }
}

@Composable
fun PackageGridItem(
    icon: Drawable,
    name: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LocalImage(
                model = icon,
                contentDescription = null,
                Modifier.size(65.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = Typography.titleSmall
            )
        }
    }
}

@Composable
fun PackageListItem(
    icon: Drawable,
    name: String,
    activity: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(16.dp)
            .clickable(onClick = onClick),
    ) {
        LocalImage(
            model = icon,
            contentDescription = null,
            Modifier.size(45.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = name,
                style = Typography.titleSmall
            )
            Text(
                text = activity,
                style = Typography.bodySmall
            )
        }
    }
}