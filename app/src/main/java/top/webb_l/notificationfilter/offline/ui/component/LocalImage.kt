package top.webb_l.notificationfilter.offline.ui.component

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Only draw local icons and images. A string is a file path, never a remote URL. */
@Composable
fun LocalImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val drawable = when (model) {
        is Drawable -> model
        is Bitmap -> BitmapDrawable(context.resources, model)
        else -> key(model) {
            val image by produceState<Drawable?>(null) {
                value = withContext(Dispatchers.IO) {
                    try {
                        val bitmap = when (model) {
                            is File -> BitmapFactory.decodeFile(model.path)
                            is String -> if (File(model).isAbsolute) BitmapFactory.decodeFile(model) else null
                            is Uri -> if (model.scheme in setOf("content", "file", "android.resource")) {
                                context.contentResolver.openInputStream(model)?.use { BitmapFactory.decodeStream(it) }
                            } else null
                            else -> null
                        }
                        bitmap?.let { BitmapDrawable(context.resources, it) }
                    } catch (_: IOException) {
                        null
                    } catch (_: SecurityException) {
                        null
                    }
                }
            }
            image
        }
    }
    Image(rememberDrawablePainter(drawable), contentDescription, modifier, contentScale = contentScale)
}
