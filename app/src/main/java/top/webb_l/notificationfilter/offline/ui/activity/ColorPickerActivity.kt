package top.webb_l.notificationfilter.offline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.github.skydoves.colorpicker.compose.AlphaSlider
import com.github.skydoves.colorpicker.compose.AlphaTile
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import java.util.Locale

class ColorPickerActivity : ComponentActivity() {
    private lateinit var mOnBackPressedDispatcher: OnBackPressedDispatcher

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        mOnBackPressedDispatcher = onBackPressedDispatcher
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        var initialColor = Color(
            (intent.getStringExtra("colorHex") ?: "#FF000000").replace("#", "")
                .toLong(radix = 16).toInt()
        )
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

            val openDialog = remember { mutableStateOf(false) }

            val controller = rememberColorPickerController()
            controller.setWheelColor(colorScheme.primary)

            mOnBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    setResult(intent.getIntExtra("resultCode", 0), Intent().apply {
                        putExtra(
                            "color",
                            Integer.toHexString(controller.selectedColor.value.toArgb())
                                .uppercase(Locale.getDefault())
                        )
                    })
                    finish()
                }
            })

            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(getString(R.string.select_color)) },
                            navigationIcon = {
                                IconButton({ mOnBackPressedDispatcher.onBackPressed() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    MyApplication.clipboardUtils.setContent(
                                        Integer.toHexString(controller.selectedColor.value.toArgb())
                                            .uppercase(Locale.getDefault()), "color"
                                    )
                                }) {
                                    Icon(Icons.Default.ContentCopy, null)
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            text = { Text(getString(R.string.set_color)) },
                            icon = { Icon(Icons.Default.Edit, null) },
                            onClick = {
                                openDialog.value = true
                            })
                    }
                ) {
                    if (!openDialog.value) {
                        Column(
                            Modifier
                                .padding(it)
                                .padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Log.e("TAG", "onCreate: 1")
                            Spacer(modifier = Modifier.height(16.dp))
                            HsvColorPicker(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(230.dp),
                                initialColor = initialColor,
                                controller = controller
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            BrightnessSlider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .height(35.dp),
                                controller = controller,
                            )
                            AlphaSlider(
                                modifier = Modifier
                                    .height(35.dp),
                                controller = controller,
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                "#${
                                    Integer.toHexString(controller.selectedColor.value.toArgb())
                                        .uppercase(Locale.getDefault())
                                }"
                            )
                            AlphaTile(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                controller = controller
                            )
                        }
                    }


                    if (openDialog.value) {
                        var tempColor by rememberSaveable {
                            mutableStateOf(
                                Integer.toHexString(controller.selectedColor.value.toArgb())
                                    .uppercase(Locale.getDefault())
                            )
                        }

                        AlertDialog(
                            onDismissRequest = {
                                openDialog.value = false
                            },
                            title = {
                                Text(text = stringResource(id = R.string.set_color))
                            },
                            text = {
                                TextField(
                                    value = tempColor,
                                    onValueChange = { text -> tempColor = text },
                                    singleLine = true,
                                    supportingText = {
                                        Text(
                                            modifier = Modifier.fillMaxWidth(),
                                            text = "${tempColor.length}/8",
                                            textAlign = TextAlign.End,
                                        )
                                    })
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        openDialog.value = false
                                        try {
                                            val newColor =
                                                Color(tempColor.replace("#", "").toLong(16).toInt())
                                            initialColor = newColor
                                        } catch (e: Exception) {
                                            Toast.makeText(
                                                this,
                                                getString(R.string.set_color_error),
                                                Toast.LENGTH_SHORT
                                            )
                                                .show()
                                        }
                                    }
                                ) {
                                    Text(stringResource(id = android.R.string.ok))
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        openDialog.value = false
                                    }
                                ) {
                                    Text(stringResource(id = android.R.string.cancel))
                                }
                            }
                        )

                    }

                }
            }
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        mOnBackPressedDispatcher.onBackPressed()
    }
}