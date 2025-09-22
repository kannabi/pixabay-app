package com.pixabay.app.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class DispatchersProvider (
    val io: CoroutineDispatcher,
    val main: CoroutineDispatcher,
){
}