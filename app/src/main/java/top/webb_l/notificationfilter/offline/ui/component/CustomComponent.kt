package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import java.util.regex.PatternSyntaxException

@Composable
fun CustomBanner(
    image: @Composable() (ColumnScope.() -> Unit)? = null,
    button1Text: String? = null,
    button2Text: String? = null,
    button1ClickListener: (() -> Unit)? = null,
    button2ClickListener: (() -> Unit)? = null,
    content: @Composable() (ColumnScope.() -> Unit),
) {
    Column {
        Row(modifier = Modifier.padding(end = 16.dp, bottom = 16.dp)) {
            image?.let {
                Box(
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    this@Column.it()
                }
            }
            Box(
                modifier = Modifier.padding(start = 16.dp)
            ) {
                this@Column.content()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 8.dp,
                    end = 8.dp,
                    bottom = 8.dp,
                ),
            horizontalArrangement = Arrangement.End,
        ) {
            button1Text?.let {
                TextButton(
                    onClick = if (button1ClickListener != null) {
                        button1ClickListener
                    } else {
                        {}
                    }
                ) {
                    Text(
                        text = button1Text,
                    )
                }
            }
            button2Text?.let {
                TextButton(
                    onClick = if (button2ClickListener != null) {
                        button2ClickListener
                    } else {
                        {}
                    }
                ) {
                    Text(
                        text = button2Text,
                    )
                }
            }
        }
        HorizontalDivider()
    }
}

@ExperimentalMaterial3Api
@Composable
fun OutlinedTextFieldRounded(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = RoundedCornerShape(25.dp),
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(
    )
) {
    OutlinedTextField(
        value,
        onValueChange,
        modifier.fillMaxWidth(),
        enabled,
        readOnly,
        textStyle,
        label,
        placeholder,
        leadingIcon,
        trailingIcon,
        prefix,
        suffix,
        supportingText,
        isError,
        visualTransformation,
        keyboardOptions,
        keyboardActions,
        singleLine,
        maxLines,
        minLines,
        interactionSource,
        shape,
        colors
    )
}

@ExperimentalMaterial3Api
@Composable
fun OutlinedTextFieldRounded(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = RoundedCornerShape(25.dp),
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(
    )
) {
    OutlinedTextField(
        value,
        onValueChange,
        modifier.fillMaxWidth(),
        enabled,
        readOnly,
        textStyle,
        label,
        placeholder,
        leadingIcon,
        prefix,
        suffix,
        trailingIcon,
        supportingText,
        isError,
        visualTransformation,
        keyboardOptions,
        keyboardActions,
        singleLine,
        maxLines,
        minLines,
        interactionSource,
        shape,
        colors
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownOutlinedTextField(
    items: List<String>,
    selectedItem: String,
    onSelectedItemChange: (String) -> Unit,
    labelText: String = "",
    helperText: String = "",
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedItem,
            onValueChange = { },
            shape = RoundedCornerShape(25.dp),
            label = { Text(labelText) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            supportingText = { Text(helperText) }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            Modifier
                .clip(RoundedCornerShape(25.dp))
                .fillMaxWidth()
        ) {
            items.forEachIndexed { index, title ->
                DropdownMenuItem(
                    text = { Text(text = title) },
                    onClick = {
                        expanded = false
                        onSelectedItemChange(title)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterOutlinedTextField(
    value: String,
    helperText: String = "",
    labelText: String,
    maxLength: Int,
    updateValue: (String) -> Unit,
    leadingIcon: ImageVector? = null,
    shortcutMenu: Map<String, String> = mapOf(),
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var text by remember {
        mutableStateOf(TextFieldValue())
    }
    text = text.copy(value)
    ExposedDropdownMenuBox(
        expanded = expanded,
        modifier = modifier,
        onExpandedChange = { }
    ) {
        OutlinedTextField(
            value = text,
            shape = RoundedCornerShape(25.dp),
            onValueChange = {
                text = it
                updateValue(it.text)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            label = { Text(labelText) },
            placeholder = {
                if (shortcutMenu.isNotEmpty()) {
                    Text(stringResource(R.string.open_fast_output_variable))
                }
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    IconButton(onClick = {
                        if (shortcutMenu.isNotEmpty()) {
                            expanded = true
                        } else {
                            Toast.makeText(
                                context,
                                context.getString(R.string.keyword_group_not_found),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }) {
                        Icon(leadingIcon, null)
                    }
                }
            } else null,
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = {
                        updateValue("")
                    }) {
                        Icon(Icons.Default.Clear, null)
                    }
                }
            },
            isError = isError || value.length > maxLength,
            supportingText = {
                Row {
                    Text(
                        text = helperText,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${value.length}/$maxLength")
                }
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }) {
            shortcutMenu.keys.forEach { key ->
                DropdownMenuItem(
                    onClick = {
                        expanded = false
                        val stringBuilder = StringBuilder()
                        stringBuilder.append(text.text)
                        stringBuilder.insert(text.selection.end, shortcutMenu[key])
                        text = text.copy(
                            stringBuilder.toString(),
                            selection = TextRange(text.selection.end + shortcutMenu[key]!!.length)
                        )
                        updateValue(text.text)
                    },
                    text = { Text(text = key) }
                )
            }
        }
    }
}


@Composable
fun TextFieldRuleForm(
    type: Int,
    updateType: (Int) -> Unit,
    rule: String,
    updateRule: (String) -> Unit,
    ruleNot: String,
    updateRuleNot: (String) -> Unit,
    labelTextId: Int,
    maxLength: Int,
    shortcutMenu: Map<String, String> = mapOf()
) {
    val context = LocalContext.current
    DropdownOutlinedTextField(
        items = RuleRangeData.modes,
        selectedItem = RuleRangeData.modes[type],
        onSelectedItemChange = { updateType(RuleRangeData.modes.indexOf(it)) },
        labelText = stringResource(R.string.match_mode)
    )

    val includeCheckRegex = checkRegex(context, rule)
    CounterOutlinedTextField(
        value = rule,
        helperText = includeCheckRegex.ifEmpty { RuleRangeData.modeDescriptions[type] },
        labelText = stringResource(if (type == 4) R.string.include_mode else labelTextId),
        maxLength = maxLength,
        isError = includeCheckRegex.isNotEmpty(),
        updateValue = { updateRule(it) },
        leadingIcon = Icons.Default.ContentPaste,
        shortcutMenu = shortcutMenu
    )

    if (type == 4) {
        val notIncludeCheckRegex = checkRegex(context, rule)
        CounterOutlinedTextField(
            value = ruleNot,
            helperText = notIncludeCheckRegex.ifEmpty { RuleRangeData.modeDescriptions[type] },
            labelText = stringResource(R.string.not_include_mode),
            maxLength = maxLength,
            isError = notIncludeCheckRegex.isNotEmpty(),
            updateValue = { updateRuleNot(it) },
            leadingIcon = Icons.Default.ContentPaste,
            shortcutMenu = shortcutMenu
        )
    }
}

private fun checkRegex(context: Context, text: String): String = try {
    Regex(text)
    ""
} catch (e: PatternSyntaxException) {
    val startNumber =
        "index .*".toRegex().find(e.message.toString())?.value?.replace(
            "index ",
            ""
        )
    val errorContent = "\\n.*\\n.*".toRegex().find(e.message.toString())?.value
    context.getString(R.string.regex_error).replace("#n", startNumber!!)
        .replace("#c", errorContent!!)
}