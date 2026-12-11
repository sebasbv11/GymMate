package com.jsbv99.gymmate

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

fun appCheckProvider(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
