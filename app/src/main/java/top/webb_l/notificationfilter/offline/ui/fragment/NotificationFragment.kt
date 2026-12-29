package top.webb_l.notificationfilter.offline.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.NotificationViewPagerAdapter
import top.webb_l.notificationfilter.offline.databinding.FragmentNotificationBinding

class NotificationFragment : Fragment() {
    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!
    private val tabs = listOf(R.string.history_notice, R.string.fixed_notice)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.viewPager.apply {
            adapter = NotificationViewPagerAdapter(requireActivity().application)
        }

        /**
         *
         * 设置TabLayout和ViewPager2联动。
         */
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getString(tabs[position])
        }.attach()

        val serviceStatus = binding.serviceStatus
        lifecycleScope.launch {
            MyApplication.serviceStatus.collect {
                if (!isAdded) return@collect
                serviceStatus.visibility = if (it) View.GONE else View.VISIBLE
            }
        }
        super.onViewCreated(view, savedInstanceState)
    }


    /**
     * 移除所有监听者
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}