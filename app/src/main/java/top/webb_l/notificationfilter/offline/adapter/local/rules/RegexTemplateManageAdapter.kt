package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.content.DialogInterface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R

class RegexTemplateManageAdapter(private val regexTemplateDataStore: DataStore<Preferences>) :
    RecyclerView.Adapter<RegexTemplateManageAdapter.ViewHolder>() {
    private val mainScope = MainScope()
    val regexTemplates: MutableList<Pair<Preferences.Key<*>, Any>> = mutableListOf()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_regex_template, parent, false)
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val description = regexTemplates[position].second.toString()
        val regex = regexTemplates[position].first.name

        holder.itemView.findViewById<TextView>(R.id.description).text = description
        holder.itemView.findViewById<TextView>(R.id.regex).text = regex
        holder.itemView.setOnClickListener {
            val alertRuleRegexTemplateMangeBinding =
                LayoutInflater.from(context)
                    .inflate(R.layout.alert_rule_regex_template_manage, null)

            val descriptionText =
                alertRuleRegexTemplateMangeBinding.findViewById<TextInputLayout>(R.id.description)
            descriptionText.editText?.setText(description)
            descriptionText.editText?.addTextChangedListener {
                descriptionText.apply {
                    error = context.getString(R.string.not_null)
                    isErrorEnabled = it.toString().trim().isEmpty()
                }
            }
            val regexText =
                alertRuleRegexTemplateMangeBinding.findViewById<TextInputLayout>(R.id.regex)
            regexText.editText?.setText(regex)
            regexText.editText?.addTextChangedListener {
                regexText.apply {
                    error = context.getString(R.string.not_null)
                    isErrorEnabled = it.toString().trim().isEmpty()
                }
            }

            val dialog = MaterialAlertDialogBuilder(context)
                .setTitle(R.string.create_regex_template)
                .setMessage(context.getString(R.string.tip_create_regex_template))
                .setView(alertRuleRegexTemplateMangeBinding)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .create()

            dialog.show()
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val regexDescription = descriptionText.editText?.editableText.toString().trim()
                val regexString = regexText.editText?.editableText.toString().trim()
                descriptionText.apply {
                    error = context.getString(R.string.not_null)
                    isErrorEnabled = regexString.isEmpty()
                }
                regexText.apply {
                    error = context.getString(R.string.not_null)
                    isErrorEnabled = regexString.isEmpty()
                }

                if (regexText.isErrorEnabled || descriptionText.isErrorEnabled) return@setOnClickListener
                mainScope.launch {
                    regexTemplateDataStore.edit {
                        it.remove(stringPreferencesKey(regex))
                        it[stringPreferencesKey(regexString)] = regexDescription
                    }
                }
                dialog.dismiss()
            }
        }

        holder.itemView.setOnLongClickListener {
            Snackbar.make(
                holder.itemView,
                R.string.tip_delete_regex_template,
                Snackbar.LENGTH_SHORT
            )
                .setAction(android.R.string.ok) {
                    mainScope.launch {
                        regexTemplateDataStore.edit {
                            it.remove(stringPreferencesKey(regex))
                        }
                        notifyItemRemoved(position)
                        cancel()
                    }
                }
                .show()
            true
        }
    }

    override fun getItemCount(): Int = regexTemplates.size
}