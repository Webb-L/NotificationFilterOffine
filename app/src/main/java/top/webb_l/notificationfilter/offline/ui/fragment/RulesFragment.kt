package top.webb_l.notificationfilter.offline.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import com.google.android.material.tabs.TabLayoutMediator
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.RuleViewPagerAdapter
import top.webb_l.notificationfilter.offline.databinding.FragmentRulesBinding

class RulesFragment : Fragment() {
    private var _binding: FragmentRulesBinding? = null
    private val binding get() = _binding!!
    private val tabs =
        listOf(R.string.rule_text)

    companion object {
        val updateListState = MutableLiveData<Int>()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRulesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rulesFragment = this
        binding.viewPager.adapter =
            RuleViewPagerAdapter(rulesFragment, childFragmentManager, tabs.size)

        // 设置TabLayout和ViewPager2联动。
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getString(tabs[position])
        }.attach()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}