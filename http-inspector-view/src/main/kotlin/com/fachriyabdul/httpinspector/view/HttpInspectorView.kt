package com.fachriyabdul.httpinspector.view

import androidx.fragment.app.FragmentActivity
import com.fachriyabdul.httpinspector.core.HttpInspector

public object HttpInspectorView {
    public fun show(activity: FragmentActivity, inspector: HttpInspector) {
        val fragment = HttpInspectorBottomSheet.newInstance(inspector)
        val fragmentManager = activity.supportFragmentManager
        if (fragmentManager.isStateSaved) {
            fragmentManager.beginTransaction()
                .add(fragment, HttpInspectorBottomSheet.TAG)
                .commitAllowingStateLoss()
        } else {
            fragment.show(fragmentManager, HttpInspectorBottomSheet.TAG)
        }
    }
}
