package com.ballyscorp.onboardingsdk.internal.helpers

import androidx.fragment.app.Fragment

/**
 * Helper function to popBackStack
 *
 * @author ishaan.kumar@tothenew.com
 */
fun Fragment.popBack() = requireActivity().supportFragmentManager.popBackStack()
