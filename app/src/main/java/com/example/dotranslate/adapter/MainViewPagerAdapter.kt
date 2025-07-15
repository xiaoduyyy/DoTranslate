package com.example.dotranslate.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.dotranslate.view.MainActivity

class MainViewPagerAdapter(mainActivity: MainActivity, val fragments: MutableList<Fragment>) : FragmentStateAdapter(mainActivity) {

    override fun getItemCount(): Int {
        return fragments.size
    }

    override fun createFragment(position: Int): Fragment {
        return fragments[position]
    }
}