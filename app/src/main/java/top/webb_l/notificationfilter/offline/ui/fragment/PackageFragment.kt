package top.webb_l.notificationfilter.offline.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.PackageViewPagerAdapter
import top.webb_l.notificationfilter.offline.databinding.FragmentPackageBinding

class PackageFragment : Fragment() {
    private val tabs =
        listOf(R.string.package_group)
    private var _binding: FragmentPackageBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPackageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewPager.adapter = PackageViewPagerAdapter(requireActivity().application, 1)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getString(tabs[position])
        }.attach()
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}