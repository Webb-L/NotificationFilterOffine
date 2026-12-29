package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.annotation.SuppressLint
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.databinding.ItemRuleSortBinding
import top.webb_l.notificationfilter.offline.ui.fragment.RuleChildBottomSheetFragment
import top.webb_l.notificationfilter.offline.utils.StartDragListener

class RulesSortAdapter : RecyclerView.Adapter<RulesSortAdapter.ViewHolder>() {
    val rules = mutableListOf<RuleSimpleInfo>()
    var draglistener: StartDragListener? = null
    var isEndRule = false
    lateinit var fragment: FragmentManager

    class ViewHolder(val binding: ItemRuleSortBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_rule_sort,
            parent,
            false
        )
    )

    @SuppressLint("ClickableViewAccessibility", "ResourceAsColor", "SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ruleSimpleInfo = rules[position]
        val binding = holder.binding
        binding.root.setOnClickListener {
            RuleChildBottomSheetFragment(ruleSimpleInfo.simple.rUid).show(
                fragment,
                "RuleChildBottomSheetFragment"
            )
        }

        if (!isEndRule) {
            for (action in ruleSimpleInfo.actions) {
                if (action == RuleEventData.END_RULES) {
                    isEndRule = true
                    break
                }
            }
        }

        binding.index.text = (position + 1).toString()
        binding.ruleName.apply {
            text = ruleSimpleInfo.simple.name
            paintFlags = if (isEndRule) Paint.STRIKE_THRU_TEXT_FLAG else 0
            invalidate()
        }

        binding.dragImage.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN)
                draglistener?.startDragItem(holder)
            true
        }
    }

    override fun getItemCount(): Int = rules.size
}
